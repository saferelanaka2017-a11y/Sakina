package com.example.ui.screens.tools

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import com.example.R
import com.example.data.local.ReadingStateEntity
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.BookmarkBurgundy
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.AdhanNotificationHelper
import com.example.util.AdhanPreviewPlayer
import com.example.util.CustomReminder
import com.example.util.CustomReminderVoiceSynthesizer
import com.example.util.ReminderNotificationHelper
import java.util.Locale

/**
 * Notifications & Reminders screen matching the attached design screenshots:
 * - «إشعارات الصلاة» (الأذان / إشعار فقط + default muezzin & Fajr Adhan selector)
 * - «تذكير بقراءة القرآن»
 * - «تذكير أذكار الصباح والمساء» (morning & evening times + إشعار وصوت / إشعار فقط)
 * - «الدعاء اليومي»
 * - «تذكير بالورد اليومي» (time + إشعار وصوت / إشعار فقط)
 * - «التذكير بالاستعاذة قبل التلاوة»
 * - «تذكير مخصص» (+ إضافة تذكير مخصص)
 * - Top-bar (i) button opening «معلومات التذكيرات» dialog
 */
@Composable
fun NotificationsScreen(
    readingState: ReadingStateEntity,
    quranReminderEnabled: Boolean = false,
    adhkarNotifyMode: String = "sound",
    wirdNotifyMode: String = "sound",
    dailyDuaEnabled: Boolean = false,
    istiadhaEnabled: Boolean = true,
    prayerNotifyEnabled: Boolean = true,
    prayerNotifyMode: String = "adhan",
    useFajrAdhanAtFajr: Boolean = true,
    customRemindersEnabled: Boolean = true,
    customRemindersNotifyMode: String = "sound",
    customReminders: List<CustomReminder> = emptyList(),
    customReminderAudioStates: Map<String, String> = emptyMap(),
    onTogglePrayerNotify: () -> Unit = {},
    onSelectPrayerNotifyMode: (String) -> Unit = {},
    onToggleUseFajrAdhan: () -> Unit = {},
    onToggleQuranReminder: () -> Unit = {},
    onSelectAdhkarNotifyMode: (String) -> Unit = {},
    onSelectWirdNotifyMode: (String) -> Unit = {},
    onToggleDailyDua: () -> Unit = {},
    onToggleIstiadha: () -> Unit = {},
    onToggleCustomRemindersEnabled: () -> Unit = {},
    onSelectCustomRemindersNotifyMode: (String) -> Unit = {},
    onAddCustomReminder: (String, String, Int) -> Unit = { _, _, _ -> },
    onUpdateCustomReminder: (String, String, String, Int) -> Unit = { _, _, _, _ -> },
    onRetryDownloadCustomReminder: (CustomReminder) -> Unit = {},
    onToggleCustomReminder: (String) -> Unit = {},
    onDeleteCustomReminder: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onToggleSalawat: () -> Unit,
    onToggleMorningAdhkar: () -> Unit,
    onToggleEveningAdhkar: () -> Unit,
    onToggleDailyWird: () -> Unit,
    onUpdateTime: (type: String, time: String) -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    var showInfoDialog by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var editingReminderId by remember { mutableStateOf<String?>(null) }
    var reminderTitle by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf("09:00") }
    var reminderIntervalMinutes by remember { mutableIntStateOf(60) }
    val reminderPreviewPlayer = remember { AdhanPreviewPlayer() }
    val playingPreviewKey by reminderPreviewPlayer.playingKey.collectAsState()

    DisposableEffect(Unit) {
        onDispose { reminderPreviewPlayer.release() }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                context,
                "يرجى تفعيل إشعارات التطبيق من إعدادات الهاتف لتعمل التذكيرات",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val ensureNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !AdhanNotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Keep all scheduled daily & custom reminder alarms synced
    LaunchedEffect(
        readingState.morningAdhkarReminder,
        readingState.eveningAdhkarReminder,
        readingState.morningTime,
        readingState.eveningTime,
        readingState.dailyWirdReminder,
        readingState.wirdTime,
        quranReminderEnabled,
        adhkarNotifyMode,
        wirdNotifyMode,
        dailyDuaEnabled,
        customRemindersEnabled,
        customRemindersNotifyMode,
        customReminders
    ) {
        ReminderNotificationHelper.syncAllReminders(
            context = context,
            readingState = readingState,
            quranReminderEnabled = quranReminderEnabled,
            adhkarNotifyMode = adhkarNotifyMode,
            wirdNotifyMode = wirdNotifyMode,
            dailyDuaEnabled = dailyDuaEnabled,
            customRemindersEnabled = customRemindersEnabled,
            customRemindersNotifyMode = customRemindersNotifyMode,
            customReminders = customReminders
        )
    }

    fun pickTime(initial: String, onPicked: (String) -> Unit) {
        val parts = initial.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(context, { _, hour, min ->
            onPicked(String.format(Locale.US, "%02d:%02d", hour, min))
        }, h, m, false).show()
    }

    val adhkarEnabled = readingState.morningAdhkarReminder || readingState.eveningAdhkarReminder

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "الإشعارات",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(
                        onClick = { showInfoDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("notifications_info_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.accentGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "معلومات التذكيرات",
                                tint = palette.onAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. إشعارات الصلاة
                item {
                    NotificationSectionCard {
                        NotificationHeaderRow(
                            title = "إشعارات الصلاة",
                            statusText = if (prayerNotifyEnabled) "تشغيل (ON)" else "إيقاف (OFF)",
                            checked = prayerNotifyEnabled,
                            switchTag = "notify_prayer_switch",
                            onCheckedChange = { checked ->
                                onTogglePrayerNotify()
                                if (checked) ensureNotificationPermission()
                            }
                        )
                        if (prayerNotifyEnabled) {
                            Spacer(modifier = Modifier.height(14.dp))
                            NotificationSegmentedToggle(
                                options = listOf(
                                    ToggleSegmentOption("adhan", "الأذان", Icons.AutoMirrored.Rounded.VolumeUp),
                                    ToggleSegmentOption("notify", "إشعار فقط", Icons.AutoMirrored.Rounded.VolumeOff)
                                ),
                                selectedId = prayerNotifyMode,
                                testTagPrefix = "notify_prayer_mode",
                                onSelect = onSelectPrayerNotifyMode
                            )
                        }
                    }
                }

                // 2. تذكير بقراءة القرآن
                item {
                    NotificationSectionCard {
                        NotificationHeaderRow(
                            title = "تذكير بقراءة القرآن",
                            statusText = if (quranReminderEnabled) "تشغيل (ON)" else "إيقاف (OFF)",
                            checked = quranReminderEnabled,
                            switchTag = "notify_quran_switch",
                            onCheckedChange = { checked ->
                                onToggleQuranReminder()
                                if (checked) {
                                    ensureNotificationPermission()
                                    reminderPreviewPlayer.toggle(context, "quran", R.raw.reminder_quran)
                                } else {
                                    reminderPreviewPlayer.stop()
                                }
                            }
                        )
                    }
                }

                // 3. تذكير أذكار الصباح والمساء
                item {
                    NotificationSectionCard {
                        NotificationHeaderRow(
                            title = "تذكير أذكار الصباح والمساء",
                            statusText = if (adhkarEnabled) "تشغيل (ON)" else "إيقاف (OFF)",
                            checked = adhkarEnabled,
                            switchTag = "notify_adhkar_switch",
                            onCheckedChange = { checked ->
                                if (checked) {
                                    ensureNotificationPermission()
                                    if (!readingState.morningAdhkarReminder) onToggleMorningAdhkar()
                                    if (!readingState.eveningAdhkarReminder) onToggleEveningAdhkar()
                                } else {
                                    if (readingState.morningAdhkarReminder) onToggleMorningAdhkar()
                                    if (readingState.eveningAdhkarReminder) onToggleEveningAdhkar()
                                }
                            }
                        )
                        if (adhkarEnabled) {
                            Spacer(modifier = Modifier.height(12.dp))
                            NotificationTimeRow(
                                label = "أذكار الصباح",
                                timeLabel = ReminderNotificationHelper.formatTime12En(readingState.morningTime),
                                testTag = "notify_morning_time",
                                onClick = { pickTime(readingState.morningTime) { onUpdateTime("morning", it) } }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            NotificationTimeRow(
                                label = "أذكار المساء",
                                timeLabel = ReminderNotificationHelper.formatTime12En(readingState.eveningTime),
                                testTag = "notify_evening_time",
                                onClick = { pickTime(readingState.eveningTime) { onUpdateTime("evening", it) } }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            NotificationSegmentedToggle(
                                options = listOf(
                                    ToggleSegmentOption("sound", "إشعار وصوت", Icons.AutoMirrored.Rounded.VolumeUp),
                                    ToggleSegmentOption("notify", "إشعار فقط", Icons.AutoMirrored.Rounded.VolumeOff)
                                ),
                                selectedId = adhkarNotifyMode,
                                testTagPrefix = "notify_adhkar_mode",
                                onSelect = { mode ->
                                    onSelectAdhkarNotifyMode(mode)
                                    if (mode == "sound") {
                                        reminderPreviewPlayer.stop()
                                        reminderPreviewPlayer.toggle(context, "morning", R.raw.reminder_morning)
                                    } else {
                                        reminderPreviewPlayer.stop()
                                    }
                                }
                            )
                        }
                    }
                }

                // 4. الدعاء اليومي
                item {
                    NotificationSectionCard {
                        NotificationHeaderRow(
                            title = "الدعاء اليومي",
                            statusText = if (dailyDuaEnabled) "تشغيل (ON)" else "إيقاف (OFF)",
                            checked = dailyDuaEnabled,
                            switchTag = "notify_daily_dua_switch",
                            onCheckedChange = { checked ->
                                onToggleDailyDua()
                                if (checked) ensureNotificationPermission()
                            }
                        )
                    }
                }

                // 5. تذكير بالورد اليومي
                item {
                    val wirdTimeAr = ReminderNotificationHelper.formatTime12Ar(readingState.wirdTime)
                    NotificationSectionCard {
                        NotificationHeaderRow(
                            title = "تذكير بالورد اليومي",
                            statusText = if (readingState.dailyWirdReminder) {
                                "تشغيل (ON) · $wirdTimeAr"
                            } else {
                                "إيقاف (OFF)"
                            },
                            checked = readingState.dailyWirdReminder,
                            switchTag = "notify_wird_switch",
                            onSubtitleClick = if (readingState.dailyWirdReminder) {
                                { pickTime(readingState.wirdTime) { onUpdateTime("wird", it) } }
                            } else null,
                            onCheckedChange = { checked ->
                                onToggleDailyWird()
                                if (checked) ensureNotificationPermission()
                            }
                        )
                        if (readingState.dailyWirdReminder) {
                            Spacer(modifier = Modifier.height(14.dp))
                            NotificationSegmentedToggle(
                                options = listOf(
                                    ToggleSegmentOption("sound", "إشعار وصوت", Icons.AutoMirrored.Rounded.VolumeUp),
                                    ToggleSegmentOption("notify", "إشعار فقط", Icons.AutoMirrored.Rounded.VolumeOff)
                                ),
                                selectedId = wirdNotifyMode,
                                testTagPrefix = "notify_wird_mode",
                                onSelect = { mode ->
                                    onSelectWirdNotifyMode(mode)
                                    if (mode == "sound") {
                                        reminderPreviewPlayer.stop()
                                        reminderPreviewPlayer.toggle(context, "quran", R.raw.reminder_quran)
                                    } else {
                                        reminderPreviewPlayer.stop()
                                    }
                                }
                            )
                        }
                    }
                }

                // 6. التذكير بالاستعاذة قبل التلاوة
                item {
                    NotificationSectionCard {
                        NotificationHeaderRow(
                            title = "التذكير بالاستعاذة قبل التلاوة",
                            statusText = if (istiadhaEnabled) "تشغيل (ON)" else "إيقاف (OFF)",
                            checked = istiadhaEnabled,
                            switchTag = "notify_istiadha_switch",
                            onCheckedChange = { onToggleIstiadha() }
                        )
                    }
                }

                // 7. تذكير مخصص
                item {
                    NotificationSectionCard {
                        NotificationHeaderRow(
                            title = "تذكير مخصص",
                            statusText = if (customRemindersEnabled) "تشغيل (ON)" else "إيقاف (OFF)",
                            checked = customRemindersEnabled,
                            switchTag = "notify_custom_master_switch",
                            onCheckedChange = { checked ->
                                onToggleCustomRemindersEnabled()
                                if (checked) ensureNotificationPermission()
                            }
                        )
                        if (customRemindersEnabled) {
                            Spacer(modifier = Modifier.height(14.dp))
                            NotificationSegmentedToggle(
                                options = listOf(
                                    ToggleSegmentOption("sound", "إشعار وصوت", Icons.AutoMirrored.Rounded.VolumeUp),
                                    ToggleSegmentOption("notify", "إشعار فقط", Icons.AutoMirrored.Rounded.VolumeOff)
                                ),
                                selectedId = customRemindersNotifyMode,
                                testTagPrefix = "notify_custom_mode",
                                onSelect = { mode ->
                                    onSelectCustomRemindersNotifyMode(mode)
                                    if (mode == "sound") {
                                        val firstReady = customReminders.firstOrNull {
                                            CustomReminderVoiceSynthesizer.hasOfflineAudio(context, it.id)
                                        }
                                        if (firstReady != null) {
                                            val file = CustomReminderVoiceSynthesizer.audioFile(context, firstReady.id)
                                            reminderPreviewPlayer.toggleFile(context, "custom_${firstReady.id}", file)
                                        }
                                    } else {
                                        reminderPreviewPlayer.stop()
                                    }
                                }
                            )
                            if (customReminders.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    customReminders.forEach { rem ->
                                        val audioState = customReminderAudioStates[rem.id]
                                            ?: if (CustomReminderVoiceSynthesizer.hasOfflineAudio(context, rem.id)) "ready" else "missing"
                                        val previewKey = "custom_${rem.id}"
                                        val isPlaying = playingPreviewKey == previewKey
                                        val scheduleLabel = ReminderNotificationHelper.formatIntervalLabel(
                                            rem.intervalMinutes,
                                            rem.time
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = palette.bgBottom.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.85f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("custom_reminder_card_${rem.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = rem.title,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.5.sp,
                                                    color = palette.accentGoldBright,
                                                    textAlign = TextAlign.Start,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Schedule,
                                                            contentDescription = null,
                                                            tint = palette.accentGold,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = scheduleLabel,
                                                            fontFamily = CairoFontFamily,
                                                            fontSize = 13.5.sp,
                                                            color = palette.accentGoldBright
                                                        )
                                                    }
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        // Offline male voice play / download / loading indicator
                                                        when (audioState) {
                                                            "downloading" -> {
                                                                Box(
                                                                    modifier = Modifier.size(48.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    CircularProgressIndicator(
                                                                        strokeWidth = 2.dp,
                                                                        color = palette.accentGold,
                                                                        modifier = Modifier.size(18.dp)
                                                                    )
                                                                }
                                                            }
                                                            "ready" -> {
                                                                IconButton(
                                                                    onClick = {
                                                                        val file = CustomReminderVoiceSynthesizer.audioFile(context, rem.id)
                                                                        reminderPreviewPlayer.toggleFile(context, previewKey, file)
                                                                    },
                                                                    modifier = Modifier.testTag("custom_reminder_play_${rem.id}")
                                                                ) {
                                                                    Icon(
                                                                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                                        contentDescription = "تشغيل الصوت بدون نت",
                                                                        tint = palette.accentGold,
                                                                        modifier = Modifier.size(22.dp)
                                                                    )
                                                                }
                                                            }
                                                            else -> {
                                                                IconButton(
                                                                    onClick = {
                                                                        onRetryDownloadCustomReminder(rem)
                                                                        Toast.makeText(
                                                                            context,
                                                                            "جارٍ تحميل الصوت ليعمل بدون نت...",
                                                                            Toast.LENGTH_SHORT
                                                                        ).show()
                                                                    },
                                                                    modifier = Modifier.testTag("custom_reminder_download_${rem.id}")
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Outlined.Download,
                                                                        contentDescription = "تحميل الصوت بدون نت",
                                                                        tint = palette.textSecondary,
                                                                        modifier = Modifier.size(20.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                editingReminderId = rem.id
                                                                reminderTitle = rem.title
                                                                reminderTime = rem.time
                                                                reminderIntervalMinutes = rem.intervalMinutes
                                                                showAddReminderDialog = true
                                                            },
                                                            modifier = Modifier.testTag("custom_reminder_edit_${rem.id}")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Edit,
                                                                contentDescription = "تعديل التذكير",
                                                                tint = palette.accentGold,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                if (isPlaying) reminderPreviewPlayer.stop()
                                                                onDeleteCustomReminder(rem.id)
                                                            },
                                                            modifier = Modifier.testTag("custom_reminder_delete_${rem.id}")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Cancel,
                                                                contentDescription = "حذف التذكير",
                                                                tint = palette.accentGold,
                                                                modifier = Modifier.size(21.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = if (audioState == "ready") palette.accentGold else palette.textSecondary.copy(alpha = 0.6f),
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = when (audioState) {
                                                            "ready" -> "تم تحميل صوت الرجل • يعمل بدون نت"
                                                            "downloading" -> "جارٍ توليد وتحميل صوت الرجل..."
                                                            "error" -> "تعذر التحميل • اضغط أيقونة التحميل لإعادة المحاولة"
                                                            else -> "اضغط أيقونة التحميل لحفظ الصوت بدون نت"
                                                        },
                                                        fontFamily = CairoFontFamily,
                                                        fontSize = 11.5.sp,
                                                        color = if (audioState == "ready") {
                                                            palette.accentGold.copy(alpha = 0.9f)
                                                        } else {
                                                            palette.textSecondary
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        editingReminderId = null
                                        reminderTitle = ""
                                        reminderTime = "09:00"
                                        reminderIntervalMinutes = 60
                                        showAddReminderDialog = true
                                    }
                                    .testTag("notifications_add_custom"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = palette.accentGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "إضافة تذكير مخصص",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = palette.accentGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        val areEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        RemindersInfoDialog(
            notificationsEnabledInSystem = areEnabled,
            onOpenSystemSettings = {
                try {
                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                    } else {
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = android.net.Uri.parse("package:${context.packageName}")
                        }
                    }
                    context.startActivity(intent)
                } catch (_: Exception) {
                }
            },
            onDismiss = { showInfoDialog = false }
        )
    }

    if (showAddReminderDialog) {
        val isEditing = editingReminderId != null
        val intervalOptions = listOf(
            30 to "كل ٣٠ د",
            60 to "كل ساعة",
            120 to "كل ساعتين",
            0 to "يومياً"
        )
        AlertDialog(
            onDismissRequest = { showAddReminderDialog = false },
            containerColor = palette.dialogSurface,
            title = {
                Text(
                    text = if (isEditing) "تعديل التذكير المخصص" else "إضافة تذكير مخصص",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.accentGold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = reminderTitle,
                        onValueChange = { reminderTitle = it },
                        placeholder = {
                            Text(
                                text = "مثال: اللهم صل وسلم على نبينا محمد",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.textSecondary
                            )
                        },
                        label = {
                            Text(
                                text = "نص التذكير",
                                fontFamily = CairoFontFamily,
                                color = palette.textSecondary
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = CairoFontFamily,
                            fontSize = 15.sp,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Start,
                            textDirection = TextDirection.ContentOrRtl
                        ),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentGold,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            cursorColor = palette.accentGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_reminder_text_input")
                    )
                    Text(
                        text = "التكرار:",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = palette.accentGold
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        intervalOptions.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (mins, label) ->
                                    val selected = reminderIntervalMinutes == mins
                                    FilterChip(
                                        selected = selected,
                                        onClick = { reminderIntervalMinutes = mins },
                                        label = {
                                            Text(
                                                text = label,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 12.5.sp,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accentGold,
                                            selectedLabelColor = palette.onAccent,
                                            labelColor = palette.textPrimary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (reminderIntervalMinutes == 0) {
                        OutlinedButton(
                            onClick = { pickTime(reminderTime) { reminderTime = it } },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, palette.accentGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = palette.accentGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "الوقت: ${ReminderNotificationHelper.formatTime12Ar(reminderTime)}",
                                fontFamily = CairoFontFamily,
                                color = palette.accentGold
                            )
                        }
                    }
                    Text(
                        text = "سيتم تحويل النص تلقائياً إلى نفس صوت الرجل وتحميله ليعمل بدون نت.",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = palette.textSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        ensureNotificationPermission()
                        val clean = reminderTitle.trim().ifBlank { "اللهم صل وسلم على نبينا محمد" }
                        val editId = editingReminderId
                        if (editId != null) {
                            onUpdateCustomReminder(editId, clean, reminderTime, reminderIntervalMinutes)
                        } else {
                            onAddCustomReminder(clean, reminderTime, reminderIntervalMinutes)
                        }
                        Toast.makeText(
                            context,
                            "تم الحفظ وجارٍ تحميل صوت الرجل ليعمل بدون نت",
                            Toast.LENGTH_SHORT
                        ).show()
                        reminderTitle = ""
                        editingReminderId = null
                        showAddReminderDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                    modifier = Modifier.testTag("custom_reminder_save_button")
                ) {
                    Text(
                        text = if (isEditing) "حفظ" else "إضافة",
                        fontFamily = CairoFontFamily,
                        color = palette.onAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    editingReminderId = null
                    showAddReminderDialog = false
                }) {
                    Text("إلغاء", fontFamily = CairoFontFamily, color = palette.textSecondary)
                }
            }
        )
    }
}

private data class ToggleSegmentOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun NotificationSectionCard(
    content: @Composable () -> Unit
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.cardFill,
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun NotificationHeaderRow(
    title: String,
    statusText: String,
    checked: Boolean,
    switchTag: String,
    onSubtitleClick: (() -> Unit)? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp,
                lineHeight = 23.sp,
                color = palette.accentGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = statusText,
                fontFamily = CairoFontFamily,
                fontSize = 12.5.sp,
                color = if (checked) palette.accentGold.copy(alpha = 0.88f) else palette.textSecondary,
                modifier = if (onSubtitleClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSubtitleClick)
                        .padding(vertical = 2.dp)
                } else {
                    Modifier
                }
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                checkedTrackColor = palette.accentGold,
                uncheckedThumbColor = androidx.compose.ui.graphics.Color.White,
                uncheckedTrackColor = palette.bgBottom.copy(alpha = 0.85f),
                uncheckedBorderColor = palette.cardBorder
            ),
            modifier = Modifier.testTag(switchTag)
        )
    }
}

@Composable
private fun NotificationTimeRow(
    label: String,
    timeLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            color = palette.accentGold.copy(alpha = 0.92f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = palette.accentGold.copy(alpha = 0.9f),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = timeLabel,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = palette.accentGold.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun NotificationSegmentedToggle(
    options: List<ToggleSegmentOption>,
    selectedId: String,
    testTagPrefix: String,
    onSelect: (String) -> Unit
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.bgBottom.copy(alpha = 0.68f),
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val selected = selectedId == option.id
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) palette.accentGold else androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(option.id) }
                        .testTag("${testTagPrefix}_${option.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = if (selected) palette.onAccent else palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = option.label,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (selected) palette.onAccent else palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RemindersInfoDialog(
    notificationsEnabledInSystem: Boolean,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.dialogSurface,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp)
            ) {
                Text(
                    text = "معلومات التذكيرات",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "لكي تعمل التذكيرات في موعدها، يجب تفعيل إشعارات التطبيق من إعدادات الهاتف. عند إيقاف الإشعارات، لن تظهر تنبيهات التذكير.",
                    fontFamily = CairoFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 25.sp,
                    color = palette.textPrimary.copy(alpha = 0.9f),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!notificationsEnabledInSystem) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onOpenSystemSettings,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("notifications_open_system_settings")
                    ) {
                        Text(
                            text = "فتح إعدادات الإشعارات",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = palette.onAccent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("notifications_info_close")
                    ) {
                        Text(
                            text = "إغلاق",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = palette.accentGold
                        )
                    }
                }
            }
        }
    }
}
