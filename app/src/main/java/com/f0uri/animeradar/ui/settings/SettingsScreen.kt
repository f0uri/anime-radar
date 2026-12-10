package com.f0uri.animeradar.ui.settings

import com.f0uri.animeradar.ui.theme.tapClickable
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.ui.theme.NaghmaCard
import com.f0uri.animeradar.ui.theme.NaghmaRow
import com.f0uri.animeradar.ui.theme.NaghmaSwitch
import com.f0uri.animeradar.ui.theme.naghmaColors
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onThemeChanged: (Boolean) -> Unit
) {
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val autoUpdate by viewModel.autoUpdate.collectAsState()
    val tapSoundEnabled by viewModel.tapSoundEnabled.collectAsState()
    val notificationOffsetMinutes by viewModel.notificationOffsetMinutes.collectAsState()
    val morningSummaryEnabled by viewModel.morningSummaryEnabled.collectAsState()
    val darkMode by viewModel.darkMode.collectAsState()
    val timezone by viewModel.timezone.collectAsState()
    val language by viewModel.language.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val currentVersion by viewModel.currentVersion.collectAsState()
    
    val colors = naghmaColors()
    val context = LocalContext.current
    
    var showTimezoneDialog by remember { mutableStateOf(false) }
    var showOffsetDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showUpdateCard by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<SettingsViewModel.UpdateState.UpdateAvailable?>(null) }

    // Listen for update state changes
    androidx.compose.runtime.LaunchedEffect(updateState) {
        when (val state = updateState) {
            is SettingsViewModel.UpdateState.UpdateAvailable -> {
                updateInfo = state
                showUpdateCard = true
            }
            is SettingsViewModel.UpdateState.NoUpdate -> {
                // Show no update message
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 100.dp)
    ) {
        // Title - 34sp
        Text(
            text = "الإعدادات",
            style = MaterialTheme.typography.displayLarge,
            color = colors.ink,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            modifier = Modifier.padding(top = 34.dp, bottom = 16.dp)
        )

        // Update card (persistent when update available) - matches Naghma .upd design
        if (showUpdateCard && updateInfo != null) {
            val update = updateInfo!!
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = colors.on, // Green #34C759 as in Naghma
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "يتوفر تحديث جديد: ${update.version}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        
                        update.notes?.let { notes ->
                            Text(
                                text = notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                maxLines = 2
                            )
                        }
                    }
                    
                    // Install button - persistent as per Naghma pattern
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        modifier = Modifier.tapClickable {
                            viewModel.installUpdate(update.downloadUrl)
                        }
                    ) {
                        Text(
                            text = "تثبيت",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF1A7F37), // Darker green as in Naghma
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        // App Update Section - matches Naghma settings update row
        Text(
            text = "تحديث التطبيق",
            style = MaterialTheme.typography.titleMedium,
            color = colors.mute,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp, start = 16.dp)
        )
        
        NaghmaCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                // Current version + Check button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تحديث التطبيق",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = getUpdateStatusText(updateState, currentVersion),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mute,
                            fontSize = 14.sp
                        )
                    }
                    
                    // Check update button - similar to Naghma .chip
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.fill,
                        modifier = Modifier.tapClickable { viewModel.checkForUpdates() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = colors.acc,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (updateState is SettingsViewModel.UpdateState.Checking) "جارٍ التحقق..." else "تحقق من التحديث",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.acc,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                
                // Update status messages
                when (val state = updateState) {
                    is SettingsViewModel.UpdateState.NoUpdate -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                                contentDescription = null,
                                tint = colors.on,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "أنت على أحدث إصدار",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.on,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    is SettingsViewModel.UpdateState.Error -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.acc,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    is SettingsViewModel.UpdateState.Downloading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = colors.acc,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "جاري تحميل التحديث...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink
                            )
                        }
                    }
                    is SettingsViewModel.UpdateState.Installing -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = colors.acc,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "جاري تثبيت التحديث...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink
                            )
                        }
                    }
                    else -> {}
                }
            }
        }

        // Notifications Settings
        Text(
            text = "الإشعارات",
            style = MaterialTheme.typography.titleMedium,
            color = colors.mute,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp, start = 16.dp)
        )
        
        NaghmaCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                NaghmaRow(
                    title = "تفعيل الإشعارات",
                    subtitle = "إشعار عند صدور حلقة جديدة",
                    onClick = null,
                    showChevron = false,
                    isFirst = true
                ) {
                    NaghmaSwitch(
                        checked = notificationsEnabled,
                        onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                    )
                }
                
                NaghmaRow(
                    title = "وقت التنبيه",
                    subtitle = "متى يصلك إشعار الحلقة الجديدة",
                    value = com.f0uri.animeradar.notification.notificationOffsetLabel(notificationOffsetMinutes),
                    onClick = { showOffsetDialog = true },
                    isFirst = false
                )

                NaghmaRow(
                    title = "الملخص الصباحي",
                    subtitle = "ملخص بحلقات اليوم كل صباح 08:00",
                    onClick = null,
                    showChevron = false,
                    isFirst = false
                ) {
                    NaghmaSwitch(
                        checked = morningSummaryEnabled,
                        onCheckedChange = { viewModel.setMorningSummaryEnabled(it) }
                    )
                }

                NaghmaRow(
                    title = "وقت التذكير",
                    subtitle = "وقت إرسال الإشعارات اليومية",
                    value = viewModel.getReminderTimeString(),
                    onClick = { showReminderDialog = true },
                    isFirst = false
                )
                
                NaghmaRow(
                    title = "تحديث تلقائي",
                    subtitle = "تحديث الحلقات تلقائياً في الخلفية",
                    onClick = null,
                    showChevron = false,
                    isFirst = false
                ) {
                    NaghmaSwitch(
                        checked = autoUpdate,
                        onCheckedChange = { viewModel.setAutoUpdate(it) }
                    )
                }
                
                NaghmaRow(
                    title = "صوت النقر",
                    subtitle = "صوت عند الضغط على الأزرار",
                    onClick = null,
                    showChevron = false,
                    isFirst = false
                ) {
                    NaghmaSwitch(
                        checked = tapSoundEnabled,
                        onCheckedChange = { viewModel.setTapSoundEnabled(it) }
                    )
                }
            }
        }

        // Appearance Settings
        Text(
            text = "المظهر",
            style = MaterialTheme.typography.titleMedium,
            color = colors.mute,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp, start = 16.dp)
        )
        
        NaghmaCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                NaghmaRow(
                    title = "الوضع الداكن",
                    subtitle = "تبديل مظهر التطبيق",
                    onClick = null,
                    showChevron = false,
                    isFirst = true
                ) {
                    NaghmaSwitch(
                        checked = darkMode,
                        onCheckedChange = { enabled ->
                            viewModel.setDarkMode(enabled)
                            onThemeChanged(enabled)
                        }
                    )
                }
                
                NaghmaRow(
                    title = "اللغة",
                    subtitle = getLanguageLabel(language),
                    onClick = { showLanguageDialog = true },
                    isFirst = false
                )
            }
        }

        // Timezone Settings
        Text(
            text = "المنطقة الزمنية",
            style = MaterialTheme.typography.titleMedium,
            color = colors.mute,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp, start = 16.dp)
        )
        
        NaghmaCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                NaghmaRow(
                    title = "المنطقة الزمنية",
                    subtitle = getTimezoneLabel(timezone),
                    value = if (timezone == "Asia/Tokyo") "اليابان" else "المغرب",
                    onClick = { showTimezoneDialog = true },
                    isFirst = true
                )
                
                Text(
                    text = "تُستخدم لحساب أوقات الحلقات وعرض الجدول الأسبوعي",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mute,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "الإصدار $currentVersion",
            style = MaterialTheme.typography.labelSmall,
            color = colors.mute,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    // Timezone Dialog
    if (showTimezoneDialog) {
        AlertDialog(
            onDismissRequest = { showTimezoneDialog = false },
            title = { Text("اختر المنطقة الزمنية") },
            text = {
                Column {
                    TimezoneOption(
                        title = "اليابان (آسيا/طوكيو)",
                        subtitle = "توقيت بث الحلقات الأصلي",
                        selected = timezone == "Asia/Tokyo",
                        onClick = {
                            viewModel.setTimezone("Asia/Tokyo")
                            showTimezoneDialog = false
                        }
                    )
                    
                    TimezoneOption(
                        title = "المغرب (أفريقيا/الدار البيضاء)",
                        subtitle = "التوقيت المحلي المغربي",
                        selected = timezone == "Africa/Casablanca",
                        onClick = {
                            viewModel.setTimezone("Africa/Casablanca")
                            showTimezoneDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimezoneDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Language Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("اختر اللغة") },
            text = {
                Column {
                    LanguageOption(
                        title = "العربية (الفصحى)",
                        subtitle = "واجهة التطبيق بالعربية الفصحى",
                        selected = language == "ar",
                        onClick = {
                            viewModel.setLanguage("ar")
                            showLanguageDialog = false
                        }
                    )
                    
                    LanguageOption(
                        title = "English",
                        subtitle = "App interface in English",
                        selected = language == "en",
                        onClick = {
                            viewModel.setLanguage("en")
                            showLanguageDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // Reminder Time Dialog
    if (showReminderDialog) {
        ReminderTimeDialog(
            currentHour = viewModel.reminderHour.value,
            currentMinute = viewModel.reminderMinute.value,
            onDismiss = { showReminderDialog = false },
            onConfirm = { hour, minute ->
                viewModel.setReminderTime(hour, minute)
                showReminderDialog = false
            }
        )
    }

    // Notification Timing Dialog
    if (showOffsetDialog) {
        AlertDialog(
            onDismissRequest = { showOffsetDialog = false },
            title = { Text("وقت التنبيه") },
            text = {
                Column {
                    OffsetOption(
                        title = "عند البث",
                        subtitle = "يصلك الإشعار فور عرض الحلقة",
                        selected = notificationOffsetMinutes == 0,
                        onClick = {
                            viewModel.setNotificationOffsetMinutes(0)
                            showOffsetDialog = false
                        }
                    )
                    OffsetOption(
                        title = "قبل 10 دقائق",
                        subtitle = "تنبيه قبل عرض الحلقة بعشر دقائق",
                        selected = notificationOffsetMinutes == 10,
                        onClick = {
                            viewModel.setNotificationOffsetMinutes(10)
                            showOffsetDialog = false
                        }
                    )
                    OffsetOption(
                        title = "قبل 30 دقيقة",
                        subtitle = "تنبيه قبل عرض الحلقة بنصف ساعة",
                        selected = notificationOffsetMinutes == 30,
                        onClick = {
                            viewModel.setNotificationOffsetMinutes(30)
                            showOffsetDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showOffsetDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun getUpdateStatusText(state: SettingsViewModel.UpdateState, currentVersion: String): String {
    return when (state) {
        is SettingsViewModel.UpdateState.Idle -> "الإصدار الحالي $currentVersion"
        is SettingsViewModel.UpdateState.Checking -> "جارٍ التحقق من وجود تحديث..."
        is SettingsViewModel.UpdateState.NoUpdate -> "أنت على آخر إصدار · $currentVersion"
        is SettingsViewModel.UpdateState.UpdateAvailable -> "يتوفر تحديث ${state.version}"
        is SettingsViewModel.UpdateState.Downloading -> "جاري تحميل التحديث..."
        is SettingsViewModel.UpdateState.Installing -> "جاري تثبيت التحديث..."
        is SettingsViewModel.UpdateState.Error -> "تعذر التحقق. تأكد من الاتصال وحاول مرة أخرى."
    }
}

private fun getTimezoneLabel(timezone: String): String {
    return when (timezone) {
        "Asia/Tokyo" -> "آسيا/طوكيو (اليابان)"
        "Africa/Casablanca" -> "أفريقيا/الدار البيضاء (المغرب)"
        else -> timezone
    }
}

private fun getLanguageLabel(language: String): String {
    return when (language) {
        "ar" -> "العربية (الفصحى)"
        "en" -> "English"
        else -> language
    }
}

@Composable
private fun OffsetOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = naghmaColors()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tapClickable { onClick() }
            .background(if (selected) colors.fill else Color.Transparent, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mute,
                fontSize = 13.sp
            )
        }

        if (selected) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                contentDescription = "محدد",
                tint = colors.acc,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TimezoneOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tapClickable { onClick() }
            .background(if (selected) colors.fill else Color.Transparent, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mute,
                fontSize = 13.sp
            )
        }
        
        if (selected) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                contentDescription = "محدد",
                tint = colors.acc,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun LanguageOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = naghmaColors()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tapClickable { onClick() }
            .background(if (selected) colors.fill else Color.Transparent, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mute,
                fontSize = 13.sp
            )
        }
        
        if (selected) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Check,
                contentDescription = "محدد",
                tint = colors.acc,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ReminderTimeDialog(
    currentHour: Int,
    currentMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var selectedHour by remember { mutableStateOf(currentHour) }
    var selectedMinute by remember { mutableStateOf(currentMinute) }
    
    val colors = naghmaColors()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("وقت التذكير") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "اختر وقت إرسال الإشعارات اليومية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mute,
                    textAlign = TextAlign.Center
                )
                
                // Time display
                val time = LocalTime.of(selectedHour, selectedMinute)
                val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale("ar"))
                
                Text(
                    text = time.format(formatter),
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                )
                
                // Hour selector (simplified)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Hours 0-23 in rows
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الساعة", style = MaterialTheme.typography.labelMedium, color = colors.mute)
                        // Simplified hour picker would go here
                        Text(
                            text = selectedHour.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.acc,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Text(":", style = MaterialTheme.typography.titleLarge, color = colors.ink)
                    
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الدقيقة", style = MaterialTheme.typography.labelMedium, color = colors.mute)
                        Text(
                            text = String.format("%02d", selectedMinute),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.acc,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Text(
                    text = "استخدم أزرار الأسهم لضبط الوقت (واجهة تجريبية)",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mute,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedHour, selectedMinute) }) {
                Text("حفظ", color = colors.acc, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
