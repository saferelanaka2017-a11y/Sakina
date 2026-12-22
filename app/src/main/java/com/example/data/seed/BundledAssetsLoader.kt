package com.example.data.seed

import android.content.Context
import com.example.data.model.AyahItem
import com.example.data.model.ShareCardEntry
import com.example.data.model.ShareCardsData
import com.example.data.model.UmrahPrayerEntry
import com.example.data.model.UmrahPrayersData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BundledAyahRecord(
    val item: AyahItem,
    val emlaeyText: String
)

/**
 * Loads the complete bundled offline assets from app/src/main/assets:
 * - KFGQPC Hafs v30 Quran (6,236 ayahs, 114 surahs)
 * - KFGQPC Tafseer al-Muyassar v3.0 (6,236 entries, pipe-delimited surah|ayah|text)
 * - Full Umrah optional prayers JSON (7 Tawaf + 7 Sai rounds)
 * - License and source attribution text files
 */
class BundledAssetsLoader(private val context: Context) {

    private val quranMutex = Mutex()
    private val tafsirMutex = Mutex()
    private val umrahMutex = Mutex()
    private val shareCardsMutex = Mutex()

    @Volatile
    private var quranBySurah: Map<Int, List<BundledAyahRecord>>? = null

    @Volatile
    private var allQuranRecords: List<BundledAyahRecord>? = null

    @Volatile
    private var quranByPage: Map<Int, List<BundledAyahRecord>>? = null

    @Volatile
    private var tafsirMap: Map<Long, String>? = null

    @Volatile
    private var umrahData: UmrahPrayersData? = null

    @Volatile
    private var shareCardsData: ShareCardsData? = null

    private fun tafsirKey(surahNumber: Int, ayahNumber: Int): Long =
        surahNumber.toLong() * 1000L + ayahNumber.toLong()

    suspend fun getSurahAyahs(surahNumber: Int): List<BundledAyahRecord> = withContext(Dispatchers.IO) {
        ensureQuranLoaded()[surahNumber].orEmpty()
    }

    suspend fun getPageAyahs(page: Int): List<BundledAyahRecord> = withContext(Dispatchers.IO) {
        ensureQuranLoaded()
        quranByPage?.get(page).orEmpty()
    }

    suspend fun getAllAyahRecords(): List<BundledAyahRecord> = withContext(Dispatchers.IO) {
        ensureQuranLoaded()
        allQuranRecords.orEmpty()
    }

    suspend fun getTafsirMuyassar(surahNumber: Int, ayahNumber: Int): String? = withContext(Dispatchers.IO) {
        ensureTafsirLoaded()[tafsirKey(surahNumber, ayahNumber)]
    }

    suspend fun getSurahTafsirMuyassarMap(surahNumber: Int, ayahNumbers: List<Int>): Map<Int, String> =
        withContext(Dispatchers.IO) {
            val all = ensureTafsirLoaded()
            buildMap(ayahNumbers.size) {
                for (num in ayahNumbers) {
                    val value = all[tafsirKey(surahNumber, num)]
                    if (!value.isNullOrBlank()) {
                        put(num, value)
                    }
                }
            }
        }

    suspend fun getUmrahPrayers(): UmrahPrayersData = withContext(Dispatchers.IO) {
        umrahData ?: umrahMutex.withLock {
            umrahData ?: parseUmrahPrayers().also { umrahData = it }
        }
    }

    suspend fun getShareCardsData(): ShareCardsData = withContext(Dispatchers.IO) {
        shareCardsData ?: shareCardsMutex.withLock {
            shareCardsData ?: parseShareCards().also { shareCardsData = it }
        }
    }

    suspend fun loadLicenseText(assetPath: String): String = withContext(Dispatchers.IO) {
        try {
            context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            "تعذر قراءة ملف الترخيص."
        }
    }

    private suspend fun ensureQuranLoaded(): Map<Int, List<BundledAyahRecord>> {
        quranBySurah?.let { return it }
        return quranMutex.withLock {
            quranBySurah?.let { return@withLock it }
            val jsonText = context.assets.open(QURAN_ASSET_PATH)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val array = JSONArray(jsonText)
            val grouped = HashMap<Int, MutableList<BundledAyahRecord>>(128)
            val byPage = HashMap<Int, MutableList<BundledAyahRecord>>(620)
            val flat = ArrayList<BundledAyahRecord>(array.length())

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optInt("id", i + 1)
                val surahNo = obj.optInt("sura_no", 1)
                val ayaNo = obj.optInt("aya_no", 1)
                val page = obj.optInt("page", 1)
                val juz = obj.optInt("jozz", 1)
                val unicodeText = obj.optString("aya_text_unicode", "")
                val emlaeyText = obj.optString("aya_text_emlaey", "")
                val record = BundledAyahRecord(
                    item = AyahItem(
                        surahNumber = surahNo,
                        numberInSurah = ayaNo,
                        globalNumber = id,
                        text = unicodeText,
                        page = page,
                        juz = juz
                    ),
                    emlaeyText = emlaeyText
                )
                grouped.getOrPut(surahNo) { ArrayList() }.add(record)
                byPage.getOrPut(page) { ArrayList() }.add(record)
                flat.add(record)
            }

            allQuranRecords = flat
            quranByPage = byPage
            grouped.also { quranBySurah = it }
        }
    }

    private suspend fun ensureTafsirLoaded(): Map<Long, String> {
        tafsirMap?.let { return it }
        return tafsirMutex.withLock {
            tafsirMap?.let { return@withLock it }
            val map = HashMap<Long, String>(6400)
            context.assets.open(TAFSIR_ASSET_PATH)
                .bufferedReader(Charsets.UTF_8)
                .useLines { lines ->
                    for (rawLine in lines) {
                        val line = rawLine.trim()
                        if (line.isEmpty()) continue
                        val firstPipe = line.indexOf('|')
                        if (firstPipe <= 0) continue
                        val secondPipe = line.indexOf('|', firstPipe + 1)
                        if (secondPipe <= firstPipe + 1) continue

                        val surahNo = line.substring(0, firstPipe).trim().toIntOrNull() ?: continue
                        val ayahNo = line.substring(firstPipe + 1, secondPipe).trim().toIntOrNull() ?: continue
                        val rawText = line.substring(secondPipe + 1).trim()
                        map[tafsirKey(surahNo, ayahNo)] = cleanTafsirText(rawText)
                    }
                }
            map.also { tafsirMap = it }
        }
    }

    private fun cleanTafsirText(raw: String): String {
        var cleaned = SINGLE_AYAH_PREFIX_REGEX.replace(raw, "")
        cleaned = cleaned
            .replace('\uFD61', '(')
            .replace('\uFD60', ')')
            .trim()
        return cleaned
    }

    private fun parseUmrahPrayers(): UmrahPrayersData {
        val jsonText = context.assets.open(UMRAH_ASSET_PATH)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val notice = root.optString(
            "notice",
            "أدعية اختيارية للتنظيم، وليست مخصوصة شرعًا لكل شوط. يمكنك إضافة دعاء مخصص."
        )
        val optionalByMode = root.optJSONObject("optional_by_mode")
        val tawaf = parseModeRounds(optionalByMode?.optJSONArray("tawaf"))
        val sai = parseModeRounds(optionalByMode?.optJSONArray("sai"))
        return UmrahPrayersData(
            notice = notice,
            tawafRounds = tawaf,
            saiRounds = sai
        )
    }

    private fun parseModeRounds(roundsArray: JSONArray?): List<List<UmrahPrayerEntry>> {
        if (roundsArray == null) return emptyList()
        val rounds = ArrayList<List<UmrahPrayerEntry>>(roundsArray.length())
        for (i in 0 until roundsArray.length()) {
            val entriesArray = roundsArray.optJSONArray(i) ?: continue
            val entries = ArrayList<UmrahPrayerEntry>(entriesArray.length())
            for (j in 0 until entriesArray.length()) {
                val obj = entriesArray.optJSONObject(j) ?: continue
                val text = obj.optString("text", "").trim()
                if (text.isEmpty()) continue
                entries.add(
                    UmrahPrayerEntry(
                        id = obj.optString("id", "entry_${i}_$j"),
                        kind = obj.optString("kind", "general"),
                        text = text,
                        source = obj.optString("source", "دعاء عام")
                    )
                )
            }
            rounds.add(entries)
        }
        return rounds
    }

    private fun parseShareCards(): ShareCardsData {
        val jsonText = context.assets.open(SHARE_CARDS_ASSET_PATH)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val root = JSONObject(jsonText)

        val topicsArray = root.optJSONArray("topics")
        val topics = ArrayList<String>(topicsArray?.length() ?: 0)
        if (topicsArray != null) {
            for (i in 0 until topicsArray.length()) {
                val t = topicsArray.optString(i, "").trim()
                if (t.isNotEmpty()) topics.add(t)
            }
        }

        val fridayArray = root.optJSONArray("friday")
        val fridayIds = LinkedHashSet<String>()
        if (fridayArray != null) {
            for (i in 0 until fridayArray.length()) {
                val fid = fridayArray.optString(i, "").trim()
                if (fid.isNotEmpty()) fridayIds.add(fid)
            }
        }

        val itemsArray = root.optJSONArray("items")
        val items = ArrayList<ShareCardEntry>(itemsArray?.length() ?: 0)
        if (itemsArray != null) {
            for (i in 0 until itemsArray.length()) {
                val obj = itemsArray.optJSONObject(i) ?: continue
                val status = obj.optString("status", "approved")
                if (status != "approved") continue
                val text = obj.optString("text", "").trim()
                if (text.isEmpty()) continue
                val itemTopicsArr = obj.optJSONArray("topics")
                val itemTopics = ArrayList<String>(itemTopicsArr?.length() ?: 0)
                if (itemTopicsArr != null) {
                    for (j in 0 until itemTopicsArr.length()) {
                        val t = itemTopicsArr.optString(j, "").trim()
                        if (t.isNotEmpty()) itemTopics.add(t)
                    }
                }
                val grade = if (obj.isNull("grade")) null else obj.optString("grade").trim().takeIf { it.isNotEmpty() }
                val header = if (obj.isNull("header")) null else obj.optString("header").trim().takeIf { it.isNotEmpty() }
                val surah = if (obj.has("surah") && !obj.isNull("surah")) obj.optInt("surah") else null
                val ayah = if (obj.has("ayah") && !obj.isNull("ayah")) obj.optInt("ayah") else null
                items.add(
                    ShareCardEntry(
                        id = obj.optString("id", "card_$i"),
                        section = obj.optString("section", "dua"),
                        kind = obj.optString("kind", "dua"),
                        topics = itemTopics,
                        text = text,
                        source = obj.optString("source", "").trim(),
                        grade = grade,
                        header = header,
                        surah = surah,
                        ayah = ayah
                    )
                )
            }
        }

        return ShareCardsData(
            topics = topics,
            fridayIds = fridayIds,
            items = items
        )
    }

    companion object {
        const val QURAN_ASSET_PATH = "quran/kfgqpc_hafs_v30.json"
        const val TAFSIR_ASSET_PATH = "tafsir/tafsir-muyassar.txt"
        const val UMRAH_ASSET_PATH = "umrah/umrah-prayers.json"
        const val SHARE_CARDS_ASSET_PATH = "share/share_cards.json"
        const val TAFSIR_SOURCE_ASSET_PATH = "licenses/tafsir-source.txt"
        const val AMIRI_QURAN_LICENSE_ASSET_PATH = "licenses/amiri-quran-license.txt"
        const val RESOURCE_SOURCES_ASSET_PATH = "licenses/RESOURCE_SOURCES.txt"
        const val KFGQPC_TAFSIR_README_ASSET_PATH = "licenses/KFGQPC_TAFSIR_README.txt"
        const val TANZIL_LEGACY_NOTICE_ASSET_PATH = "licenses/TANZIL_LEGACY_TEXT_NOTICE.txt"
        const val TANZIL_SIMPLE_COPYRIGHT_ASSET_PATH = "licenses/TANZIL_SIMPLE_COPYRIGHT.txt"
        const val FLUTTER_LICENSE_ASSET_PATH = "licenses/flutter_LICENSE.txt"
        const val KFGQPC_HAFS_LICENSE_ASSET_PATH = "licenses/kfgqpc_hafs_v30_LICENSE.txt"
        const val EL_MESSIRI_LICENSE_ASSET_PATH = "licenses/el_messiri_LICENSE.txt"
        const val IBM_PLEX_LICENSE_ASSET_PATH = "licenses/ibm_plex_sans_arabic_LICENSE.txt"
        const val MARKAZI_TEXT_LICENSE_ASSET_PATH = "licenses/markazi_text_LICENSE.txt"
        const val SAJDAH_SYMBOLS_LICENSE_ASSET_PATH = "licenses/sajdah_symbols_LICENSE.txt"
        const val SHARE_LATIN_LICENSE_ASSET_PATH = "licenses/share_latin_LICENSE.txt"

        // Strips single-ayah leading markers like "[1] " or "99] " while keeping multi-ayah markers like "[33، 34]"
        private val SINGLE_AYAH_PREFIX_REGEX = Regex("""^\[?[\d\u0660-\u0669]+\]\s*[،,]?\s*""")
    }
}
