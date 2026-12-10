package com.f0uri.animeradar.ui.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.ui.components.IosChip
import com.f0uri.animeradar.ui.components.IosRow
import com.f0uri.animeradar.ui.components.IosSectionHeader
import com.f0uri.animeradar.ui.components.IosSwitch
import com.f0uri.animeradar.ui.components.glassyPress
import com.f0uri.animeradar.ui.theme.IosColors
import com.f0uri.animeradar.ui.theme.IosFonts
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
            .padding(top = 34.dp, bottom = 100.dp)
    ) {
        // Title - 34sp SemiBold (reference SettingsScreen)
        Text(
            text = "الإعدادات",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Green banner (permanent while an update exists) with an install
        // button — installs from inside the app, no trip to Downloads.
        if (showUpdateCard && updateInfo != null) {
            val update = updateInfo!!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(IosColors.On)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "يتوفر تحديث ${update.version}",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = IosFonts
                    )
                    update.notes?.let { notes ->
                        Text(
                            text = notes,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp,
                            fontFamily = IosFonts,
                            maxLines = 2
                        )
                    } ?: Text(
                        text = "اضغط تثبيت باش يتبت من داخل التطبيق.",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        fontFamily = IosFonts
                    )
                }
                IosChip(
                    text = "تثبيت",
                    selected = false,
                    onClick = { viewModel.installUpdate(update.downloadUrl) }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // ===== Update group =====
        IosSectionHeader("تحديث التطبيق")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            IosRow(
                label = "تحديث التطبيق",
                subLabel = getUpdateStatusText(updateState, currentVersion),
                trailing = {
                    IosChip(
                        text = if (updateState is SettingsViewModel.UpdateState.Checking)
                            "جارٍ التحقق…" else "تحقق من التحديث",
                        selected = false,
                        onClick = { viewModel.checkForUpdates() }
                    )
                }
            )
            // Result / progress of the check: "أنت على أحدث إصدار",
            // checking, downloading, installing or the failure reason.
            UpdateStatusBlock(state = updateState)
        }

        // ===== Notifications group =====
        IosSectionHeader("الإشعارات")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            IosRow(
                label = "تفعيل الإشعارات",
                subLabel = "إشعار عند صدور حلقة جديدة",
                trailing = {
                    IosSwitch(
                        checked = notificationsEnabled,
                        onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                    )
                }
            )
            IosRow(
                label = "وقت التنبيه",
                subLabel = com.f0uri.animeradar.notification.notificationOffsetLabel(
                    notificationOffsetMinutes
                ),
                showDivider = true,
                onClick = { showOffsetDialog = true }
            )
            IosRow(
                label = "الملخص الصباحي",
                subLabel = "ملخص بحلقات اليوم كل صباح 08:00",
                showDivider = true,
                trailing = {
                    IosSwitch(
                        checked = morningSummaryEnabled,
                        onCheckedChange = { viewModel.setMorningSummaryEnabled(it) }
                    )
                }
            )
            IosRow(
                label = "وقت التذكير",
                subLabel = "وقت إرسال الإشعارات اليومية",
                value = viewModel.getReminderTimeString(),
                showDivider = true,
                onClick = { showReminderDialog = true }
            )
            IosRow(
                label = "تحديث تلقائي",
                subLabel = "تحديث الحلقات تلقائياً في الخلفية",
                showDivider = true,
                trailing = {
                    IosSwitch(
                        checked = autoUpdate,
                        onCheckedChange = { viewModel.setAutoUpdate(it) }
                    )
                }
            )
            IosRow(
                label = "صوت النقر",
                subLabel = "صوت عند الضغط على الأزرار",
                showDivider = true,
                trailing = {
                    IosSwitch(
                        checked = tapSoundEnabled,
                        onCheckedChange = { viewModel.setTapSoundEnabled(it) }
                    )
                }
            )
        }

        // ===== Appearance group =====
        IosSectionHeader("المظهر")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            IosRow(
                label = "الوضع الداكن",
                subLabel = "تبديل مظهر التطبيق",
                trailing = {
                    IosSwitch(
                        checked = darkMode,
                        onCheckedChange = { enabled ->
                            viewModel.setDarkMode(enabled)
                            onThemeChanged(enabled)
                        }
                    )
                }
            )
            IosRow(
                label = "اللغة",
                value = getLanguageLabel(language),
                showDivider = true,
                onClick = { showLanguageDialog = true }
            )
        }

        // ===== Timezone group =====
        IosSectionHeader("المنطقة الزمنية")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            IosRow(
                label = "المنطقة الزمنية",
                value = if (timezone == "Asia/Tokyo") "اليابان" else "المغرب",
                onClick = { showTimezoneDialog = true }
            )
            Text(
                text = "تُستخدم لحساب أوقات الحلقات وعرض الجدول الأسبوعي",
                fontSize = 12.sp,
                color = colors.mute,
                fontFamily = IosFonts,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Version line under Settings
        Text(
            text = "الإصدار $currentVersion",
            fontSize = 12.sp,
            color = colors.mute,
            fontFamily = IosFonts,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    // ===== Timezone Dialog =====
    if (showTimezoneDialog) {
        AlertDialog(
            onDismissRequest = { showTimezoneDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "اختر المنطقة الزمنية",
                    fontFamily = IosFonts,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column {
                    OptionRow(
                        title = "اليابان (آسيا/طوكيو)",
                        subtitle = "توقيت بث الحلقات الأصلي",
                        selected = timezone == "Asia/Tokyo",
                        onClick = {
                            viewModel.setTimezone("Asia/Tokyo")
                            showTimezoneDialog = false
                        }
                    )
                    OptionRow(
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
                    Text("إلغاء", color = IosColors.Accent, fontFamily = IosFonts)
                }
            }
        )
    }

    // ===== Language Dialog =====
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "اختر اللغة",
                    fontFamily = IosFonts,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column {
                    OptionRow(
                        title = "العربية (الفصحى)",
                        subtitle = "واجهة التطبيق بالعربية الفصحى",
                        selected = language == "ar",
                        onClick = {
                            viewModel.setLanguage("ar")
                            showLanguageDialog = false
                        }
                    )
                    OptionRow(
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
                    Text("إلغاء", color = IosColors.Accent, fontFamily = IosFonts)
                }
            }
        )
    }

    // ===== Reminder Time Dialog (hour + minute pickers) =====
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

    // ===== Notification Timing Dialog =====
    if (showOffsetDialog) {
        AlertDialog(
            onDismissRequest = { showOffsetDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "وقت التنبيه",
                    fontFamily = IosFonts,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column {
                    OptionRow(
                        title = "عند البث",
                        subtitle = "يصلك الإشعار فور عرض الحلقة",
                        selected = notificationOffsetMinutes == 0,
                        onClick = {
                            viewModel.setNotificationOffsetMinutes(0)
                            showOffsetDialog = false
                        }
                    )
                    OptionRow(
                        title = "قبل 10 دقائق",
                        subtitle = "تنبيه قبل عرض الحلقة بعشر دقائق",
                        selected = notificationOffsetMinutes == 10,
                        onClick = {
                            viewModel.setNotificationOffsetMinutes(10)
                            showOffsetDialog = false
                        }
                    )
                    OptionRow(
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
                    Text("إلغاء", color = IosColors.Accent, fontFamily = IosFonts)
                }
            }
        )
    }
}

/** Status line inside the update group: checking / up-to-date / progress / error. */
@Composable
private fun UpdateStatusBlock(state: SettingsViewModel.UpdateState) {
    val colors = naghmaColors()
    when (state) {
        is SettingsViewModel.UpdateState.NoUpdate -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = IosColors.On,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "أنت على أحدث إصدار",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = IosFonts,
                    color = IosColors.On
                )
            }
        }
        is SettingsViewModel.UpdateState.Error -> {
            Text(
                text = state.message,
                fontSize = 14.sp,
                fontFamily = IosFonts,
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
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = colors.acc,
                    strokeWidth = 2.dp
                )
                Text(
                    text = "جاري تحميل التحديث...",
                    fontSize = 15.sp,
                    fontFamily = IosFonts,
                    color = MaterialTheme.colorScheme.onSurface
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
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = colors.acc,
                    strokeWidth = 2.dp
                )
                Text(
                    text = "جاري تثبيت التحديث...",
                    fontSize = 15.sp,
                    fontFamily = IosFonts,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        else -> {}
    }
}

private fun getUpdateStatusText(
    state: SettingsViewModel.UpdateState,
    currentVersion: String
): String {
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

private fun getLanguageLabel(language: String): String {
    return when (language) {
        "ar" -> "العربية (الفصحى)"
        "en" -> "English"
        else -> language
    }
}

/** One selectable option row in the settings dialogs (check when selected). */
@Composable
private fun OptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassyPress(RoundedCornerShape(12.dp), interaction) { onClick() }
            .background(
                if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = IosFonts,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontFamily = IosFonts,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "محدد",
                tint = IosColors.Accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Daily reminder time: functional hour (0-23) and minute (0-59) pickers. */
@Composable
private fun ReminderTimeDialog(
    currentHour: Int,
    currentMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var selectedHour by remember { mutableIntStateOf(currentHour) }
    var selectedMinute by remember { mutableIntStateOf(currentMinute) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "وقت التذكير",
                fontFamily = IosFonts,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "اختر وقت إرسال الإشعارات اليومية",
                    fontSize = 15.sp,
                    fontFamily = IosFonts,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                // Live preview of the chosen time
                val time = LocalTime.of(selectedHour, selectedMinute)
                val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale("ar"))
                Text(
                    text = time.format(formatter),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeStepper(
                        label = "الساعة",
                        value = selectedHour,
                        format = { it.toString() },
                        onChange = { selectedHour = it.coerceIn(0, 23) }
                    )
                    Text(
                        text = ":",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = IosFonts,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TimeStepper(
                        label = "الدقيقة",
                        value = selectedMinute,
                        format = { String.format("%02d", it) },
                        onChange = { selectedMinute = it.coerceIn(0, 59) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedHour, selectedMinute) }) {
                Text(
                    text = "حفظ",
                    color = IosColors.Accent,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = IosFonts
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", fontFamily = IosFonts)
            }
        }
    )
}

/** Up/down arrow stepper for one time component. */
@Composable
private fun TimeStepper(
    label: String,
    value: Int,
    format: (Int) -> String,
    onChange: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontFamily = IosFonts,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            ArrowButton(
                icon = Icons.Filled.KeyboardArrowUp,
                contentDescription = "زيادة $label",
                onClick = { onChange(value + 1) }
            )
            Text(
                text = format(value),
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = IosFonts,
                color = IosColors.Accent,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            ArrowButton(
                icon = Icons.Filled.KeyboardArrowDown,
                contentDescription = "إنقاص $label",
                onClick = { onChange(value - 1) }
            )
        }
    }
}

@Composable
private fun ArrowButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(36.dp)
            .glassyPress(CircleShape, interaction) { onClick() }
            .background(
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
    }
}
