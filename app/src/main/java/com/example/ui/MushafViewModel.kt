package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomDuaEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.HifzProgressEntity
import com.example.data.local.ReadingStateEntity
import com.example.data.local.TasbeehEntity
import com.example.data.model.AvailableReciters
import com.example.data.model.AyahItem
import com.example.data.model.ReciterInfo
import com.example.data.model.SearchResultItem
import com.example.data.model.ShareCardsData
import com.example.data.model.SurahInfo
import com.example.data.model.UmrahPrayersData
import com.example.data.remote.AlAdhanRepository
import com.example.data.remote.AlAdhanResult
import com.example.data.remote.AlQuranNetwork
import com.example.data.remote.CitySearchResult
import com.example.data.remote.Mp3QuranTafsirItem
import com.example.data.remote.Mp3QuranTafsirRepository
import com.example.data.remote.TafsirAudioCatalogState
import com.example.data.repository.QuranRepository
import com.example.data.seed.BundledAssetsLoader
import com.example.data.seed.SurahCatalog
import com.example.ui.theme.toReaderBgIndex
import com.example.util.AppPreferences
import com.example.util.AppThemeMode
import com.example.util.ArabicUtils
import com.example.util.AudioPlaybackState
import com.example.util.AudioPlayerManager
import com.example.util.CustomReminder
import com.example.util.CustomReminderVoiceSynthesizer
import com.example.util.ManualReadingSave
import org.json.JSONObject
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReaderUiState(
    val surah: SurahInfo = SurahCatalog.byNumber(1),
    val currentPage: Int = 1,
    val ayahs: List<AyahItem> = emptyList(),
    val pageAyahs: List<AyahItem> = emptyList(),
    val isLoading: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val selectedAyahForTafsir: AyahItem? = null,
    val highlightAyahNumber: Int? = null,
    val selectedTafsirEditionId: String = "ar.muyassar",
    val errorMessage: String? = null
)

data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val isVoiceListening: Boolean = false,
    val voiceStatusMessage: String? = null,
    val results: List<SearchResultItem> = emptyList(),
    val hasSearched: Boolean = false,
    val autoNavigateOnVoice: Boolean = true,
    val directMatchTarget: Pair<Int, Int>? = null
)

class MushafViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val assetsLoader = BundledAssetsLoader(application.applicationContext)
    private val appPrefs = AppPreferences(application.applicationContext)
    val repository = QuranRepository(db.mushafDao(), assetsLoader)
    val tafsirAudioRepo = Mp3QuranTafsirRepository(application.applicationContext)
    val audioManager = AudioPlayerManager(application)

    val allSurahs: List<SurahInfo> = repository.allSurahs

    val readingState: StateFlow<ReadingStateEntity> = repository.readingState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadingStateEntity())

    val favorites: StateFlow<List<FavoriteAyahEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbeehList: StateFlow<List<TasbeehEntity>> = repository.tasbeehList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hifzProgress: StateFlow<List<HifzProgressEntity>> = repository.hifzProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customDuas: StateFlow<List<CustomDuaEntity>> = repository.customDuas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioManager.state

    private val _tafsirAudioState = MutableStateFlow<TafsirAudioCatalogState>(TafsirAudioCatalogState.Idle)
    val tafsirAudioState: StateFlow<TafsirAudioCatalogState> = _tafsirAudioState.asStateFlow()

    private val _readerState = MutableStateFlow(ReaderUiState())
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _umrahPrayers = MutableStateFlow<UmrahPrayersData?>(null)
    val umrahPrayers: StateFlow<UmrahPrayersData?> = _umrahPrayers.asStateFlow()

    private val _shareCardsData = MutableStateFlow<ShareCardsData?>(null)
    val shareCardsData: StateFlow<ShareCardsData?> = _shareCardsData.asStateFlow()

    private val _hijriDayOffset = MutableStateFlow(appPrefs.hijriDayOffset)
    val hijriDayOffset: StateFlow<Int> = _hijriDayOffset.asStateFlow()

    private val _appThemeMode = MutableStateFlow(appPrefs.themeMode)
    val appThemeMode: StateFlow<AppThemeMode> = _appThemeMode.asStateFlow()

    private val _manualReadingSave = MutableStateFlow(appPrefs.getManualReadingSave())
    val manualReadingSave: StateFlow<ManualReadingSave?> = _manualReadingSave.asStateFlow()

    private val _readerBgIndex = MutableStateFlow(appPrefs.readerBgIndex)
    val readerBgIndex: StateFlow<Int> = _readerBgIndex.asStateFlow()

    private val _readerBold = MutableStateFlow(appPrefs.readerBold)
    val readerBold: StateFlow<Boolean> = _readerBold.asStateFlow()

    private val _prayerNotifyEnabled = MutableStateFlow(appPrefs.prayerNotifyEnabled)
    val prayerNotifyEnabled: StateFlow<Boolean> = _prayerNotifyEnabled.asStateFlow()

    private val _prayerNotifyMode = MutableStateFlow(appPrefs.prayerNotifyMode)
    val prayerNotifyMode: StateFlow<String> = _prayerNotifyMode.asStateFlow()

    private val _adhanSoundId = MutableStateFlow(appPrefs.adhanSoundId)
    val adhanSoundId: StateFlow<String> = _adhanSoundId.asStateFlow()

    private val _useFajrAdhanAtFajr = MutableStateFlow(appPrefs.useFajrAdhanAtFajr)
    val useFajrAdhanAtFajr: StateFlow<Boolean> = _useFajrAdhanAtFajr.asStateFlow()

    private val _quranReminderEnabled = MutableStateFlow(appPrefs.quranReminderEnabled)
    val quranReminderEnabled: StateFlow<Boolean> = _quranReminderEnabled.asStateFlow()

    private val _adhkarNotifyMode = MutableStateFlow(appPrefs.adhkarNotifyMode)
    val adhkarNotifyMode: StateFlow<String> = _adhkarNotifyMode.asStateFlow()

    private val _wirdNotifyMode = MutableStateFlow(appPrefs.wirdNotifyMode)
    val wirdNotifyMode: StateFlow<String> = _wirdNotifyMode.asStateFlow()

    private val _dailyDuaEnabled = MutableStateFlow(appPrefs.dailyDuaEnabled)
    val dailyDuaEnabled: StateFlow<Boolean> = _dailyDuaEnabled.asStateFlow()

    private val _customRemindersEnabled = MutableStateFlow(appPrefs.customRemindersEnabled)
    val customRemindersEnabled: StateFlow<Boolean> = _customRemindersEnabled.asStateFlow()

    private val _customRemindersNotifyMode = MutableStateFlow(appPrefs.customRemindersNotifyMode)
    val customRemindersNotifyMode: StateFlow<String> = _customRemindersNotifyMode.asStateFlow()

    private val _istiadhaEnabled = MutableStateFlow(appPrefs.istiadhaEnabled)
    val istiadhaEnabled: StateFlow<Boolean> = _istiadhaEnabled.asStateFlow()

    private val _selectedCityIndex = MutableStateFlow(appPrefs.selectedCityIndex)
    val selectedCityIndex: StateFlow<Int> = _selectedCityIndex.asStateFlow()

    private val _hasUserSelectedCity = MutableStateFlow(appPrefs.hasUserSelectedCity)
    val hasUserSelectedCity: StateFlow<Boolean> = _hasUserSelectedCity.asStateFlow()

    private val _customPrayerCity = MutableStateFlow(parseCustomCity(appPrefs.getCustomCityJson()))
    val customPrayerCity: StateFlow<CitySearchResult?> = _customPrayerCity.asStateFlow()

    private val _prayerMinuteOffsets = MutableStateFlow(appPrefs.getPrayerMinuteOffsets())
    val prayerMinuteOffsets: StateFlow<Map<String, Int>> = _prayerMinuteOffsets.asStateFlow()

    private val _alAdhanResult = MutableStateFlow(AlAdhanRepository.fromJsonString(appPrefs.cachedAlAdhanJson))
    val alAdhanResult: StateFlow<AlAdhanResult?> = _alAdhanResult.asStateFlow()

    private val _isRefreshingPrayerTimes = MutableStateFlow(false)
    val isRefreshingPrayerTimes: StateFlow<Boolean> = _isRefreshingPrayerTimes.asStateFlow()

    private val _prayerStatusMessage = MutableStateFlow(
        if (appPrefs.cachedAlAdhanJson != null) "محفوظ • AlAdhan" else "حساب تلقائي"
    )
    val prayerStatusMessage: StateFlow<String> = _prayerStatusMessage.asStateFlow()

    private val _tasbeehSoundEnabled = MutableStateFlow(appPrefs.tasbeehSoundEnabled)
    val tasbeehSoundEnabled: StateFlow<Boolean> = _tasbeehSoundEnabled.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow(appPrefs.selectedLanguageCode)
    val selectedLanguageCode: StateFlow<String> = _selectedLanguageCode.asStateFlow()

    private val _khatmaCompletedDays = MutableStateFlow(appPrefs.getKhatmaCompletedDays())
    val khatmaCompletedDays: StateFlow<Set<Int>> = _khatmaCompletedDays.asStateFlow()

    private val _tawafRoundsDone = MutableStateFlow(appPrefs.getCompletedRounds(isSai = false))
    val tawafRoundsDone: StateFlow<Set<Int>> = _tawafRoundsDone.asStateFlow()

    private val _saiRoundsDone = MutableStateFlow(appPrefs.getCompletedRounds(isSai = true))
    val saiRoundsDone: StateFlow<Set<Int>> = _saiRoundsDone.asStateFlow()

    private val _favoriteShareCardIds = MutableStateFlow(appPrefs.getFavoriteShareCardIds())
    val favoriteShareCardIds: StateFlow<Set<String>> = _favoriteShareCardIds.asStateFlow()

    private val _customReminders = MutableStateFlow(appPrefs.getCustomReminders())
    val customReminders: StateFlow<List<CustomReminder>> = _customReminders.asStateFlow()

    private val _customReminderAudioStates = MutableStateFlow(
        appPrefs.getCustomReminders().associate { rem ->
            rem.id to if (CustomReminderVoiceSynthesizer.hasOfflineAudio(getApplication(), rem.id)) "ready" else "missing"
        }
    )
    val customReminderAudioStates: StateFlow<Map<String, String>> = _customReminderAudioStates.asStateFlow()

    private val _homeTileOrders = MutableStateFlow(appPrefs.getAllHomeTileOrders())
    val homeTileOrders: StateFlow<Map<Int, List<String>>> = _homeTileOrders.asStateFlow()

    private var loadSurahJob: Job? = null
    private var loadPageJob: Job? = null
    private var searchJob: Job? = null

    init {
        audioManager.setRepeatCount(appPrefs.audioRepeatCount)
        viewModelScope.launch {
            repository.initializeDefaults()
        }
        viewModelScope.launch {
            try {
                _umrahPrayers.value = repository.getUmrahPrayers()
            } catch (_: Exception) {
                // Falls back to IslamicContentSeed in UI if asset fails to parse
            }
        }
        viewModelScope.launch {
            try {
                _shareCardsData.value = repository.getShareCardsData()
            } catch (_: Exception) {
                // Falls back to IslamicContentSeed in UI if asset fails to parse
            }
        }
    }

    suspend fun loadLicenseText(assetPath: String): String = repository.getLicenseText(assetPath)

    fun openSurah(surahNumber: Int, targetAyahNumber: Int? = null, tafsirEditionId: String? = null) {
        val edition = tafsirEditionId ?: readingState.value.preferredTafsirId
        val surahInfo = SurahCatalog.byNumber(surahNumber)
        loadSurahJob?.cancel()
        loadPageJob?.cancel()
        _readerState.value = _readerState.value.copy(
            surah = surahInfo,
            currentPage = surahInfo.startPage.coerceIn(1, 604),
            isLoading = true,
            selectedTafsirEditionId = edition,
            highlightAyahNumber = targetAyahNumber,
            errorMessage = null
        )
        loadSurahJob = viewModelScope.launch {
            val result = repository.getSurahWithTafsir(surahNumber, edition)
            val targetAyah = result.ayahs.firstOrNull { it.numberInSurah == targetAyahNumber } ?: result.ayahs.firstOrNull()
            val targetPage = targetAyah?.page ?: surahInfo.startPage.coerceIn(1, 604)
            val loadedPageAyahs = repository.getPageAyahs(targetPage, edition)
            _readerState.value = _readerState.value.copy(
                surah = result.surah,
                currentPage = targetPage,
                ayahs = result.ayahs,
                pageAyahs = loadedPageAyahs.ifEmpty { result.ayahs.filter { it.page == targetPage } },
                isLoading = false,
                isOfflineFallback = result.isFromCacheOrOffline,
                errorMessage = if (result.ayahs.isEmpty()) "تعذر تحميل السورة حاليًا. تحقق من الاتصال بالإنترنت." else null
            )
            if (targetAyah != null) {
                repository.updateReadingPosition(surahNumber, targetAyah.numberInSurah, targetPage)
            }
        }
    }

    fun openPage(pageNumber: Int, targetAyahNumber: Int? = null) {
        val safePage = pageNumber.coerceIn(1, 604)
        if (safePage == _readerState.value.currentPage &&
            _readerState.value.pageAyahs.isNotEmpty() &&
            targetAyahNumber == null
        ) {
            return
        }
        val edition = _readerState.value.selectedTafsirEditionId.ifBlank { readingState.value.preferredTafsirId }
        loadSurahJob?.cancel()
        loadPageJob?.cancel()
        loadPageJob = viewModelScope.launch {
            val loadedPageAyahs = repository.getPageAyahs(safePage, edition)
            val focusAyah = (if (targetAyahNumber != null) {
                loadedPageAyahs.firstOrNull { it.numberInSurah == targetAyahNumber }
            } else null) ?: loadedPageAyahs.firstOrNull()
            val pageSurah = focusAyah?.let { SurahCatalog.byNumber(it.surahNumber) } ?: _readerState.value.surah
            val surahChanged = pageSurah.number != _readerState.value.surah.number
            val surahAyahs = if (surahChanged) {
                repository.getSurahWithTafsir(pageSurah.number, edition).ayahs
            } else {
                _readerState.value.ayahs
            }
            _readerState.value = _readerState.value.copy(
                surah = pageSurah,
                currentPage = safePage,
                pageAyahs = loadedPageAyahs,
                ayahs = surahAyahs.ifEmpty { loadedPageAyahs },
                highlightAyahNumber = targetAyahNumber ?: _readerState.value.highlightAyahNumber.takeIf { !surahChanged },
                isLoading = false,
                errorMessage = null
            )
            if (focusAyah != null) {
                repository.updateReadingPosition(focusAyah.surahNumber, focusAyah.numberInSurah, safePage)
            }
        }
    }

    suspend fun loadPageAyahsForPager(pageNumber: Int): List<AyahItem> {
        val edition = _readerState.value.selectedTafsirEditionId.ifBlank { readingState.value.preferredTafsirId }
        return repository.getPageAyahs(pageNumber.coerceIn(1, 604), edition)
    }

    fun switchTafsirEdition(editionId: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(preferredTafsirId = editionId) }
        }
        val currentSurah = _readerState.value.surah.number
        val openAyahNum = _readerState.value.selectedAyahForTafsir?.numberInSurah
        _readerState.value = _readerState.value.copy(selectedTafsirEditionId = editionId, isLoading = true)
        loadSurahJob?.cancel()
        loadSurahJob = viewModelScope.launch {
            val result = repository.getSurahWithTafsir(currentSurah, editionId)
            val updatedAyah = openAyahNum?.let { num -> result.ayahs.firstOrNull { it.numberInSurah == num } }
            _readerState.value = _readerState.value.copy(
                ayahs = result.ayahs,
                isLoading = false,
                isOfflineFallback = result.isFromCacheOrOffline,
                selectedAyahForTafsir = updatedAyah ?: _readerState.value.selectedAyahForTafsir
            )
        }
    }

    fun selectAyahForTafsir(ayah: AyahItem?) {
        _readerState.value = _readerState.value.copy(selectedAyahForTafsir = ayah)
        if (ayah != null) {
            viewModelScope.launch {
                repository.updateReadingPosition(ayah.surahNumber, ayah.numberInSurah, ayah.page)
            }
        }
    }

    fun clearHighlightAyah() {
        _readerState.value = _readerState.value.copy(highlightAyahNumber = null)
    }

    fun toggleFavorite(ayah: AyahItem, surahName: String) {
        val isFav = favorites.value.any { it.globalNumber == ayah.globalNumber }
        viewModelScope.launch {
            repository.toggleFavorite(ayah, surahName, isFav)
        }
    }

    fun removeFavorite(globalNumber: Int) {
        viewModelScope.launch {
            repository.removeFavorite(globalNumber)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchState.value = _searchState.value.copy(query = query)
    }

    fun toggleAutoNavigateOnVoice() {
        _searchState.value = _searchState.value.copy(
            autoNavigateOnVoice = !_searchState.value.autoNavigateOnVoice
        )
    }

    fun consumeDirectMatch() {
        _searchState.value = _searchState.value.copy(directMatchTarget = null)
    }

    fun performSearch(query: String = _searchState.value.query, fromVoice: Boolean = false) {
        val clean = query.trim()
        _searchState.value = _searchState.value.copy(
            query = clean,
            voiceStatusMessage = null,
            directMatchTarget = null
        )
        if (clean.isEmpty()) {
            _searchState.value = _searchState.value.copy(results = emptyList(), hasSearched = false, isSearching = false)
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchState.value = _searchState.value.copy(isSearching = true, hasSearched = true)
            val found = repository.searchQuran(clean)
            val shouldJump = fromVoice && _searchState.value.autoNavigateOnVoice && found.isNotEmpty()
            val directTarget = if (shouldJump) {
                val first = found.first()
                // Jump straight if it's an exact Surah match, Ayat Al-Kursi, or the unique single match
                val isUniqueOrSurah = found.size == 1 || first.matchType == com.example.data.model.SearchMatchType.SURAH ||
                    com.example.util.ArabicUtils.normalizeForSearch(clean).contains("الكرسي")
                if (isUniqueOrSurah) (first.surahNumber to first.numberInSurah) else null
            } else null

            _searchState.value = _searchState.value.copy(
                isSearching = false,
                results = found,
                directMatchTarget = directTarget
            )
        }
    }

    fun setVoiceListening(listening: Boolean, statusMessage: String? = null) {
        if (listening) {
            audioManager.stopAll()
        }
        _searchState.value = _searchState.value.copy(
            isVoiceListening = listening,
            voiceStatusMessage = statusMessage
        )
    }

    fun playSurahAudio(surah: SurahInfo, reciter: ReciterInfo = currentReciter()) {
        val urls = AlQuranNetwork.surahAudioUrls(reciter, surah.number)
        audioManager.playStream(
            urls = urls,
            title = "سورة ${surah.nameArabic}",
            subtitle = reciter.nameArabic,
            surahNumber = surah.number,
            ayahNumber = null,
            onSequenceComplete = null
        )
    }

    fun playAyahAudio(ayah: AyahItem, surahName: String, reciter: ReciterInfo = currentReciter()) {
        val urls = AlQuranNetwork.ayahAudioUrls(
            reciter = reciter,
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.numberInSurah,
            globalAyahNumber = ayah.globalNumber
        )
        audioManager.playStream(
            urls = urls,
            title = "سورة $surahName - آية ${ayah.numberInSurah}",
            subtitle = reciter.nameArabic,
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.numberInSurah,
            onSequenceComplete = null
        )
    }

    fun playMuallimAyah(
        ayah: AyahItem,
        autoAdvance: Boolean = true,
        reciter: ReciterInfo = currentReciter()
    ) {
        val surahInfo = SurahCatalog.byNumber(ayah.surahNumber)
        _readerState.value = _readerState.value.copy(
            highlightAyahNumber = ayah.numberInSurah,
            currentPage = ayah.page.coerceIn(1, 604),
            surah = surahInfo
        )
        val urls = AlQuranNetwork.ayahAudioUrls(
            reciter = reciter,
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.numberInSurah,
            globalAyahNumber = ayah.globalNumber
        )
        audioManager.playStream(
            urls = urls,
            title = "سورة ${surahInfo.nameArabic} - آية ${ayah.numberInSurah}",
            subtitle = reciter.nameArabic,
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.numberInSurah,
            onSequenceComplete = if (autoAdvance) {
                {
                    advanceMuallimAfterAyah(ayah, reciter)
                }
            } else null
        )
    }

    private fun advanceMuallimAfterAyah(completedAyah: AyahItem, reciter: ReciterInfo) {
        viewModelScope.launch {
            val edition = _readerState.value.selectedTafsirEditionId.ifBlank { readingState.value.preferredTafsirId }
            val currentSurahAyahs = if (_readerState.value.surah.number == completedAyah.surahNumber && _readerState.value.ayahs.isNotEmpty()) {
                _readerState.value.ayahs
            } else {
                repository.getSurahWithTafsir(completedAyah.surahNumber, edition).ayahs
            }
            val nextInSurah = currentSurahAyahs.firstOrNull { it.numberInSurah == completedAyah.numberInSurah + 1 }
            if (nextInSurah != null) {
                if (nextInSurah.page != _readerState.value.currentPage) {
                    val newPageAyahs = repository.getPageAyahs(nextInSurah.page, edition)
                    _readerState.value = _readerState.value.copy(
                        currentPage = nextInSurah.page,
                        pageAyahs = newPageAyahs
                    )
                }
                playMuallimAyah(nextInSurah, autoAdvance = true, reciter = reciter)
            } else if (completedAyah.surahNumber < 114) {
                val nextSurahNum = completedAyah.surahNumber + 1
                val nextSurahAyahs = repository.getSurahWithTafsir(nextSurahNum, edition).ayahs
                val firstAyah = nextSurahAyahs.firstOrNull() ?: return@launch
                val newPageAyahs = repository.getPageAyahs(firstAyah.page, edition)
                _readerState.value = _readerState.value.copy(
                    surah = SurahCatalog.byNumber(nextSurahNum),
                    ayahs = nextSurahAyahs,
                    currentPage = firstAyah.page,
                    pageAyahs = newPageAyahs
                )
                playMuallimAyah(firstAyah, autoAdvance = true, reciter = reciter)
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        audioManager.setPlaybackSpeed(speed)
    }

    fun toggleBookmarkForAyah(surahNumber: Int, ayahNumber: Int, page: Int) {
        val existing = bookmarks.value.firstOrNull { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
        if (existing != null) {
            deleteBookmark(existing.id)
        } else {
            val surahName = SurahCatalog.byNumber(surahNumber).nameArabic
            recordManualReadingSave(surahNumber, surahName, ayahNumber, page)
            viewModelScope.launch {
                repository.addBookmark(
                    surahNumber,
                    ayahNumber,
                    "سورة $surahName - آية ${com.example.util.ArabicUtils.toArabicDigits(ayahNumber)}"
                )
            }
        }
    }

    fun loadMp3QuranTafsir(forceRefresh: Boolean = false) {
        if (!forceRefresh && _tafsirAudioState.value is TafsirAudioCatalogState.Loaded) return
        if (_tafsirAudioState.value is TafsirAudioCatalogState.Loading) return
        viewModelScope.launch {
            _tafsirAudioState.value = TafsirAudioCatalogState.Loading
            _tafsirAudioState.value = tafsirAudioRepo.loadAudioTafsir(forceRefresh = forceRefresh)
        }
    }

    fun playTafsirAudioEpisode(item: Mp3QuranTafsirItem) {
        audioManager.playStream(
            urls = listOf(item.audioUrl),
            title = item.title,
            subtitle = item.subtitle,
            surahNumber = item.surahNumber,
            ayahNumber = null,
            isTafsirAudio = true
        )
    }

    fun downloadTafsirAudioEpisode(item: Mp3QuranTafsirItem, onDone: (Boolean) -> Unit) {
        audioManager.downloadForOffline(listOf(item.audioUrl), onDone)
    }

    fun playTafsirAudio(surahName: String, ayahNumber: Int, @Suppress("UNUSED_PARAMETER") tafsirText: String) {
        val targetSurah = allSurahs.firstOrNull { it.nameArabic == surahName }?.number ?: 1
        viewModelScope.launch {
            var current = _tafsirAudioState.value
            if (current !is TafsirAudioCatalogState.Loaded) {
                audioManager.showAudioNotice(
                    title = "تفسير سورة $surahName",
                    subtitle = "MP3Quran • الخلاصة من تفسير الطبري",
                    message = "جاري جلب روابط التفسير الصوتي من MP3Quran..."
                )
                _tafsirAudioState.value = TafsirAudioCatalogState.Loading
                current = tafsirAudioRepo.loadAudioTafsir(forceRefresh = false)
                _tafsirAudioState.value = current
            }
            if (current is TafsirAudioCatalogState.Loaded) {
                val match = current.items.firstOrNull { it.surahNumber == targetSurah }
                    ?: current.items.firstOrNull { it.title.contains(surahName) }
                if (match != null) {
                    playTafsirAudioEpisode(match)
                } else {
                    audioManager.showAudioNotice(
                        title = "تفسير سورة $surahName",
                        subtitle = current.tafsirName,
                        message = "لا توجد حلقة صوتية منفصلة لهذه السورة حاليًا — يمكنك اختيار حلقة من صفحة الاستماع للتفسير."
                    )
                }
            } else {
                val err = (current as? TafsirAudioCatalogState.Error)?.message
                    ?: "تعذر الاتصال بمصدر التفسير الصوتي MP3Quran."
                audioManager.showAudioNotice(
                    title = "تفسير سورة $surahName",
                    subtitle = "MP3Quran",
                    message = err
                )
            }
        }
    }

    fun selectReciter(reciterId: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(preferredReciterId = reciterId) }
        }
    }

    fun currentReciter(): ReciterInfo {
        val id = readingState.value.preferredReciterId
        return AvailableReciters.firstOrNull { it.id == id } ?: AvailableReciters.first()
    }

    fun updateFontSize(sizeSp: Float) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(fontSizeSp = sizeSp.coerceIn(18f, 44f)) }
        }
    }

    fun toggleNightReader() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(nightModeReader = !it.nightModeReader) }
        }
    }

    fun updateKhatmaRange(startPage: Int, endPage: Int) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    khatmaStartPage = startPage.coerceIn(1, 604),
                    khatmaEndPage = endPage.coerceIn(startPage, 604)
                )
            }
        }
    }

    fun advanceKhatmaCompleted(deltaPages: Int) {
        viewModelScope.launch {
            repository.updateSettings {
                val next = (it.khatmaCompletedPages + deltaPages).coerceIn(1, 604)
                it.copy(khatmaCompletedPages = next, lastPage = next)
            }
        }
    }

    fun toggleSalawatReminder() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(dailySalawatReminder = !it.dailySalawatReminder) }
        }
    }

    fun toggleMorningAdhkarReminder() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(morningAdhkarReminder = !it.morningAdhkarReminder) }
        }
    }

    fun toggleEveningAdhkarReminder() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(eveningAdhkarReminder = !it.eveningAdhkarReminder) }
        }
    }

    fun toggleDailyWirdReminder() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(dailyWirdReminder = !it.dailyWirdReminder) }
        }
    }

    fun updateReminderTime(type: String, time: String) {
        viewModelScope.launch {
            repository.updateSettings {
                when (type) {
                    "morning" -> it.copy(morningTime = time)
                    "evening" -> it.copy(eveningTime = time)
                    else -> it.copy(wirdTime = time)
                }
            }
        }
    }

    fun updateCardSignature(signature: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(cardSignature = signature) }
        }
    }

    fun selectIconPreset(index: Int) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(selectedIconIndex = index.coerceIn(0, 10)) }
        }
    }

    fun adjustHijriOffset(newOffset: Int) {
        val clamped = newOffset.coerceIn(-2, 2)
        appPrefs.hijriDayOffset = clamped
        _hijriDayOffset.value = clamped
    }

    fun selectAppThemeMode(mode: AppThemeMode) {
        appPrefs.themeMode = mode
        _appThemeMode.value = mode
        val syncedBg = mode.toReaderBgIndex()
        appPrefs.readerBgIndex = syncedBg
        _readerBgIndex.value = syncedBg
    }

    fun selectReaderBg(index: Int) {
        val clamped = index.coerceIn(0, 15)
        appPrefs.readerBgIndex = clamped
        _readerBgIndex.value = clamped
    }

    fun toggleReaderBold() {
        val next = !_readerBold.value
        appPrefs.readerBold = next
        _readerBold.value = next
    }

    fun cycleAudioRepeat() {
        val current = audioManager.state.value.repeatCount
        val next = if (current >= 3) 1 else current + 1
        setAudioRepeatCount(next)
    }

    fun setAudioRepeatCount(count: Int) {
        val clamped = count.coerceIn(1, 3)
        appPrefs.audioRepeatCount = clamped
        audioManager.setRepeatCount(clamped)
    }

    fun downloadSurahAudio(surah: SurahInfo, reciter: ReciterInfo, onDone: (Boolean) -> Unit) {
        val urls = AlQuranNetwork.surahAudioUrls(reciter, surah.number)
        audioManager.downloadForOffline(urls, onDone)
    }

    fun togglePrayerNotify() {
        val next = !_prayerNotifyEnabled.value
        appPrefs.prayerNotifyEnabled = next
        _prayerNotifyEnabled.value = next
    }

    fun selectPrayerNotifyMode(mode: String) {
        appPrefs.prayerNotifyMode = mode
        _prayerNotifyMode.value = mode
    }

    fun selectAdhanSoundId(soundId: String) {
        appPrefs.adhanSoundId = soundId
        _adhanSoundId.value = soundId
    }

    fun toggleUseFajrAdhan() {
        val next = !_useFajrAdhanAtFajr.value
        appPrefs.useFajrAdhanAtFajr = next
        _useFajrAdhanAtFajr.value = next
    }

    fun toggleQuranReminder() {
        val next = !_quranReminderEnabled.value
        appPrefs.quranReminderEnabled = next
        _quranReminderEnabled.value = next
    }

    fun selectAdhkarNotifyMode(mode: String) {
        appPrefs.adhkarNotifyMode = mode
        _adhkarNotifyMode.value = mode
    }

    fun selectWirdNotifyMode(mode: String) {
        appPrefs.wirdNotifyMode = mode
        _wirdNotifyMode.value = mode
    }

    fun toggleDailyDua() {
        val next = !_dailyDuaEnabled.value
        appPrefs.dailyDuaEnabled = next
        _dailyDuaEnabled.value = next
    }

    fun toggleCustomRemindersEnabled() {
        val next = !_customRemindersEnabled.value
        appPrefs.customRemindersEnabled = next
        _customRemindersEnabled.value = next
    }

    fun selectCustomRemindersNotifyMode(mode: String) {
        appPrefs.customRemindersNotifyMode = mode
        _customRemindersNotifyMode.value = mode
    }

    fun toggleIstiadha() {
        val next = !_istiadhaEnabled.value
        appPrefs.istiadhaEnabled = next
        _istiadhaEnabled.value = next
    }

    fun selectCityIndex(index: Int) {
        val safe = index.coerceAtLeast(0)
        appPrefs.clearCustomCity()
        _customPrayerCity.value = null
        appPrefs.selectedCityIndex = safe
        _selectedCityIndex.value = safe
        _hasUserSelectedCity.value = true
    }

    fun selectCustomPrayerCity(city: CitySearchResult) {
        appPrefs.saveCustomCity(city.name, city.country, city.lat, city.lng, city.timezone)
        _customPrayerCity.value = city
        _hasUserSelectedCity.value = true
        refreshPrayerTimes(city.lat, city.lng, city.country, city.timezone)
    }

    fun refreshPrayerTimes(lat: Double, lng: Double, countryName: String?, timeZoneId: String?) {
        if (_isRefreshingPrayerTimes.value) return
        _isRefreshingPrayerTimes.value = true
        _prayerStatusMessage.value = "جاري التحديث..."
        val profile = ArabicUtils.resolveHijriCountryProfile(countryName)
        viewModelScope.launch {
            val result = AlAdhanRepository.fetchPrayerTimings(
                lat = lat,
                lng = lng,
                countryCode = profile.countryCode,
                timeZoneId = timeZoneId ?: profile.timeZoneId
            )
            if (result != null) {
                _alAdhanResult.value = result
                appPrefs.cachedAlAdhanJson = AlAdhanRepository.toJsonString(result)
                _prayerStatusMessage.value = "متصل • AlAdhan"
            } else {
                _prayerStatusMessage.value = if (_alAdhanResult.value != null) "دون اتصال (محفوظ)" else "حساب فلكي محلي"
            }
            _isRefreshingPrayerTimes.value = false
        }
    }

    fun updatePrayerMinuteOffset(key: String, minutes: Int) {
        val clamped = minutes.coerceIn(-30, 30)
        val updated = _prayerMinuteOffsets.value.toMutableMap().apply { put(key, clamped) }
        appPrefs.savePrayerMinuteOffsets(updated)
        _prayerMinuteOffsets.value = updated
    }

    fun resetPrayerMinuteOffsets() {
        appPrefs.savePrayerMinuteOffsets(emptyMap())
        _prayerMinuteOffsets.value = emptyMap()
    }

    private fun parseCustomCity(raw: String?): CitySearchResult? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(raw)
            val name = obj.optString("name").ifBlank { return null }
            val country = obj.optString("country")
            val lat = obj.optDouble("lat", Double.NaN)
            val lng = obj.optDouble("lng", Double.NaN)
            val tz = obj.optString("timezone").ifBlank { null }
            if (lat.isNaN() || lng.isNaN()) null
            else CitySearchResult(name = name, country = country, lat = lat, lng = lng, timezone = tz)
        } catch (_: Exception) {
            null
        }
    }

    fun toggleTasbeehSound() {
        val next = !_tasbeehSoundEnabled.value
        appPrefs.tasbeehSoundEnabled = next
        _tasbeehSoundEnabled.value = next
    }

    fun selectLanguageCode(code: String) {
        appPrefs.selectedLanguageCode = code
        _selectedLanguageCode.value = code
    }

    fun toggleKhatmaDay(day: Int) {
        if (day !in 1..30) return
        val updated = _khatmaCompletedDays.value.toMutableSet()
        if (!updated.add(day)) updated.remove(day)
        appPrefs.setKhatmaCompletedDays(updated)
        _khatmaCompletedDays.value = updated
    }

    fun toggleUmrahRound(isSai: Boolean, round: Int) {
        if (round !in 1..7) return
        val flow = if (isSai) _saiRoundsDone else _tawafRoundsDone
        val updated = flow.value.toMutableSet()
        if (!updated.add(round)) updated.remove(round)
        appPrefs.setCompletedRounds(isSai, updated)
        flow.value = updated
    }

    fun resetUmrahRounds(isSai: Boolean) {
        appPrefs.setCompletedRounds(isSai, emptySet())
        if (isSai) {
            _saiRoundsDone.value = emptySet()
        } else {
            _tawafRoundsDone.value = emptySet()
        }
    }

    fun toggleFavoriteShareCard(cardId: String) {
        if (cardId.isBlank()) return
        val updated = _favoriteShareCardIds.value.toMutableSet()
        if (!updated.add(cardId)) updated.remove(cardId)
        appPrefs.setFavoriteShareCardIds(updated)
        _favoriteShareCardIds.value = updated
    }

    fun addCustomReminder(title: String, time: String, intervalMinutes: Int = 0) {
        val cleanTitle = title.trim().ifBlank { "تذكير بالذكر" }
        val cleanTime = time.trim().ifBlank { "09:00" }
        val entry = CustomReminder(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            time = cleanTime,
            enabled = true,
            intervalMinutes = intervalMinutes.coerceAtLeast(0)
        )
        val updated = _customReminders.value + entry
        appPrefs.saveCustomReminders(updated)
        _customReminders.value = updated
        downloadCustomReminderAudio(entry)
    }

    fun updateCustomReminder(id: String, title: String, time: String, intervalMinutes: Int) {
        val cleanTitle = title.trim().ifBlank { "تذكير بالذكر" }
        val cleanTime = time.trim().ifBlank { "09:00" }
        var textChanged = false
        var updatedEntry: CustomReminder? = null
        val updated = _customReminders.value.map { existing ->
            if (existing.id == id) {
                textChanged = existing.title != cleanTitle
                val next = existing.copy(
                    title = cleanTitle,
                    time = cleanTime,
                    intervalMinutes = intervalMinutes.coerceAtLeast(0)
                )
                updatedEntry = next
                next
            } else {
                existing
            }
        }
        appPrefs.saveCustomReminders(updated)
        _customReminders.value = updated
        val target = updatedEntry ?: return
        if (textChanged || !CustomReminderVoiceSynthesizer.hasOfflineAudio(getApplication(), id)) {
            downloadCustomReminderAudio(target)
        }
    }

    fun downloadCustomReminderAudio(reminder: CustomReminder) {
        val currentMap = _customReminderAudioStates.value.toMutableMap()
        currentMap[reminder.id] = "downloading"
        _customReminderAudioStates.value = currentMap

        viewModelScope.launch {
            val result = CustomReminderVoiceSynthesizer.synthesizeToOfflineFile(
                context = getApplication(),
                reminderId = reminder.id,
                rawText = reminder.title
            )
            val nextMap = _customReminderAudioStates.value.toMutableMap()
            nextMap[reminder.id] = if (result.isSuccess) "ready" else "error"
            _customReminderAudioStates.value = nextMap
        }
    }

    fun toggleCustomReminder(id: String) {
        val updated = _customReminders.value.map {
            if (it.id == id) it.copy(enabled = !it.enabled) else it
        }
        appPrefs.saveCustomReminders(updated)
        _customReminders.value = updated
    }

    fun deleteCustomReminder(id: String) {
        val updated = _customReminders.value.filterNot { it.id == id }
        appPrefs.saveCustomReminders(updated)
        _customReminders.value = updated
        CustomReminderVoiceSynthesizer.deleteOfflineAudio(getApplication(), id)
        val nextMap = _customReminderAudioStates.value.toMutableMap()
        nextMap.remove(id)
        _customReminderAudioStates.value = nextMap
    }

    fun swapHomeTiles(page: Int, fromIndex: Int, toIndex: Int, defaultIds: List<String>) {
        if (fromIndex == toIndex) return
        val currentRaw = _homeTileOrders.value[page].orEmpty()
        val normalized = buildList {
            currentRaw.forEach { if (it in defaultIds && it !in this) add(it) }
            defaultIds.forEach { if (it !in this) add(it) }
        }.toMutableList()
        if (fromIndex !in normalized.indices || toIndex !in normalized.indices) return
        val tmp = normalized[fromIndex]
        normalized[fromIndex] = normalized[toIndex]
        normalized[toIndex] = tmp

        val updatedMap = _homeTileOrders.value.toMutableMap()
        if (normalized == defaultIds) {
            updatedMap.remove(page)
        } else {
            updatedMap[page] = normalized
        }
        if (updatedMap.isEmpty()) {
            appPrefs.clearHomeTileOrders()
        } else {
            appPrefs.saveAllHomeTileOrders(updatedMap)
        }
        _homeTileOrders.value = updatedMap
    }

    fun resetHomeTileOrders() {
        appPrefs.clearHomeTileOrders()
        _homeTileOrders.value = emptyMap()
    }

    fun recordManualReadingSave(surahNumber: Int, surahName: String, ayahNumber: Int, page: Int) {
        _manualReadingSave.value = appPrefs.saveManualReadingPosition(surahNumber, surahName, ayahNumber, page)
    }

    fun addBookmark(surahNumber: Int, ayahNumber: Int, label: String) {
        val surahName = SurahCatalog.byNumber(surahNumber).nameArabic
        val currentPage = _readerState.value.ayahs
            .firstOrNull { it.surahNumber == surahNumber && it.numberInSurah == ayahNumber }
            ?.page ?: readingState.value.lastPage
        recordManualReadingSave(surahNumber, surahName, ayahNumber, currentPage)
        viewModelScope.launch {
            repository.addBookmark(surahNumber, ayahNumber, label)
        }
    }

    fun deleteBookmark(id: Int) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
        }
    }

    fun addCustomDua(title: String, text: String) {
        viewModelScope.launch {
            repository.addCustomDua(title, text)
        }
    }

    fun deleteCustomDua(id: Int) {
        viewModelScope.launch {
            repository.deleteCustomDua(id)
        }
    }

    fun incrementTasbeeh(item: TasbeehEntity) {
        viewModelScope.launch {
            val newCount = if (item.count + 1 >= item.target) 0 else item.count + 1
            repository.saveTasbeeh(
                item.copy(
                    count = newCount,
                    totalLifetime = item.totalLifetime + 1
                )
            )
        }
    }

    fun resetTasbeeh(item: TasbeehEntity) {
        viewModelScope.launch {
            repository.saveTasbeeh(item.copy(count = 0))
        }
    }

    fun updateTasbeehTarget(item: TasbeehEntity, newTarget: Int) {
        viewModelScope.launch {
            val safeTarget = newTarget.coerceAtLeast(1)
            repository.saveTasbeeh(item.copy(target = safeTarget, count = item.count.coerceAtMost(safeTarget - 1)))
        }
    }

    fun updateHifz(surah: SurahInfo, memorizedAyahs: Int) {
        viewModelScope.launch {
            repository.updateHifzProgress(surah.number, memorizedAyahs, surah.ayahCount)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
