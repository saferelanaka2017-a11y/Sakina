package com.example.data.remote

import android.content.Context
import com.example.data.seed.SurahCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class Mp3QuranTafsirItem(
    val id: String,
    val surahNumber: Int,
    val title: String,
    val subtitle: String,
    val audioUrl: String
)

sealed interface TafsirAudioCatalogState {
    data object Idle : TafsirAudioCatalogState
    data object Loading : TafsirAudioCatalogState
    data class Loaded(
        val tafsirName: String,
        val sourceUrl: String,
        val items: List<Mp3QuranTafsirItem>,
        val fromCache: Boolean = false
    ) : TafsirAudioCatalogState
    data class Error(val message: String) : TafsirAudioCatalogState
}

/**
 * Fetches real human male audio Tafsir ("الخلاصة من تفسير الطبري") from MP3Quran's
 * public keyless API (https://www.mp3quran.net/ar/tafsirs), with local JSON caching.
 */
class Mp3QuranTafsirRepository(context: Context) {
    private val cacheFile = File(context.applicationContext.cacheDir, "mp3quran_tabari_tafsir.json")

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun loadAudioTafsir(forceRefresh: Boolean = false): TafsirAudioCatalogState =
        withContext(Dispatchers.IO) {
            if (!forceRefresh && cacheFile.exists() && cacheFile.length() > 64L) {
                runCatching {
                    val cached = JSONObject(cacheFile.readText())
                    parseSavedCache(cached)
                }.getOrNull()?.let { saved ->
                    if (saved.items.isNotEmpty()) return@withContext saved.copy(fromCache = true)
                }
            }

            try {
                val result = fetchFromMp3Quran()
                if (result != null && result.items.isNotEmpty()) {
                    saveCache(result)
                    result
                } else {
                    // Try stale cache if remote returned empty
                    readCacheFallback() ?: TafsirAudioCatalogState.Error(
                        "تعذر تحميل حلقات «الخلاصة من تفسير الطبري» من MP3Quran حاليًا."
                    )
                }
            } catch (_: Exception) {
                readCacheFallback() ?: TafsirAudioCatalogState.Error(
                    "تعذر الاتصال بموقع MP3Quran. تأكد من الاتصال بالإنترنت ثم أعد المحاولة."
                )
            }
        }

    private fun readCacheFallback(): TafsirAudioCatalogState.Loaded? {
        if (!cacheFile.exists() || cacheFile.length() <= 64L) return null
        return runCatching { parseSavedCache(JSONObject(cacheFile.readText())) }
            .getOrNull()
            ?.takeIf { it.items.isNotEmpty() }
            ?.copy(fromCache = true)
    }

    private fun fetchFromMp3Quran(): TafsirAudioCatalogState.Loaded? {
        // Step 1: Query official MP3Quran v3 tafasir catalog
        val catalogJson = fetchJson("https://www.mp3quran.net/api/v3/tafasir?language=ar")
            ?: fetchJson("https://mp3quran.net/api/v3/tafasir?language=ar")
            ?: fetchJson("https://api.mp3quran.net/v4/tafsirs?language=ar")

        if (catalogJson != null) {
            // Some endpoints directly embed soar/items inside tafasir
            val selected = selectTabariEntry(catalogJson)
            if (selected != null) {
                val (tafsirId, tafsirName, directItems) = selected
                if (directItems.isNotEmpty()) {
                    return TafsirAudioCatalogState.Loaded(
                        tafsirName = tafsirName,
                        sourceUrl = MP3QURAN_TAFSIRS_PAGE,
                        items = directItems
                    )
                }

                // Step 2: Query episodes for the selected tafsir ID
                val detailUrls = listOf(
                    "https://www.mp3quran.net/api/v3/tafsir?tafsir=$tafsirId&language=ar",
                    "https://www.mp3quran.net/api/v3/tafasir?tafsir=$tafsirId&language=ar",
                    "https://api.mp3quran.net/v4/tafsirs/$tafsirId?language=ar"
                )
                for (url in detailUrls) {
                    val detailJson = fetchJson(url) ?: continue
                    val items = parseTafsirEpisodes(detailJson)
                    if (items.isNotEmpty()) {
                        return TafsirAudioCatalogState.Loaded(
                            tafsirName = tafsirName,
                            sourceUrl = MP3QURAN_TAFSIRS_PAGE,
                            items = items
                        )
                    }
                }
            }
        }

        // Direct v3 tafsir fallback (id=1 is typically الخلاصة من تفسير الطبري on mp3quran.net)
        val fallbackDetail = fetchJson("https://www.mp3quran.net/api/v3/tafsir?tafsir=1&language=ar")
            ?: fetchJson("https://mp3quran.net/api/v3/tafsir?tafsir=1&language=ar")
        if (fallbackDetail != null) {
            val items = parseTafsirEpisodes(fallbackDetail)
            if (items.isNotEmpty()) {
                val name = fallbackDetail.optJSONObject("tafasir")?.optString("name")
                    ?.takeIf { it.isNotBlank() }
                    ?: DEFAULT_TAFSIR_NAME
                return TafsirAudioCatalogState.Loaded(
                    tafsirName = name,
                    sourceUrl = MP3QURAN_TAFSIRS_PAGE,
                    items = items
                )
            }
        }

        return null
    }

    private fun fetchJson(url: String): JSONObject? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "ElMushaf-Android/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string()?.trim().orEmpty()
                if (body.isEmpty()) return null
                when {
                    body.startsWith("{") -> JSONObject(body)
                    body.startsWith("[") -> JSONObject().put("items", JSONArray(body))
                    else -> null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun selectTabariEntry(root: JSONObject): Triple<String, String, List<Mp3QuranTafsirItem>>? {
        val candidates = ArrayList<JSONObject>()
        val keys = listOf("tafasir", "tafsirs", "data", "items")
        for (key in keys) {
            val arr = root.optJSONArray(key)
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { candidates.add(it) }
                }
            } else {
                val obj = root.optJSONObject(key)
                if (obj != null) {
                    val inner = obj.optJSONArray("soar") ?: obj.optJSONArray("items")
                    if (inner != null) {
                        val id = obj.optString("id", "1").ifBlank { "1" }
                        val name = obj.optString("name", DEFAULT_TAFSIR_NAME).ifBlank { DEFAULT_TAFSIR_NAME }
                        return Triple(id, name, parseTafsirEpisodes(obj))
                    }
                    candidates.add(obj)
                }
            }
        }
        if (candidates.isEmpty()) return null

        val preferred = candidates.firstOrNull { obj ->
            val n = obj.optString("name") + " " + obj.optString("title")
            n.contains("الطبري") || n.contains("الخلاصة") || n.contains("tabari", ignoreCase = true)
        } ?: candidates.first()

        val id = preferred.optString("id").ifBlank { preferred.optInt("id", 1).toString() }
        val name = preferred.optString("name")
            .ifBlank { preferred.optString("title") }
            .ifBlank { DEFAULT_TAFSIR_NAME }
        val inlineItems = parseTafsirEpisodes(preferred)
        return Triple(id, name, inlineItems)
    }

    private fun parseTafsirEpisodes(root: JSONObject): List<Mp3QuranTafsirItem> {
        val items = ArrayList<Mp3QuranTafsirItem>()
        val containers = mutableListOf<JSONObject>(root)
        root.optJSONObject("tafasir")?.let { containers.add(0, it) }
        root.optJSONObject("tafsir")?.let { containers.add(0, it) }
        root.optJSONObject("data")?.let { containers.add(0, it) }

        for (container in containers) {
            val server = container.optString("server").trimEnd('/')
            val soarVal = container.opt("soar")
                ?: container.opt("surahs")
                ?: container.opt("audio_files")
                ?: container.opt("items")
                ?: continue

            when (soarVal) {
                is JSONArray -> {
                    for (i in 0 until soarVal.length()) {
                        val obj = soarVal.optJSONObject(i) ?: continue
                        extractEpisode(obj, server, i + 1)?.let { items.add(it) }
                    }
                }
                is JSONObject -> {
                    val keysIter = soarVal.keys()
                    while (keysIter.hasNext()) {
                        val k = keysIter.next()
                        val v = soarVal.opt(k)
                        when (v) {
                            is JSONArray -> {
                                for (j in 0 until v.length()) {
                                    val obj = v.optJSONObject(j) ?: continue
                                    val sFallback = k.toIntOrNull() ?: (j + 1)
                                    extractEpisode(obj, server, sFallback)?.let { items.add(it) }
                                }
                            }
                            is JSONObject -> {
                                val sFallback = k.toIntOrNull() ?: (items.size + 1)
                                extractEpisode(v, server, sFallback)?.let { items.add(it) }
                            }
                        }
                    }
                }
            }
            if (items.isNotEmpty()) break
        }

        return items
            .distinctBy { it.audioUrl }
            .sortedWith(compareBy({ it.surahNumber }, { it.id }))
    }

    private fun extractEpisode(
        obj: JSONObject,
        serverBase: String,
        fallbackIndex: Int
    ): Mp3QuranTafsirItem? {
        val rawUrl = obj.optString("url")
            .ifBlank { obj.optString("audio_url") }
            .ifBlank { obj.optString("link") }
            .trim()

        val surahNum = listOf("sura_id", "surah_id", "surah", "chapter_id")
            .firstNotNullOfOrNull { key ->
                val v = obj.optInt(key, -1)
                if (v in 1..114) v else null
            }
            ?: obj.optInt("id", fallbackIndex).takeIf { it in 1..114 }
            ?: fallbackIndex.coerceIn(1, 114)

        val resolvedUrl = when {
            rawUrl.startsWith("http://") || rawUrl.startsWith("https://") -> rawUrl
            rawUrl.isNotBlank() && serverBase.isNotBlank() -> "$serverBase/${rawUrl.trimStart('/')}"
            serverBase.isNotBlank() -> "$serverBase/${surahNum.toString().padStart(3, '0')}.mp3"
            else -> ""
        }
        if (resolvedUrl.isBlank()) return null

        val surahInfo = SurahCatalog.byNumber(surahNum)
        val rawName = obj.optString("name")
            .ifBlank { obj.optString("title") }
            .trim()
        val displayTitle = if (rawName.isNotBlank()) rawName else "تفسير سورة ${surahInfo.nameArabic}"
        val rawRange = obj.optString("ayah_range").ifBlank { obj.optString("description") }
        val subtitle = if (rawRange.isNotBlank()) {
            "سورة ${surahInfo.nameArabic} • $rawRange"
        } else {
            "الخلاصة من تفسير الطبري • MP3Quran"
        }

        val id = obj.optString("id").ifBlank { "${surahNum}_${resolvedUrl.hashCode()}" }
        return Mp3QuranTafsirItem(
            id = id,
            surahNumber = surahNum,
            title = displayTitle,
            subtitle = subtitle,
            audioUrl = resolvedUrl
        )
    }

    private fun saveCache(data: TafsirAudioCatalogState.Loaded) {
        runCatching {
            val arr = JSONArray()
            data.items.forEach { item ->
                arr.put(
                    JSONObject()
                        .put("id", item.id)
                        .put("surahNumber", item.surahNumber)
                        .put("title", item.title)
                        .put("subtitle", item.subtitle)
                        .put("audioUrl", item.audioUrl)
                )
            }
            val root = JSONObject()
                .put("tafsirName", data.tafsirName)
                .put("sourceUrl", data.sourceUrl)
                .put("items", arr)
            cacheFile.writeText(root.toString())
        }
    }

    private fun parseSavedCache(root: JSONObject): TafsirAudioCatalogState.Loaded {
        val arr = root.optJSONArray("items") ?: JSONArray()
        val items = ArrayList<Mp3QuranTafsirItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val url = obj.optString("audioUrl")
            if (url.isBlank()) continue
            items.add(
                Mp3QuranTafsirItem(
                    id = obj.optString("id", i.toString()),
                    surahNumber = obj.optInt("surahNumber", 1).coerceIn(1, 114),
                    title = obj.optString("title", "تفسير صوتي"),
                    subtitle = obj.optString("subtitle", DEFAULT_TAFSIR_NAME),
                    audioUrl = url
                )
            )
        }
        return TafsirAudioCatalogState.Loaded(
            tafsirName = root.optString("tafsirName", DEFAULT_TAFSIR_NAME),
            sourceUrl = root.optString("sourceUrl", MP3QURAN_TAFSIRS_PAGE),
            items = items
        )
    }

    companion object {
        const val DEFAULT_TAFSIR_NAME = "الخلاصة من تفسير الطبري"
        const val MP3QURAN_HOME = "https://mp3quran.net"
        const val MP3QURAN_TAFSIRS_PAGE = "https://www.mp3quran.net/ar/tafsirs"
        const val KFGQPC_DEV_URL = "https://qurancomplex.gov.sa/quran-dev/"
        const val TANZIL_URL = "https://tanzil.net"
        const val TANZIL_METADATA_URL = "https://tanzil.net/docs/quran_metadata"
        const val CC_BY_3_URL = "https://creativecommons.org/licenses/by/3.0/"
    }
}
