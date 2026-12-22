package com.example.data.model

data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val ayahCount: Int,
    val isMakki: Boolean,
    val startPage: Int,
    val juz: Int
)

data class AyahItem(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val page: Int = 1,
    val juz: Int = 1,
    val tafsir: String = ""
)

data class TafsirEdition(
    val id: String,
    val labelArabic: String,
    val author: String
)

val AvailableTafsirEditions = listOf(
    TafsirEdition("ar.muyassar", "التفسير الميسر", "مجمع الملك فهد"),
    TafsirEdition("ar.jalalayn", "تفسير الجلالين", "المحلي والسيوطي"),
    TafsirEdition("ar.qurtubi", "تفسير القرطبي", "الإمام القرطبي")
)

data class ReciterInfo(
    val id: String,
    val nameArabic: String,
    val style: String,
    val cdnFolder: String,
    val everyAyahFolder: String,
    val quranicAudioFolder: String,
    val mp3QuranFolder: String
)

val AvailableReciters = listOf(
    ReciterInfo(
        id = "alafasy",
        nameArabic = "مشاري العفاسي",
        style = "حفص عن عاصم - مرتل",
        cdnFolder = "ar.alafasy",
        everyAyahFolder = "Alafasy_128kbps",
        quranicAudioFolder = "mishaari_raashid_al_3afaasee",
        mp3QuranFolder = "mishary-alafasy/r1"
    ),
    ReciterInfo(
        id = "abdulbasit",
        nameArabic = "عبد الباسط عبد الصمد (مرتل)",
        style = "حفص عن عاصم - مرتل",
        cdnFolder = "ar.abdulbasitmurattal",
        everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
        quranicAudioFolder = "abdul_basit_murattal",
        mp3QuranFolder = "abdulbasit-abdulsamad/r3"
    ),
    ReciterInfo(
        id = "husary",
        nameArabic = "محمود خليل الحصري",
        style = "حفص عن عاصم - مرتل",
        cdnFolder = "ar.husary",
        everyAyahFolder = "Husary_128kbps",
        quranicAudioFolder = "mahmood_khaleel_al-husaree",
        mp3QuranFolder = "mahmoud-husary/r1"
    ),
    ReciterInfo(
        id = "minshawi",
        nameArabic = "محمد صديق المنشاوي (مرتل)",
        style = "حفص عن عاصم - مرتل",
        cdnFolder = "ar.minshawi",
        everyAyahFolder = "Minshawy_Murattal_128kbps",
        quranicAudioFolder = "muhammad_siddeeq_al-minshaawee",
        mp3QuranFolder = "muhammad-minshawi/r1"
    ),
    ReciterInfo(
        id = "sudais",
        nameArabic = "عبد الرحمن السديس",
        style = "حفص عن عاصم - مرتل",
        cdnFolder = "ar.abdurrahmaansudais",
        everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
        quranicAudioFolder = "abdurrahmaan_as-sudays",
        mp3QuranFolder = "abdulrahman-sudais/r1"
    ),
    ReciterInfo(
        id = "maher",
        nameArabic = "ماهر المعيقلي",
        style = "حفص عن عاصم - مرتل",
        cdnFolder = "ar.mahermuaiqly",
        everyAyahFolder = "MaherAlMuaiqly128kbps",
        quranicAudioFolder = "maher_256",
        mp3QuranFolder = "maher-muaiqly/r1"
    )
)

data class AppIconThemePreset(
    val index: Int,
    val key: String,
    val nameArabic: String,
    val backgroundHex: Long,
    val accentHex: Long,
    val ribbonHex: Long = 0xFF7A2424
)

val AvailableAppIcons = listOf(
    AppIconThemePreset(0, "original", "الأصلية", 0xFF0A3227, 0xFFE7CA83, 0xFF8C2528),
    AppIconThemePreset(1, "classic", "كلاسيكية", 0xFF172B23, 0xFFD5BD88, 0xFFD5BD88),
    AppIconThemePreset(2, "plain_classic", "كلاسيكية بسيطة", 0xFF13261F, 0xFFD5BD88, 0xFFD5BD88),
    AppIconThemePreset(3, "gold", "ذهبية", 0xFFC8AC6D, 0xFF13261F, 0xFF7A2424),
    AppIconThemePreset(4, "plain_gold", "ذهبية بسيطة", 0xFFD2B778, 0xFF192B24, 0xFF192B24),
    AppIconThemePreset(5, "light", "فاتحة", 0xFFEFE9D6, 0xFF13261F, 0xFFBFA05F),
    AppIconThemePreset(6, "night", "ليلية", 0xFF102138, 0xFFE3C07B, 0xFF8C2528),
    AppIconThemePreset(7, "black", "سوداء", 0xFF191919, 0xFFCAA761, 0xFF7A2424),
    AppIconThemePreset(8, "brown", "بنية", 0xFF3B281B, 0xFFD6B67D, 0xFF7A2424),
    AppIconThemePreset(9, "burgundy", "عنابية", 0xFF3B151D, 0xFFDCC08A, 0xFF7A2424),
    AppIconThemePreset(10, "ramadan", "رمضان", 0xFF1C2D42, 0xFFF2CF7E, 0xFFD6A84F)
)

data class UmrahRound(
    val number: Int,
    val title: String,
    val subtitle: String,
    val dua: String,
    val source: String
)

data class UmrahPrayerEntry(
    val id: String,
    val kind: String,
    val text: String,
    val source: String
)

data class UmrahPrayersData(
    val notice: String,
    val tawafRounds: List<List<UmrahPrayerEntry>>,
    val saiRounds: List<List<UmrahPrayerEntry>>
)

data class SearchResultItem(
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val tafsirSnippet: String = "",
    val matchType: SearchMatchType = SearchMatchType.AYAH
)

enum class SearchMatchType {
    SURAH,
    AYAH
}

data class AdhkarItem(
    val id: Int,
    val category: String,
    val text: String,
    val reference: String,
    val targetCount: Int
)

data class DuaItem(
    val id: Int,
    val title: String,
    val text: String,
    val source: String,
    val category: String = "أدعية جامعة"
)

data class NameOfAllah(
    val number: Int,
    val name: String,
    val meaning: String
)

data class RuqyahItem(
    val id: Int,
    val title: String,
    val text: String,
    val repeatHint: String
)

data class GuideStep(
    val number: Int,
    val title: String,
    val description: String,
    val category: String
)

data class PrayerTimeItem(
    val nameArabic: String,
    val timeFormatted: String,
    val isNext: Boolean = false
)

data class ShareCardItem(
    val id: Int,
    val verseText: String,
    val surahRef: String,
    val themeIndex: Int
)

data class ShareCardEntry(
    val id: String,
    val section: String,
    val kind: String,
    val topics: List<String>,
    val text: String,
    val source: String,
    val grade: String? = null,
    val header: String? = null,
    val surah: Int? = null,
    val ayah: Int? = null
)

data class ShareCardsData(
    val topics: List<String>,
    val fridayIds: Set<String>,
    val items: List<ShareCardEntry>
)
