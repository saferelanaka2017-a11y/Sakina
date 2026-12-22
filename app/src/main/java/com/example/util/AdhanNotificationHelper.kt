package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ReadingStateEntity
import com.example.data.model.PrayerTimeItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.TimeZone

/**
 * Manages bundled Muezzin Adhan audio previews, notification channels,
 * and AlarmManager scheduling for the 5 obligatory daily prayers.
 */
object AdhanNotificationHelper {
    const val CHANNEL_ADHAN_DEFAULT = "sakina_adhan_default_v1"
    const val CHANNEL_ADHAN_FAJR = "sakina_adhan_fajr_v1"
    const val CHANNEL_SILENT_NOTIFY = "sakina_prayer_notify_v1"

    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_NOTIFY_MODE = "extra_notify_mode"
    const val EXTRA_USE_FAJR_ADHAN = "extra_use_fajr_adhan"

    private const val REQUEST_CODE_BASE = 4100

    private val OBLIGATORY_PRAYERS = listOf(
        "Fajr" to "الفجر",
        "Dhuhr" to "الظهر",
        "Asr" to "العصر",
        "Maghrib" to "المغرب",
        "Isha" to "العشاء"
    )

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun rawAudioUri(context: Context, rawResId: Int): Uri =
        Uri.parse("android.resource://${context.packageName}/$rawResId")

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val defaultChannel = NotificationChannel(
            CHANNEL_ADHAN_DEFAULT,
            "أذان الصلاة (المؤذن الافتراضي)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تشغيل صوت المؤذن الافتراضي عند دخول وقت الصلاة"
            setSound(rawAudioUri(context, R.raw.adhan_default), alarmAttrs)
            enableVibration(true)
        }

        val fajrChannel = NotificationChannel(
            CHANNEL_ADHAN_FAJR,
            "أذان الفجر",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تشغيل أذان الفجر الخاص عند دخول وقت الفجر"
            setSound(rawAudioUri(context, R.raw.adhan_fajr), alarmAttrs)
            enableVibration(true)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT_NOTIFY,
            "إشعار مواقيت الصلاة",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "إشعار نصي عند دخول وقت الصلاة بدون صوت الأذان"
            setSound(null, null)
            enableVibration(true)
        }

        nm.createNotificationChannel(defaultChannel)
        nm.createNotificationChannel(fajrChannel)
        nm.createNotificationChannel(silentChannel)
    }

    fun scheduleUpcomingPrayers(
        context: Context,
        prayerTimes: List<PrayerTimeItem>,
        notifyEnabled: Boolean,
        notifyMode: String,
        useFajrAdhanAtFajr: Boolean,
        timeZoneId: String? = null
    ) {
        ensureChannels(context)
        if (!notifyEnabled) {
            cancelAll(context)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val tz = if (!timeZoneId.isNullOrBlank()) TimeZone.getTimeZone(timeZoneId) else TimeZone.getDefault()
        val nowMs = System.currentTimeMillis()

        OBLIGATORY_PRAYERS.forEachIndexed { idx, (key, arName) ->
            val item = prayerTimes.firstOrNull { it.nameArabic == arName } ?: return@forEachIndexed
            val (hour24, minute) = parseHourMinute(item.timeFormatted)
            val triggerCal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMs
                set(Calendar.HOUR_OF_DAY, hour24)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= nowMs + 5_000L) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_KEY, key)
                putExtra(EXTRA_PRAYER_NAME, arName)
                putExtra(EXTRA_NOTIFY_MODE, notifyMode)
                putExtra(EXTRA_USE_FAJR_ADHAN, useFajrAdhanAtFajr)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_BASE + idx + 1,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerCal.timeInMillis,
                            pending
                        )
                    } else {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerCal.timeInMillis,
                            pending
                        )
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerCal.timeInMillis,
                        pending
                    )
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerCal.timeInMillis,
                    pending
                )
            }
        }
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        OBLIGATORY_PRAYERS.indices.forEach { idx ->
            val intent = Intent(context, AdhanAlarmReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_BASE + idx + 1,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
    }

    private fun parseHourMinute(timeStr: String): Pair<Int, Int> {
        val normalized = timeStr
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3').replace('٤', '4')
            .replace('٥', '5').replace('٦', '6').replace('٧', '7').replace('٨', '8').replace('٩', '9')
        val match = Regex("""(\d{1,2}):(\d{2})""").find(normalized) ?: return 12 to 0
        var hour = match.groupValues[1].toIntOrNull() ?: 12
        val minute = match.groupValues[2].toIntOrNull() ?: 0
        if (timeStr.contains("م") && hour < 12) hour += 12
        if (timeStr.contains("ص") && hour == 12) hour = 0
        return hour to minute
    }
}

class AdhanAlarmReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        if (!AdhanNotificationHelper.hasNotificationPermission(context)) return
        AdhanNotificationHelper.ensureChannels(context)

        val prayerKey = intent.getStringExtra(AdhanNotificationHelper.EXTRA_PRAYER_KEY).orEmpty()
        val prayerName = intent.getStringExtra(AdhanNotificationHelper.EXTRA_PRAYER_NAME).orEmpty().ifBlank { "الصلاة" }
        val prefs = AppPreferences(context)
        if (!prefs.prayerNotifyEnabled) return

        val notifyMode = intent.getStringExtra(AdhanNotificationHelper.EXTRA_NOTIFY_MODE) ?: prefs.prayerNotifyMode
        val useFajrAdhan = if (intent.hasExtra(AdhanNotificationHelper.EXTRA_USE_FAJR_ADHAN)) {
            intent.getBooleanExtra(AdhanNotificationHelper.EXTRA_USE_FAJR_ADHAN, prefs.useFajrAdhanAtFajr)
        } else {
            prefs.useFajrAdhanAtFajr
        }

        val isFajrSpecial = prayerKey == "Fajr" && useFajrAdhan
        val channelId = when {
            notifyMode != "adhan" -> AdhanNotificationHelper.CHANNEL_SILENT_NOTIFY
            isFajrSpecial -> AdhanNotificationHelper.CHANNEL_ADHAN_FAJR
            else -> AdhanNotificationHelper.CHANNEL_ADHAN_DEFAULT
        }
        val bodyText = if (isFajrSpecial) {
            "حي على الصلاة • الصلاة خير من النوم"
        } else {
            "حي على الصلاة • حي على الفلاح"
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            prayerKey.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle("حان الآن وقت صلاة $prayerName")
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        val notifId = 5100 + prayerKey.hashCode().and(0xFF)
        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}

/**
 * Lightweight local MediaPlayer wrapper for previewing the bundled default
 * and Fajr Adhan MP3 files inside Prayer Times and Notifications screens.
 */
class AdhanPreviewPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private val _playingKey = MutableStateFlow<String?>(null)
    val playingKey: StateFlow<String?> = _playingKey.asStateFlow()

    fun toggle(context: Context, key: String, rawResId: Int) {
        if (_playingKey.value == key) {
            stop()
            return
        }
        stop()
        try {
            val mp = MediaPlayer.create(context.applicationContext, rawResId) ?: return
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setOnCompletionListener {
                releaseInternal()
            }
            mp.setOnErrorListener { _, _, _ ->
                releaseInternal()
                true
            }
            mediaPlayer = mp
            _playingKey.value = key
            mp.start()
        } catch (_: Exception) {
            releaseInternal()
        }
    }

    fun toggleFile(context: Context, key: String, file: java.io.File) {
        if (_playingKey.value == key) {
            stop()
            return
        }
        stop()
        if (!file.exists() || file.length() <= 0L) return
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener { releaseInternal() }
                setOnErrorListener { _, _, _ ->
                    releaseInternal()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            _playingKey.value = key
        } catch (_: Exception) {
            releaseInternal()
        }
    }

    fun stop() {
        releaseInternal()
    }

    fun release() {
        releaseInternal()
    }

    private fun releaseInternal() {
        val current = mediaPlayer
        mediaPlayer = null
        _playingKey.value = null
        try {
            if (current != null) {
                if (current.isPlaying) current.stop()
                current.release()
            }
        } catch (_: Exception) {
        }
    }
}

/**
 * Schedules and delivers daily Islamic reminders (Adhkar, Wird, Quran reading,
 * Daily Dua) and user-created custom reminders via AlarmManager.
 */
object ReminderNotificationHelper {
    const val CHANNEL_REMINDER_MORNING = "sakina_reminder_morning_v2"
    const val CHANNEL_REMINDER_EVENING = "sakina_reminder_evening_v2"
    const val CHANNEL_REMINDER_QURAN = "sakina_reminder_quran_v2"
    const val CHANNEL_REMINDER_SILENT = "sakina_reminder_silent_v2"

    const val KIND_MORNING = "morning"
    const val KIND_EVENING = "evening"
    const val KIND_QURAN = "quran"
    const val KIND_CUSTOM = "custom"
    const val KIND_OTHER = "other"

    private const val EXTRA_TITLE = "extra_rem_title"
    private const val EXTRA_BODY = "extra_rem_body"
    private const val EXTRA_WITH_SOUND = "extra_rem_sound"
    private const val EXTRA_KIND = "extra_rem_kind"
    private const val EXTRA_CUSTOM_ID = "extra_rem_custom_id"
    private const val EXTRA_INTERVAL_MINUTES = "extra_rem_interval_min"
    private const val EXTRA_REQUEST_CODE = "extra_rem_code"
    private const val EXTRA_HOUR = "extra_rem_hour"
    private const val EXTRA_MINUTE = "extra_rem_minute"

    private const val CODE_MORNING_ADHKAR = 6101
    private const val CODE_EVENING_ADHKAR = 6102
    private const val CODE_DAILY_WIRD = 6103
    private const val CODE_QURAN_REMINDER = 6104
    private const val CODE_DAILY_DUA = 6105
    private const val CODE_CUSTOM_BASE = 6200
    private const val MAX_CUSTOM_SLOTS = 20

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val morningChannel = NotificationChannel(
            CHANNEL_REMINDER_MORNING,
            "تذكير أذكار الصباح (صوت)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "ابدأ يومك بذكر الله ولا تنسَ أذكار الصباح"
            setSound(AdhanNotificationHelper.rawAudioUri(context, R.raw.reminder_morning), audioAttrs)
            enableVibration(true)
        }

        val eveningChannel = NotificationChannel(
            CHANNEL_REMINDER_EVENING,
            "تذكير أذكار المساء (صوت)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "لا تنسَ أذكار المساء وحصّن نفسك بذكر الله"
            setSound(AdhanNotificationHelper.rawAudioUri(context, R.raw.reminder_evening), audioAttrs)
            enableVibration(true)
        }

        val quranChannel = NotificationChannel(
            CHANNEL_REMINDER_QURAN,
            "تذكير قراءة القرآن والورد (صوت)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تذكير: حان وقت قراءة القرآن الكريم"
            setSound(AdhanNotificationHelper.rawAudioUri(context, R.raw.reminder_quran), audioAttrs)
            enableVibration(true)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_REMINDER_SILENT,
            "التذكيرات الصامتة",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تنبيهات الأذكار والورد اليومي بدون صوت"
            setSound(null, null)
            enableVibration(true)
        }

        nm.createNotificationChannel(morningChannel)
        nm.createNotificationChannel(eveningChannel)
        nm.createNotificationChannel(quranChannel)
        nm.createNotificationChannel(silentChannel)
    }

    fun syncAllReminders(
        context: Context,
        readingState: ReadingStateEntity,
        quranReminderEnabled: Boolean,
        adhkarNotifyMode: String,
        wirdNotifyMode: String,
        dailyDuaEnabled: Boolean,
        customRemindersEnabled: Boolean,
        customRemindersNotifyMode: String = "sound",
        customReminders: List<CustomReminder>
    ) {
        ensureChannels(context)

        // Morning Adhkar
        if (readingState.morningAdhkarReminder) {
            val (h, m) = parseTime24(readingState.morningTime, 9, 0)
            scheduleDaily(
                context, CODE_MORNING_ADHKAR, h, m,
                title = "أذكار الصباح",
                body = "ابدأ يومك بذكر الله ولا تنسَ أذكار الصباح",
                withSound = adhkarNotifyMode == "sound",
                kind = KIND_MORNING
            )
        } else {
            cancel(context, CODE_MORNING_ADHKAR)
        }

        // Evening Adhkar
        if (readingState.eveningAdhkarReminder) {
            val (h, m) = parseTime24(readingState.eveningTime, 18, 30)
            scheduleDaily(
                context, CODE_EVENING_ADHKAR, h, m,
                title = "أذكار المساء",
                body = "لا تنسَ أذكار المساء وحصّن نفسك بذكر الله",
                withSound = adhkarNotifyMode == "sound",
                kind = KIND_EVENING
            )
        } else {
            cancel(context, CODE_EVENING_ADHKAR)
        }

        // Daily Wird
        if (readingState.dailyWirdReminder) {
            val (h, m) = parseTime24(readingState.wirdTime, 20, 0)
            scheduleDaily(
                context, CODE_DAILY_WIRD, h, m,
                title = "تذكير بالورد اليومي",
                body = "حان وقت قراءة القرآن الكريم",
                withSound = wirdNotifyMode == "sound",
                kind = KIND_QURAN
            )
        } else {
            cancel(context, CODE_DAILY_WIRD)
        }

        // Quran reading reminder (daily gentle reminder at 21:00)
        if (quranReminderEnabled) {
            scheduleDaily(
                context, CODE_QURAN_REMINDER, 21, 0,
                title = "تذكير بقراءة القرآن",
                body = "حان وقت قراءة القرآن الكريم",
                withSound = true,
                kind = KIND_QURAN
            )
        } else {
            cancel(context, CODE_QURAN_REMINDER)
        }

        // Daily Dua (morning 08:00)
        if (dailyDuaEnabled) {
            val hijriDetails = ArabicUtils.getCurrentHijriDateDetails(AppPreferences(context).hijriDayOffset)
            scheduleDaily(
                context, CODE_DAILY_DUA, 8, 0,
                title = "الدعاء اليومي",
                body = ArabicUtils.getDailyFooterDua(hijriDetails),
                withSound = true,
                kind = KIND_MORNING
            )
        } else {
            cancel(context, CODE_DAILY_DUA)
        }

        // Custom reminders
        for (i in 0 until MAX_CUSTOM_SLOTS) {
            cancel(context, CODE_CUSTOM_BASE + i)
        }
        if (customRemindersEnabled) {
            val withSound = customRemindersNotifyMode == "sound"
            customReminders.filter { it.enabled }.take(MAX_CUSTOM_SLOTS).forEachIndexed { idx, rem ->
                val (h, m) = parseTime24(rem.time, 9, 0)
                if (rem.intervalMinutes > 0) {
                    scheduleInterval(
                        context = context,
                        requestCode = CODE_CUSTOM_BASE + idx,
                        intervalMinutes = rem.intervalMinutes,
                        title = rem.title,
                        body = "تذكير مخصص من تطبيق سكينة",
                        withSound = withSound,
                        customId = rem.id
                    )
                } else {
                    scheduleDaily(
                        context = context,
                        requestCode = CODE_CUSTOM_BASE + idx,
                        hour24 = h,
                        minute = m,
                        title = rem.title,
                        body = "تذكير مخصص من تطبيق سكينة",
                        withSound = withSound,
                        kind = KIND_CUSTOM,
                        customId = rem.id
                    )
                }
            }
        }
    }

    internal fun scheduleInterval(
        context: Context,
        requestCode: Int,
        intervalMinutes: Int,
        title: String,
        body: String,
        withSound: Boolean,
        customId: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val safeMinutes = intervalMinutes.coerceAtLeast(15)
        val triggerAt = System.currentTimeMillis() + safeMinutes * 60_000L
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_WITH_SOUND, withSound)
            putExtra(EXTRA_KIND, KIND_CUSTOM)
            putExtra(EXTRA_CUSTOM_ID, customId)
            putExtra(EXTRA_INTERVAL_MINUTES, safeMinutes)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(alarmManager, triggerAt, pending)
    }

    internal fun scheduleDaily(
        context: Context,
        requestCode: Int,
        hour24: Int,
        minute: Int,
        title: String,
        body: String,
        withSound: Boolean,
        kind: String = KIND_OTHER,
        customId: String = ""
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nowMs = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_WITH_SOUND, withSound)
            putExtra(EXTRA_KIND, kind)
            putExtra(EXTRA_CUSTOM_ID, customId)
            putExtra(EXTRA_INTERVAL_MINUTES, 0)
            putExtra(EXTRA_REQUEST_CODE, requestCode)
            putExtra(EXTRA_HOUR, hour24)
            putExtra(EXTRA_MINUTE, minute)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(alarmManager, cal.timeInMillis, pending)
    }

    private fun scheduleExactOrFallback(
        alarmManager: AlarmManager,
        triggerAtMs: Long,
        pending: PendingIntent
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pending)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pending)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pending)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pending)
        }
    }

    private fun cancel(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    private fun parseTime24(timeStr: String, defaultH: Int, defaultM: Int): Pair<Int, Int> {
        val parts = timeStr.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: defaultH
        val m = parts.getOrNull(1)?.toIntOrNull() ?: defaultM
        return h.coerceIn(0, 23) to m.coerceIn(0, 59)
    }

    fun formatTime12En(timeStr: String): String {
        val (h24, m) = parseTime24(timeStr, 9, 0)
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(java.util.Locale.US, "%d:%02d %s", h12, m, suffix)
    }

    fun formatIntervalLabel(intervalMinutes: Int, timeStr: String): String = when (intervalMinutes) {
        30 -> "كل ٣٠ دقيقة"
        60 -> "كل ساعة"
        120 -> "كل ساعتين"
        180 -> "كل ٣ ساعات"
        360 -> "كل ٦ ساعات"
        else -> if (intervalMinutes > 0) "كل $intervalMinutes دقيقة" else "يومياً • ${formatTime12Ar(timeStr)}"
    }

    fun formatTime12Ar(timeStr: String): String {
        val (h24, m) = parseTime24(timeStr, 20, 0)
        val suffix = if (h24 >= 12) "م" else "ص"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(java.util.Locale.US, "%d:%02d %s", h12, m, suffix)
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        if (!AdhanNotificationHelper.hasNotificationPermission(context)) return
        ReminderNotificationHelper.ensureChannels(context)

        val title = intent.getStringExtra("extra_rem_title").orEmpty().ifBlank { "تذكير" }
        val body = intent.getStringExtra("extra_rem_body").orEmpty().ifBlank { "تذكير من تطبيق سكينة" }
        val withSound = intent.getBooleanExtra("extra_rem_sound", true)
        val kind = intent.getStringExtra("extra_rem_kind").orEmpty()
        val customId = intent.getStringExtra("extra_rem_custom_id").orEmpty()
        val intervalMinutes = intent.getIntExtra("extra_rem_interval_min", 0)
        val reqCode = intent.getIntExtra("extra_rem_code", 6100)
        val hour = intent.getIntExtra("extra_rem_hour", 9)
        val minute = intent.getIntExtra("extra_rem_minute", 0)

        val isCustom = kind == ReminderNotificationHelper.KIND_CUSTOM
        val channelId = if (!withSound || isCustom) {
            ReminderNotificationHelper.CHANNEL_REMINDER_SILENT
        } else {
            when (kind) {
                ReminderNotificationHelper.KIND_EVENING -> ReminderNotificationHelper.CHANNEL_REMINDER_EVENING
                ReminderNotificationHelper.KIND_QURAN -> ReminderNotificationHelper.CHANNEL_REMINDER_QURAN
                else -> ReminderNotificationHelper.CHANNEL_REMINDER_MORNING
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            reqCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(if (withSound) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        NotificationManagerCompat.from(context).notify(reqCode, notification)

        // Reschedule next trigger
        if (isCustom && intervalMinutes > 0) {
            ReminderNotificationHelper.scheduleInterval(
                context, reqCode, intervalMinutes, title, body, withSound, customId
            )
        } else {
            ReminderNotificationHelper.scheduleDaily(
                context, reqCode, hour, minute, title, body, withSound, kind, customId
            )
        }

        // Play the user's downloaded offline male voice MP3 for custom reminders
        if (isCustom && withSound && customId.isNotBlank() &&
            CustomReminderVoiceSynthesizer.hasOfflineAudio(context, customId)
        ) {
            val file = CustomReminderVoiceSynthesizer.audioFile(context, customId)
            val pendingResult = goAsync()
            CustomReminderVoiceSynthesizer.playOfflineFileOnce(context, file) {
                try {
                    pendingResult.finish()
                } catch (_: Exception) {
                }
            }
        }
    }
}


