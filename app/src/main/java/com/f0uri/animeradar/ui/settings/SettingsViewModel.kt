package com.f0uri.animeradar.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.animeradar.BuildConfig
import com.f0uri.animeradar.R
import com.f0uri.animeradar.util.LocaleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.content.FileProvider
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import android.os.Build

class SettingsViewModel(private val context: Context) : ViewModel() {

    private val prefs = context.getSharedPreferences("anime_radar_settings", Context.MODE_PRIVATE)

    private val _notificationsEnabled = MutableStateFlow(prefs.getBoolean("notifications_enabled", true))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled

    private val _autoUpdate = MutableStateFlow(prefs.getBoolean("auto_update", true))
    val autoUpdate: StateFlow<Boolean> = _autoUpdate

    private val _darkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val darkMode: StateFlow<Boolean> = _darkMode

    private val _timezone = MutableStateFlow(prefs.getString("timezone", "Asia/Tokyo") ?: "Asia/Tokyo")
    val timezone: StateFlow<String> = _timezone

    private val _language = MutableStateFlow(prefs.getString("language", "ar") ?: "ar")
    val language: StateFlow<String> = _language

    private val _reminderHour = MutableStateFlow(prefs.getInt("reminder_hour", 9))
    val reminderHour: StateFlow<Int> = _reminderHour

    private val _reminderMinute = MutableStateFlow(prefs.getInt("reminder_minute", 0))
    val reminderMinute: StateFlow<Int> = _reminderMinute

    private val _tapSoundEnabled = MutableStateFlow(prefs.getBoolean("tap_sound_enabled", true))
    val tapSoundEnabled: StateFlow<Boolean> = _tapSoundEnabled

    private val _notificationOffsetMinutes = MutableStateFlow(prefs.getInt("notification_offset_minutes", 0))
    val notificationOffsetMinutes: StateFlow<Int> = _notificationOffsetMinutes

    private val _morningSummaryEnabled = MutableStateFlow(prefs.getBoolean("morning_summary_enabled", true))
    val morningSummaryEnabled: StateFlow<Boolean> = _morningSummaryEnabled

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState

    private val _currentVersion = MutableStateFlow(BuildConfig.VERSION_NAME)
    val currentVersion: StateFlow<String> = _currentVersion

    sealed class UpdateState {
        object Idle : UpdateState()
        object Checking : UpdateState()
        object NoUpdate : UpdateState()
        data class UpdateAvailable(val version: String, val notes: String?, val downloadUrl: String) : UpdateState()
        object Downloading : UpdateState()
        object Installing : UpdateState()
        /** Resource id of the (generic) error message; the screen renders it. */
        data class Error(val messageRes: Int) : UpdateState()
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun setAutoUpdate(enabled: Boolean) {
        _autoUpdate.value = enabled
        prefs.edit().putBoolean("auto_update", enabled).apply()
    }

    fun setDarkMode(enabled: Boolean) {
        _darkMode.value = enabled
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun setTimezone(timezone: String) {
        _timezone.value = timezone
        prefs.edit().putString("timezone", timezone).apply()
    }

    fun setLanguage(language: String) {
        _language.value = language
        prefs.edit().putString("language", language).apply()
        // Apply immediately: refresh the app-wide locale; MainActivity
        // watches `language` and recreates so the UI switches at once.
        LocaleHelper.refreshResources(context.applicationContext)
    }

    fun setReminderTime(hour: Int, minute: Int) {
        _reminderHour.value = hour
        _reminderMinute.value = minute
        prefs.edit()
            .putInt("reminder_hour", hour)
            .putInt("reminder_minute", minute)
            .apply()
    }

    fun setTapSoundEnabled(enabled: Boolean) {
        _tapSoundEnabled.value = enabled
        prefs.edit().putBoolean("tap_sound_enabled", enabled).apply()
    }

    /** 0 = at airing, 10 or 30 = minutes before. Re-schedules every alarm. */
    fun setNotificationOffsetMinutes(minutes: Int) {
        val value = when (minutes) {
            10, 30 -> minutes
            else -> 0
        }
        _notificationOffsetMinutes.value = value
        prefs.edit().putInt("notification_offset_minutes", value).apply()
        viewModelScope.launch {
            com.f0uri.animeradar.notification.AlarmScheduler.scheduleAllFromDb(context)
        }
    }

    fun setMorningSummaryEnabled(enabled: Boolean) {
        _morningSummaryEnabled.value = enabled
        prefs.edit().putBoolean("morning_summary_enabled", enabled).apply()
        if (enabled) {
            com.f0uri.animeradar.sync.MorningSummaryWorker.schedule(context)
        } else {
            com.f0uri.animeradar.sync.MorningSummaryWorker.cancel(context)
        }
    }

    fun getReminderTimeString(): String {
        val time = LocalTime.of(_reminderHour.value, _reminderMinute.value)
        val formatter = java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.getDefault())
        return time.format(formatter)
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateState.value = UpdateState.Checking
            try {
                val (tag, notes, downloadUrl) = withContext(Dispatchers.IO) {
                    val conn = (URL("https://api.github.com/repos/f0uri/anime-radar/releases/latest").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        setRequestProperty("Accept", "application/vnd.github+json")
                        connectTimeout = 15000
                        readTimeout = 15000
                    }
                    val code = conn.responseCode
                    val body = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader()?.readText() ?: ""
                    if (code !in 200..299) throw Exception("HTTP $code")
                    val tagName = Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.get(1)?.removePrefix("v") ?: ""
                    val releaseNotes = Regex("\"body\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").find(body)?.groupValues?.get(1)
                        ?.replace("\\r\\n", "\n")?.replace("\\n", "\n")?.replace("\\\"", "\"")
                    val apkUrl = Regex("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.apk)\"").find(body)?.groupValues?.get(1) ?: ""
                    Triple(tagName, releaseNotes, apkUrl)
                }
                val current = BuildConfig.VERSION_NAME
                if (tag.isEmpty()) {
                    _updateState.value = UpdateState.Error(R.string.update_error_read_version)
                } else if (isNewerVersion(tag, current)) {
                    _updateState.value = UpdateState.UpdateAvailable(tag, notes, downloadUrl)
                } else {
                    _updateState.value = UpdateState.NoUpdate
                }
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error(R.string.update_error_check)
                kotlinx.coroutines.delay(3000)
                _updateState.value = UpdateState.Idle
            }
        }
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".", "-").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".", "-").mapNotNull { it.toIntOrNull() }
        val length = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until length) {
            val latestPart = latestParts.getOrElse(i) { 0 }
            val currentPart = currentParts.getOrElse(i) { 0 }
            if (latestPart != currentPart) return latestPart > currentPart
        }
        return false
    }

    fun installUpdate(downloadUrl: String) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Downloading
            try {
                val apkFile = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                    val file = File(dir, "sukun-update.apk")
                    val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply { instanceFollowRedirects = true; connectTimeout = 30000; readTimeout = 120000 }
                    if (conn.responseCode !in 200..299) throw Exception("HTTP ${conn.responseCode}")
                    conn.inputStream.use { input -> file.outputStream().use { out -> input.copyTo(out) } }
                    file
                }
                _updateState.value = UpdateState.Installing
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
                    val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    _updateState.value = UpdateState.Error(R.string.update_error_permission)
                } else {
                    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", apkFile)
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/vnd.android.package-archive")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    _updateState.value = UpdateState.Idle
                }
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error(R.string.update_error_install)
            }
            kotlinx.coroutines.delay(3000)
            if (_updateState.value is UpdateState.Downloading || _updateState.value is UpdateState.Installing || _updateState.value is UpdateState.Error) {
                _updateState.value = UpdateState.Idle
            }
        }
    }

    companion object {
        fun getVersionName(context: Context): String {
            return try {
                val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                packageInfo.versionName ?: BuildConfig.VERSION_NAME
            } catch (e: Exception) {
                BuildConfig.VERSION_NAME
            }
        }
    }
}
