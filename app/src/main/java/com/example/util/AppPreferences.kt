package com.example.util

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

enum class AppThemeMode(val id: String, val labelArabic: String, val isDark: Boolean) {
    NAVY("navy", "كحلي", true),
    IVORY("ivory", "عاجي", false),
    BURGUNDY("burgundy", "عنابي", true),
    BLACK_GOLD("black_gold", "أسود وذهبي", true),
    CARAMEL("caramel", "كراميل", false),
    CHARCOAL("charcoal", "رمادي فحمي", true),
    OLIVE("olive", "زيتي", true),
    BEIGE("beige", "بيج", false),
    BROWN("brown", "بني", true);

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: NAVY
    }
}

data class ManualReadingSave(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val page: Int,
    val savedAtMs: Long
)

data class CustomReminder(
    val id: String,
    val title: String,
    val time: String,
    val enabled: Boolean = true,
    val intervalMinutes: Int = 0
)

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var hijriDayOffset: Int
        get() = prefs.getInt(KEY_HIJRI_OFFSET, 0).coerceIn(-2, 2)
        set(value) = prefs.edit { putInt(KEY_HIJRI_OFFSET, value.coerceIn(-2, 2)) }

    var themeMode: AppThemeMode
        get() = AppThemeMode.fromId(prefs.getString(KEY_THEME_MODE, AppThemeMode.NAVY.id))
        set(value) = prefs.edit { putString(KEY_THEME_MODE, value.id) }

    var readerBgIndex: Int
        get() = prefs.getInt(KEY_READER_BG_INDEX, 0).coerceIn(0, 15)
        set(value) = prefs.edit { putInt(KEY_READER_BG_INDEX, value.coerceIn(0, 15)) }

    var readerBold: Boolean
        get() = prefs.getBoolean(KEY_READER_BOLD, false)
        set(value) = prefs.edit { putBoolean(KEY_READER_BOLD, value) }

    var audioRepeatCount: Int
        get() = prefs.getInt(KEY_AUDIO_REPEAT, 1).coerceIn(1, 3)
        set(value) = prefs.edit { putInt(KEY_AUDIO_REPEAT, value.coerceIn(1, 3)) }

    var prayerNotifyEnabled: Boolean
        get() = prefs.getBoolean(KEY_PRAYER_NOTIFY_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_PRAYER_NOTIFY_ENABLED, value) }

    var prayerNotifyMode: String
        get() = prefs.getString(KEY_PRAYER_NOTIFY_MODE, "adhan").orEmpty().ifBlank { "adhan" }
        set(value) = prefs.edit { putString(KEY_PRAYER_NOTIFY_MODE, value) }

    var adhanSoundId: String
        get() = prefs.getString(KEY_ADHAN_SOUND_ID, "default_muezzin").orEmpty().ifBlank { "default_muezzin" }
        set(value) = prefs.edit { putString(KEY_ADHAN_SOUND_ID, value) }

    var useFajrAdhanAtFajr: Boolean
        get() = prefs.getBoolean(KEY_USE_FAJR_ADHAN, true)
        set(value) = prefs.edit { putBoolean(KEY_USE_FAJR_ADHAN, value) }

    var quranReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_QURAN_REMINDER_ENABLED, false)
        set(value) = prefs.edit { putBoolean(KEY_QURAN_REMINDER_ENABLED, value) }

    var adhkarNotifyMode: String
        get() = prefs.getString(KEY_ADHKAR_NOTIFY_MODE, "sound").orEmpty().ifBlank { "sound" }
        set(value) = prefs.edit { putString(KEY_ADHKAR_NOTIFY_MODE, value) }

    var wirdNotifyMode: String
        get() = prefs.getString(KEY_WIRD_NOTIFY_MODE, "sound").orEmpty().ifBlank { "sound" }
        set(value) = prefs.edit { putString(KEY_WIRD_NOTIFY_MODE, value) }

    var dailyDuaEnabled: Boolean
        get() = prefs.getBoolean(KEY_DAILY_DUA_ENABLED, false)
        set(value) = prefs.edit { putBoolean(KEY_DAILY_DUA_ENABLED, value) }

    var customRemindersEnabled: Boolean
        get() = prefs.getBoolean(KEY_CUSTOM_REMINDERS_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_CUSTOM_REMINDERS_ENABLED, value) }

    var customRemindersNotifyMode: String
        get() = prefs.getString(KEY_CUSTOM_REMINDERS_NOTIFY_MODE, "sound").orEmpty().ifBlank { "sound" }
        set(value) = prefs.edit { putString(KEY_CUSTOM_REMINDERS_NOTIFY_MODE, value) }

    var istiadhaEnabled: Boolean
        get() = prefs.getBoolean(KEY_ISTIADHA_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_ISTIADHA_ENABLED, value) }

    var selectedCityIndex: Int
        get() = prefs.getInt(KEY_SELECTED_CITY_INDEX, 0).coerceAtLeast(0)
        set(value) = prefs.edit {
            putInt(KEY_SELECTED_CITY_INDEX, value.coerceAtLeast(0))
            putBoolean(KEY_HAS_USER_SELECTED_CITY, true)
        }

    val hasUserSelectedCity: Boolean
        get() = prefs.getBoolean(KEY_HAS_USER_SELECTED_CITY, false)

    var tasbeehSoundEnabled: Boolean
        get() = prefs.getBoolean(KEY_TASBEEH_SOUND, true)
        set(value) = prefs.edit { putBoolean(KEY_TASBEEH_SOUND, value) }

    var selectedLanguageCode: String
        get() = prefs.getString(KEY_SELECTED_LANG, "ar").orEmpty().ifBlank { "ar" }
        set(value) = prefs.edit { putString(KEY_SELECTED_LANG, value) }

    var khatmaStartDateMs: Long
        get() {
            val saved = prefs.getLong(KEY_KHATMA_START_MS, 0L)
            if (saved > 0L) return saved
            val now = System.currentTimeMillis()
            prefs.edit { putLong(KEY_KHATMA_START_MS, now) }
            return now
        }
        set(value) = prefs.edit { putLong(KEY_KHATMA_START_MS, value) }

    fun getKhatmaCompletedDays(): Set<Int> {
        val raw = prefs.getStringSet(KEY_KHATMA_DAYS, emptySet()).orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.filter { it in 1..30 }.toSet()
    }

    fun setKhatmaCompletedDays(days: Set<Int>) {
        prefs.edit {
            putStringSet(KEY_KHATMA_DAYS, days.filter { it in 1..30 }.map { it.toString() }.toSet())
        }
    }

    fun getCompletedRounds(isSai: Boolean): Set<Int> {
        val key = if (isSai) KEY_SAI_ROUNDS else KEY_TAWAF_ROUNDS
        val raw = prefs.getStringSet(key, emptySet()).orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.filter { it in 1..7 }.toSet()
    }

    fun setCompletedRounds(isSai: Boolean, rounds: Set<Int>) {
        val key = if (isSai) KEY_SAI_ROUNDS else KEY_TAWAF_ROUNDS
        prefs.edit {
            putStringSet(key, rounds.filter { it in 1..7 }.map { it.toString() }.toSet())
        }
    }

    fun getFavoriteShareCardIds(): Set<String> =
        prefs.getStringSet(KEY_FAV_SHARE_CARDS, emptySet()).orEmpty().toSet()

    fun setFavoriteShareCardIds(ids: Set<String>) {
        prefs.edit { putStringSet(KEY_FAV_SHARE_CARDS, ids.toSet()) }
    }

    fun getCustomReminders(): List<CustomReminder> {
        val jsonStr = prefs.getString(KEY_CUSTOM_REMINDERS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(jsonStr)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").ifBlank { continue }
                    val title = obj.optString("title").ifBlank { "تذكير" }
                    val time = obj.optString("time").ifBlank { "08:00" }
                    val enabled = obj.optBoolean("enabled", true)
                    val intervalMinutes = obj.optInt("intervalMinutes", 0).coerceAtLeast(0)
                    add(CustomReminder(id, title, time, enabled, intervalMinutes))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomReminders(list: List<CustomReminder>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("time", r.time)
                    put("enabled", r.enabled)
                    put("intervalMinutes", r.intervalMinutes)
                }
            )
        }
        prefs.edit { putString(KEY_CUSTOM_REMINDERS, arr.toString()) }
    }

    fun getManualReadingSave(): ManualReadingSave? {
        val savedAt = prefs.getLong(KEY_MANUAL_SAVED_AT, 0L)
        if (savedAt <= 0L) return null
        val surahNum = prefs.getInt(KEY_MANUAL_SURAH_NUM, 0)
        if (surahNum !in 1..114) return null
        return ManualReadingSave(
            surahNumber = surahNum,
            surahName = prefs.getString(KEY_MANUAL_SURAH_NAME, "الفاتحة").orEmpty().ifBlank { "الفاتحة" },
            ayahNumber = prefs.getInt(KEY_MANUAL_AYAH_NUM, 1).coerceAtLeast(1),
            page = prefs.getInt(KEY_MANUAL_PAGE, 1).coerceIn(1, 604),
            savedAtMs = savedAt
        )
    }

    fun saveManualReadingPosition(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        page: Int
    ): ManualReadingSave {
        val now = System.currentTimeMillis()
        val entry = ManualReadingSave(
            surahNumber = surahNumber.coerceIn(1, 114),
            surahName = surahName,
            ayahNumber = ayahNumber.coerceAtLeast(1),
            page = page.coerceIn(1, 604),
            savedAtMs = now
        )
        prefs.edit {
            putInt(KEY_MANUAL_SURAH_NUM, entry.surahNumber)
            putString(KEY_MANUAL_SURAH_NAME, entry.surahName)
            putInt(KEY_MANUAL_AYAH_NUM, entry.ayahNumber)
            putInt(KEY_MANUAL_PAGE, entry.page)
            putLong(KEY_MANUAL_SAVED_AT, entry.savedAtMs)
        }
        return entry
    }

    fun clearManualReadingSave() {
        prefs.edit {
            remove(KEY_MANUAL_SURAH_NUM)
            remove(KEY_MANUAL_SURAH_NAME)
            remove(KEY_MANUAL_AYAH_NUM)
            remove(KEY_MANUAL_PAGE)
            remove(KEY_MANUAL_SAVED_AT)
        }
    }

    fun getAllHomeTileOrders(): Map<Int, List<String>> {
        val raw = prefs.getString(KEY_HOME_TILE_ORDERS, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            buildMap {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val page = key.toIntOrNull() ?: continue
                    val arr = root.optJSONArray(key) ?: continue
                    val ids = buildList {
                        for (i in 0 until arr.length()) {
                            val id = arr.optString(i).trim()
                            if (id.isNotEmpty()) add(id)
                        }
                    }
                    if (ids.isNotEmpty()) put(page, ids)
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveAllHomeTileOrders(orders: Map<Int, List<String>>) {
        val root = JSONObject()
        orders.forEach { (page, ids) ->
            val arr = JSONArray()
            ids.forEach { arr.put(it) }
            root.put(page.toString(), arr)
        }
        prefs.edit { putString(KEY_HOME_TILE_ORDERS, root.toString()) }
    }

    fun clearHomeTileOrders() {
        prefs.edit { remove(KEY_HOME_TILE_ORDERS) }
    }

    fun getPrayerMinuteOffsets(): Map<String, Int> {
        val raw = prefs.getString(KEY_PRAYER_MINUTE_OFFSETS, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, obj.optInt(k, 0).coerceIn(-30, 30))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun savePrayerMinuteOffsets(offsets: Map<String, Int>) {
        val obj = JSONObject()
        offsets.forEach { (k, v) -> obj.put(k, v.coerceIn(-30, 30)) }
        prefs.edit { putString(KEY_PRAYER_MINUTE_OFFSETS, obj.toString()) }
    }

    fun getCustomCityJson(): String? = prefs.getString(KEY_CUSTOM_CITY_JSON, null)

    fun saveCustomCity(name: String, country: String, lat: Double, lng: Double, timezone: String?) {
        val obj = JSONObject().apply {
            put("name", name)
            put("country", country)
            put("lat", lat)
            put("lng", lng)
            if (!timezone.isNullOrBlank()) put("timezone", timezone)
        }
        prefs.edit {
            putString(KEY_CUSTOM_CITY_JSON, obj.toString())
            putBoolean(KEY_HAS_USER_SELECTED_CITY, true)
        }
    }

    fun clearCustomCity() {
        prefs.edit { remove(KEY_CUSTOM_CITY_JSON) }
    }

    var cachedAlAdhanJson: String?
        get() = prefs.getString(KEY_CACHED_ALADHAN_JSON, null)
        set(value) = prefs.edit {
            if (value.isNullOrBlank()) remove(KEY_CACHED_ALADHAN_JSON)
            else putString(KEY_CACHED_ALADHAN_JSON, value)
        }

    companion object {
        private const val PREFS_NAME = "el_mushaf_prefs"
        private const val KEY_HIJRI_OFFSET = "hijri_day_offset"
        private const val KEY_THEME_MODE = "app_theme_mode"
        private const val KEY_READER_BG_INDEX = "reader_bg_index"
        private const val KEY_READER_BOLD = "reader_bold"
        private const val KEY_AUDIO_REPEAT = "audio_repeat_count"
        private const val KEY_PRAYER_NOTIFY_ENABLED = "prayer_notify_enabled"
        private const val KEY_PRAYER_NOTIFY_MODE = "prayer_notify_mode"
        private const val KEY_ADHAN_SOUND_ID = "adhan_sound_id"
        private const val KEY_USE_FAJR_ADHAN = "use_fajr_adhan_at_fajr"
        private const val KEY_QURAN_REMINDER_ENABLED = "quran_reminder_enabled"
        private const val KEY_ADHKAR_NOTIFY_MODE = "adhkar_notify_mode"
        private const val KEY_WIRD_NOTIFY_MODE = "wird_notify_mode"
        private const val KEY_DAILY_DUA_ENABLED = "daily_dua_enabled"
        private const val KEY_CUSTOM_REMINDERS_ENABLED = "custom_reminders_enabled"
        private const val KEY_CUSTOM_REMINDERS_NOTIFY_MODE = "custom_reminders_notify_mode"
        private const val KEY_ISTIADHA_ENABLED = "istiadha_enabled"
        private const val KEY_SELECTED_CITY_INDEX = "selected_city_index"
        private const val KEY_HAS_USER_SELECTED_CITY = "has_user_selected_city"
        private const val KEY_TASBEEH_SOUND = "tasbeeh_sound_enabled"
        private const val KEY_SELECTED_LANG = "selected_lang_code"
        private const val KEY_KHATMA_START_MS = "khatma_start_ms"
        private const val KEY_KHATMA_DAYS = "khatma_completed_days"
        private const val KEY_TAWAF_ROUNDS = "tawaf_rounds_done"
        private const val KEY_SAI_ROUNDS = "sai_rounds_done"
        private const val KEY_FAV_SHARE_CARDS = "favorite_share_card_ids"
        private const val KEY_CUSTOM_REMINDERS = "custom_reminders_json"
        private const val KEY_MANUAL_SURAH_NUM = "manual_surah_num"
        private const val KEY_MANUAL_SURAH_NAME = "manual_surah_name"
        private const val KEY_MANUAL_AYAH_NUM = "manual_ayah_num"
        private const val KEY_MANUAL_PAGE = "manual_page"
        private const val KEY_MANUAL_SAVED_AT = "manual_saved_at"
        private const val KEY_HOME_TILE_ORDERS = "home_tile_orders_json"
        private const val KEY_PRAYER_MINUTE_OFFSETS = "prayer_minute_offsets_json"
        private const val KEY_CUSTOM_CITY_JSON = "custom_prayer_city_json"
        private const val KEY_CACHED_ALADHAN_JSON = "cached_aladhan_timings_json"
    }
}
