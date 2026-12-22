package com.example.data.repository

import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.CachedTafsirEntity
import com.example.data.local.CustomDuaEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.HifzProgressEntity
import com.example.data.local.MushafDao
import com.example.data.local.ReadingStateEntity
import com.example.data.local.TasbeehEntity
import com.example.data.model.AyahItem
import com.example.data.model.SearchMatchType
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahInfo
import com.example.data.model.ShareCardsData
import com.example.data.model.UmrahPrayersData
import com.example.data.remote.AlQuranNetwork
import com.example.data.seed.BundledAssetsLoader
import com.example.data.seed.IslamicContentSeed
import com.example.data.seed.OfflineQuranSeed
import com.example.data.seed.SurahCatalog
import com.example.util.ArabicUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class SurahLoadResult(
    val surah: SurahInfo,
    val ayahs: List<AyahItem>,
    val isFromCacheOrOffline: Boolean
)

class QuranRepository(
    private val dao: MushafDao,
    private val assetsLoader: BundledAssetsLoader
) {

    val allSurahs: List<SurahInfo> = SurahCatalog.all

    val favorites: Flow<List<FavoriteAyahEntity>> = dao.observeFavorites()

    val readingState: Flow<ReadingStateEntity> = dao.observeReadingState().map {
        it ?: ReadingStateEntity()
    }

    val tasbeehList: Flow<List<TasbeehEntity>> = dao.observeTasbeehList()

    val hifzProgress: Flow<List<HifzProgressEntity>> = dao.observeHifzProgress()

    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()

    val customDuas: Flow<List<CustomDuaEntity>> = dao.observeCustomDuas()

    suspend fun initializeDefaults() = withContext(Dispatchers.IO) {
        if (dao.getReadingStateOnce() == null) {
            dao.saveReadingState(ReadingStateEntity())
        }
        dao.insertTasbeehDefaults(IslamicContentSeed.defaultTasbeeh)
    }

    suspend fun getUmrahPrayers(): UmrahPrayersData = assetsLoader.getUmrahPrayers()

    suspend fun getShareCardsData(): ShareCardsData = assetsLoader.getShareCardsData()

    suspend fun getLicenseText(assetPath: String): String = assetsLoader.loadLicenseText(assetPath)

    suspend fun getPageAyahs(
        pageNumber: Int,
        tafsirEditionId: String = "ar.muyassar"
    ): List<AyahItem> = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, 604)
        val records = try {
            assetsLoader.getPageAyahs(safePage)
        } catch (_: Exception) {
            emptyList()
        }
        if (records.isEmpty()) return@withContext emptyList()
        val cachedTafsirMap = if (tafsirEditionId != "ar.muyassar") {
            val surahNumbers = records.map { it.item.surahNumber }.distinct()
            buildMap<Long, String> {
                surahNumbers.forEach { sNum ->
                    dao.getCachedTafsir(sNum, tafsirEditionId).forEach { entry ->
                        put(sNum.toLong() * 1000L + entry.numberInSurah.toLong(), entry.text)
                    }
                }
            }
        } else emptyMap()
        records.map { rec ->
            val key = rec.item.surahNumber.toLong() * 1000L + rec.item.numberInSurah.toLong()
            val tafsirText = cachedTafsirMap[key]
                ?: try {
                    assetsLoader.getTafsirMuyassar(rec.item.surahNumber, rec.item.numberInSurah)
                } catch (_: Exception) {
                    null
                }
                ?: "التفسير الميسر غير متوفر لهذه الآية."
            rec.item.copy(tafsir = tafsirText)
        }
    }

    suspend fun getSurahFirstAyah(surahNumber: Int): AyahItem? = withContext(Dispatchers.IO) {
        try {
            assetsLoader.getSurahAyahs(surahNumber).firstOrNull()?.item
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getSurahWithTafsir(
        surahNumber: Int,
        tafsirEditionId: String = "ar.muyassar"
    ): SurahLoadResult = withContext(Dispatchers.IO) {
        val surahInfo = SurahCatalog.byNumber(surahNumber)
        val bundledAyahs = try {
            assetsLoader.getSurahAyahs(surahNumber)
        } catch (_: Exception) {
            emptyList()
        }

        // Official bundled KFGQPC Hafs v30 + Tafseer al-Muyassar v3.0: instant & 100% offline
        if (tafsirEditionId == "ar.muyassar" && bundledAyahs.isNotEmpty()) {
            val tafsirMap = try {
                assetsLoader.getSurahTafsirMuyassarMap(
                    surahNumber,
                    bundledAyahs.map { it.item.numberInSurah }
                )
            } catch (_: Exception) {
                emptyMap()
            }
            val items = bundledAyahs.map { rec ->
                rec.item.copy(
                    tafsir = tafsirMap[rec.item.numberInSurah]
                        ?: OfflineQuranSeed.bundledSurahs[surahNumber]
                            ?.firstOrNull { it.numberInSurah == rec.item.numberInSurah }?.tafsir
                        ?: "التفسير الميسر غير متوفر لهذه الآية."
                )
            }
            return@withContext SurahLoadResult(surahInfo, items, isFromCacheOrOffline = false)
        }

        val cachedAyahs = dao.getCachedSurahAyahs(surahNumber)
        val cachedTafsir = dao.getCachedTafsir(surahNumber, tafsirEditionId)

        if (bundledAyahs.isNotEmpty() && cachedTafsir.isNotEmpty()) {
            val tafsirMap = cachedTafsir.associateBy({ it.numberInSurah }, { it.text })
            val items = bundledAyahs.map { rec ->
                rec.item.copy(tafsir = tafsirMap[rec.item.numberInSurah].orEmpty())
            }
            return@withContext SurahLoadResult(surahInfo, items, isFromCacheOrOffline = false)
        }

        if (cachedAyahs.isNotEmpty() && cachedTafsir.isNotEmpty()) {
            val tafsirMap = cachedTafsir.associateBy({ it.numberInSurah }, { it.text })
            val items = cachedAyahs.map { a ->
                AyahItem(
                    surahNumber = a.surahNumber,
                    numberInSurah = a.numberInSurah,
                    globalNumber = a.globalNumber,
                    text = a.text,
                    page = a.page,
                    juz = a.juz,
                    tafsir = tafsirMap[a.numberInSurah] ?: a.tafsirMuyassar
                )
            }
            return@withContext SurahLoadResult(surahInfo, items, isFromCacheOrOffline = false)
        }

        // Fetch alternate Tafsir edition (Jalalayn / Qurtubi) from AlQuran Cloud API
        try {
            val (ayahsRes, tafsirRes) = coroutineScope {
                val aDeferred = async {
                    if (bundledAyahs.isEmpty() && cachedAyahs.isEmpty()) {
                        AlQuranNetwork.api.getSurah(surahNumber, "quran-uthmani")
                    } else null
                }
                val tDeferred = async {
                    AlQuranNetwork.api.getSurah(surahNumber, tafsirEditionId)
                }
                aDeferred.await() to tDeferred.await()
            }

            val remoteTafsir = tafsirRes.data?.ayahs.orEmpty()
            val tafsirMap = remoteTafsir.associateBy({ it.numberInSurah }, { it.text })
            if (remoteTafsir.isNotEmpty()) {
                dao.cacheTafsirList(
                    remoteTafsir.map {
                        CachedTafsirEntity(
                            surahNumber = surahNumber,
                            numberInSurah = it.numberInSurah,
                            editionId = tafsirEditionId,
                            text = it.text
                        )
                    }
                )
            }

            if (bundledAyahs.isNotEmpty()) {
                val fallbackMuyassar = if (tafsirMap.size < bundledAyahs.size) {
                    try {
                        assetsLoader.getSurahTafsirMuyassarMap(
                            surahNumber,
                            bundledAyahs.map { it.item.numberInSurah }
                        )
                    } catch (_: Exception) {
                        emptyMap()
                    }
                } else emptyMap()
                val items = bundledAyahs.map { rec ->
                    rec.item.copy(
                        tafsir = tafsirMap[rec.item.numberInSurah]
                            ?: fallbackMuyassar[rec.item.numberInSurah]
                            ?: "التفسير غير متوفر حاليًا دون اتصال بالإنترنت."
                    )
                }
                return@withContext SurahLoadResult(surahInfo, items, isFromCacheOrOffline = false)
            }

            val finalAyahEntities = if (cachedAyahs.isNotEmpty()) {
                cachedAyahs
            } else {
                val remoteAyahs = ayahsRes?.data?.ayahs.orEmpty()
                if (remoteAyahs.isEmpty()) emptyList()
                else remoteAyahs.map { r ->
                    CachedAyahEntity(
                        surahNumber = surahNumber,
                        numberInSurah = r.numberInSurah,
                        globalNumber = r.number,
                        text = r.text,
                        page = r.page,
                        juz = r.juz
                    )
                }.also { dao.cacheSurahAyahs(it) }
            }

            if (finalAyahEntities.isNotEmpty()) {
                val items = finalAyahEntities.map { a ->
                    AyahItem(
                        surahNumber = a.surahNumber,
                        numberInSurah = a.numberInSurah,
                        globalNumber = a.globalNumber,
                        text = a.text,
                        page = a.page,
                        juz = a.juz,
                        tafsir = tafsirMap[a.numberInSurah]
                            ?: OfflineQuranSeed.bundledSurahs[surahNumber]
                                ?.firstOrNull { it.numberInSurah == a.numberInSurah }?.tafsir
                            ?: "التفسير غير متوفر حاليًا دون اتصال بالإنترنت."
                    )
                }
                return@withContext SurahLoadResult(surahInfo, items, isFromCacheOrOffline = false)
            }
        } catch (_: Exception) {
            // Fall through to bundled Muyassar / cache / offline seed
        }

        // Offline fallback: use full bundled Quran + bundled Tafseer al-Muyassar
        if (bundledAyahs.isNotEmpty()) {
            val tafsirMap = try {
                assetsLoader.getSurahTafsirMuyassarMap(
                    surahNumber,
                    bundledAyahs.map { it.item.numberInSurah }
                )
            } catch (_: Exception) {
                emptyMap()
            }
            val items = bundledAyahs.map { rec ->
                rec.item.copy(
                    tafsir = tafsirMap[rec.item.numberInSurah]
                        ?: "التفسير المختار يحتاج اتصالًا بالإنترنت."
                )
            }
            return@withContext SurahLoadResult(surahInfo, items, isFromCacheOrOffline = true)
        }

        val bundledSeed = OfflineQuranSeed.bundledSurahs[surahNumber]
        if (bundledSeed != null) {
            return@withContext SurahLoadResult(surahInfo, bundledSeed, isFromCacheOrOffline = true)
        }
        if (cachedAyahs.isNotEmpty()) {
            val items = cachedAyahs.map { a ->
                AyahItem(a.surahNumber, a.numberInSurah, a.globalNumber, a.text, a.page, a.juz, a.tafsirMuyassar)
            }
            return@withContext SurahLoadResult(surahInfo, items, isFromCacheOrOffline = true)
        }
        SurahLoadResult(surahInfo, emptyList(), isFromCacheOrOffline = true)
    }

    suspend fun searchQuran(rawQuery: String): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        var normalizedQuery = ArabicUtils.normalizeForSearch(trimmed)
        val spokenPrefixes = listOf(
            "افتح لي ", "افتح ", "اقرا لي ", "اقرا ", "اذهب الي ", "اذهب الى ",
            "ابحث عن ", "اريد ", "هات ", "شغل ", "تفسير "
        )
        for (prefix in spokenPrefixes) {
            if (normalizedQuery.startsWith(prefix)) {
                normalizedQuery = normalizedQuery.removePrefix(prefix).trim()
            }
        }
        val cleanSurahQuery = normalizedQuery
            .removePrefix("سوره ")
            .removePrefix("سورة ")
            .trim()
        if (cleanSurahQuery.isEmpty()) return@withContext emptyList()

        val results = mutableListOf<SearchResultItem>()

        // Special direct voice shortcut: "آية الكرسي" -> البقرة ٢٥٥
        if (normalizedQuery.contains("ايه الكرسي") || normalizedQuery == "الكرسي") {
            results.add(
                SearchResultItem(
                    surahNumber = 2,
                    surahName = "البقرة",
                    numberInSurah = 255,
                    globalNumber = 262,
                    text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ... (آية الكرسي)",
                    matchType = SearchMatchType.AYAH
                )
            )
        }

        // 1. Match Surahs by Arabic or English name (prioritize exact match first)
        val exactSurahMatches = mutableListOf<SearchResultItem>()
        val partialSurahMatches = mutableListOf<SearchResultItem>()
        SurahCatalog.all.forEach { surah ->
            val normName = ArabicUtils.normalizeForSearch(surah.nameArabic)
            val normNoAl = normName.removePrefix("ال")
            val queryNoAl = cleanSurahQuery.removePrefix("ال")
            val isExact = normName == cleanSurahQuery ||
                normNoAl == queryNoAl ||
                surah.number.toString() == cleanSurahQuery ||
                surah.nameEnglish.equals(trimmed, ignoreCase = true)
            val isPartial = !isExact && (
                normName.contains(cleanSurahQuery) ||
                    (queryNoAl.length >= 2 && normNoAl.contains(queryNoAl)) ||
                    surah.nameEnglish.contains(trimmed, ignoreCase = true)
                )
            if (isExact || isPartial) {
                val item = SearchResultItem(
                    surahNumber = surah.number,
                    surahName = surah.nameArabic,
                    numberInSurah = 1,
                    globalNumber = -surah.number,
                    text = "سورة ${surah.nameArabic} • ${if (surah.isMakki) "مكية" else "مدنية"} • ${ArabicUtils.toArabicDigits(surah.ayahCount)} آية",
                    matchType = SearchMatchType.SURAH
                )
                if (isExact) exactSurahMatches.add(item) else partialSurahMatches.add(item)
            }
        }
        results.addAll(exactSurahMatches)
        results.addAll(partialSurahMatches)

        val seenKeys = mutableSetOf<String>()

        // 2. Full offline search across all 6,236 bundled KFGQPC ayahs using clean imla'i text
        val bundledRecords = try {
            assetsLoader.getAllAyahRecords()
        } catch (_: Exception) {
            emptyList()
        }
        if (bundledRecords.isNotEmpty()) {
            var matchCount = 0
            val maxAyahMatches = 60
            for (record in bundledRecords) {
                val ayah = record.item
                val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
                if (key in seenKeys) continue
                val normTarget = ArabicUtils.normalizeForSearch(record.emlaeyText.ifBlank { ayah.text })
                if (normTarget.contains(cleanSurahQuery) || normTarget.contains(normalizedQuery)) {
                    seenKeys.add(key)
                    val snippet = try {
                        assetsLoader.getTafsirMuyassar(ayah.surahNumber, ayah.numberInSurah).orEmpty()
                    } catch (_: Exception) {
                        ""
                    }
                    results.add(
                        SearchResultItem(
                            surahNumber = ayah.surahNumber,
                            surahName = SurahCatalog.byNumber(ayah.surahNumber).nameArabic,
                            numberInSurah = ayah.numberInSurah,
                            globalNumber = ayah.globalNumber,
                            text = ayah.text,
                            tafsirSnippet = snippet,
                            matchType = SearchMatchType.AYAH
                        )
                    )
                    matchCount++
                    if (matchCount >= maxAyahMatches) break
                }
            }
            return@withContext results
        }

        // 3. Fallback: local seed + cached ayahs + remote search
        val localCandidates = OfflineQuranSeed.allBundledAyahs + dao.getAllCachedAyahs().map {
            AyahItem(it.surahNumber, it.numberInSurah, it.globalNumber, it.text, it.page, it.juz, it.tafsirMuyassar)
        }
        localCandidates.forEach { ayah ->
            val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
            if (key in seenKeys) return@forEach
            val normAyah = ArabicUtils.normalizeForSearch(ayah.text)
            if (normAyah.contains(cleanSurahQuery) || normAyah.contains(normalizedQuery)) {
                seenKeys.add(key)
                results.add(
                    SearchResultItem(
                        surahNumber = ayah.surahNumber,
                        surahName = SurahCatalog.byNumber(ayah.surahNumber).nameArabic,
                        numberInSurah = ayah.numberInSurah,
                        globalNumber = ayah.globalNumber,
                        text = ayah.text,
                        tafsirSnippet = ayah.tafsir,
                        matchType = SearchMatchType.AYAH
                    )
                )
            }
        }

        if (cleanSurahQuery.length >= 2) {
            try {
                val remote = AlQuranNetwork.api.searchQuran(cleanSurahQuery)
                remote.data?.matches.orEmpty().take(35).forEach { match ->
                    val sNum = match.surah?.number ?: return@forEach
                    val key = "$sNum:${match.numberInSurah}"
                    if (key !in seenKeys) {
                        seenKeys.add(key)
                        results.add(
                            SearchResultItem(
                                surahNumber = sNum,
                                surahName = SurahCatalog.byNumber(sNum).nameArabic,
                                numberInSurah = match.numberInSurah,
                                globalNumber = match.number,
                                text = match.text,
                                matchType = SearchMatchType.AYAH
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                // Local results still returned
            }
        }

        results
    }

    suspend fun toggleFavorite(ayah: AyahItem, surahName: String, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyFavorite) {
            dao.deleteFavorite(ayah.globalNumber)
        } else {
            dao.insertFavorite(
                FavoriteAyahEntity(
                    globalNumber = ayah.globalNumber,
                    surahNumber = ayah.surahNumber,
                    surahName = surahName,
                    numberInSurah = ayah.numberInSurah,
                    text = ayah.text,
                    tafsir = ayah.tafsir
                )
            )
        }
    }

    suspend fun removeFavorite(globalNumber: Int) = withContext(Dispatchers.IO) {
        dao.deleteFavorite(globalNumber)
    }

    suspend fun updateReadingPosition(surahNumber: Int, ayahNumber: Int, page: Int) = withContext(Dispatchers.IO) {
        val current = dao.getReadingStateOnce() ?: ReadingStateEntity()
        val surahName = SurahCatalog.byNumber(surahNumber).nameArabic
        val safePage = page.coerceIn(1, 604)
        // Prevent jumping to Surah An-Nas (page 604) from falsely marking the entire Khatma complete
        val delta = safePage - current.khatmaCompletedPages
        val completed = if (delta in 1..10) safePage else current.khatmaCompletedPages
        dao.saveReadingState(
            current.copy(
                lastSurahNumber = surahNumber,
                lastSurahName = surahName,
                lastAyahNumber = ayahNumber,
                lastPage = safePage,
                khatmaCompletedPages = completed,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSettings(transform: (ReadingStateEntity) -> ReadingStateEntity) = withContext(Dispatchers.IO) {
        val current = dao.getReadingStateOnce() ?: ReadingStateEntity()
        dao.saveReadingState(transform(current).copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun saveTasbeeh(entity: TasbeehEntity) = withContext(Dispatchers.IO) {
        dao.saveTasbeeh(entity)
    }

    suspend fun updateHifzProgress(surahNumber: Int, memorizedAyahs: Int, totalAyahs: Int) = withContext(Dispatchers.IO) {
        dao.saveHifzProgress(
            HifzProgressEntity(
                surahNumber = surahNumber,
                memorizedAyahs = memorizedAyahs.coerceIn(0, totalAyahs),
                totalAyahs = totalAyahs,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addBookmark(surahNumber: Int, ayahNumber: Int, label: String) = withContext(Dispatchers.IO) {
        val surahName = SurahCatalog.byNumber(surahNumber).nameArabic
        dao.insertBookmark(
            BookmarkEntity(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                label = label.ifBlank { "علامة في سورة $surahName" }
            )
        )
    }

    suspend fun deleteBookmark(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteBookmark(id)
    }

    suspend fun addCustomDua(title: String, text: String) = withContext(Dispatchers.IO) {
        if (text.isBlank()) return@withContext
        dao.insertCustomDua(
            CustomDuaEntity(
                title = title.ifBlank { "دعاء خاص" },
                text = text.trim()
            )
        )
    }

    suspend fun deleteCustomDua(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteCustomDua(id)
    }
}
