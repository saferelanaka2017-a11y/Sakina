package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.navigation.AppRoutes
import com.example.ui.MushafViewModel
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.audio.AudioPlayerScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.reader.MushafReaderScreen
import com.example.ui.screens.search.VoiceSearchScreen
import com.example.ui.screens.settings.AboutScreen
import com.example.ui.screens.settings.AppIconPickerScreen
import com.example.ui.screens.settings.ContactUsScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SourcesAndLicensesScreen
import com.example.ui.screens.settings.StorageScreen
import com.example.ui.screens.settings.ThemePickerScreen
import com.example.ui.screens.surahs.SurahListScreen
import com.example.ui.screens.tools.AdhkarScreen
import com.example.ui.screens.tools.DedicationScreen
import com.example.ui.screens.tools.DuasScreen
import com.example.ui.screens.tools.FavoritesScreen
import com.example.ui.screens.tools.HajjUmrahHubScreen
import com.example.ui.screens.tools.HifzScreen
import com.example.ui.screens.tools.KhatmaScreen
import com.example.ui.screens.tools.NamesOfAllahScreen
import com.example.ui.screens.tools.NearbyMosquesScreen
import com.example.ui.screens.tools.NotificationsScreen
import com.example.ui.screens.tools.IslamicCityPresets
import com.example.ui.screens.tools.PrayerGuideHubScreen
import com.example.ui.screens.tools.PrayerTimesScreen
import com.example.ui.screens.tools.QiblaCompassScreen
import com.example.ui.screens.tools.RuqyahScreen
import com.example.ui.screens.tools.ShareCardsScreen
import com.example.ui.screens.tools.TasbeehScreen
import com.example.ui.theme.ElMushafTheme
import com.example.ui.theme.LocalAppPalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val appViewModel: MushafViewModel = viewModel()
            val appThemeMode by appViewModel.appThemeMode.collectAsStateWithLifecycle()

            LaunchedEffect(appThemeMode) {
                val barStyle = if (appThemeMode.isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            ElMushafTheme(themeMode = appThemeMode) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ElMushafApp(viewModel = appViewModel)
                }
            }
        }
    }
}

@Composable
private fun ElMushafApp(
    viewModel: MushafViewModel
) {
    val navController = rememberNavController()
    val readingState by viewModel.readingState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val tasbeehList by viewModel.tasbeehList.collectAsStateWithLifecycle()
    val hifzProgress by viewModel.hifzProgress.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val customDuas by viewModel.customDuas.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val tafsirAudioState by viewModel.tafsirAudioState.collectAsStateWithLifecycle()
    val umrahPrayers by viewModel.umrahPrayers.collectAsStateWithLifecycle()
    val shareCardsData by viewModel.shareCardsData.collectAsStateWithLifecycle()
    val hijriDayOffset by viewModel.hijriDayOffset.collectAsStateWithLifecycle()
    val appThemeMode by viewModel.appThemeMode.collectAsStateWithLifecycle()
    val manualReadingSave by viewModel.manualReadingSave.collectAsStateWithLifecycle()
    val readerBgIndex by viewModel.readerBgIndex.collectAsStateWithLifecycle()
    val readerBold by viewModel.readerBold.collectAsStateWithLifecycle()
    val prayerNotifyEnabled by viewModel.prayerNotifyEnabled.collectAsStateWithLifecycle()
    val prayerNotifyMode by viewModel.prayerNotifyMode.collectAsStateWithLifecycle()
    val useFajrAdhanAtFajr by viewModel.useFajrAdhanAtFajr.collectAsStateWithLifecycle()
    val quranReminderEnabled by viewModel.quranReminderEnabled.collectAsStateWithLifecycle()
    val adhkarNotifyMode by viewModel.adhkarNotifyMode.collectAsStateWithLifecycle()
    val wirdNotifyMode by viewModel.wirdNotifyMode.collectAsStateWithLifecycle()
    val dailyDuaEnabled by viewModel.dailyDuaEnabled.collectAsStateWithLifecycle()
    val customRemindersEnabled by viewModel.customRemindersEnabled.collectAsStateWithLifecycle()
    val customRemindersNotifyMode by viewModel.customRemindersNotifyMode.collectAsStateWithLifecycle()
    val istiadhaEnabled by viewModel.istiadhaEnabled.collectAsStateWithLifecycle()
    val selectedCityIndex by viewModel.selectedCityIndex.collectAsStateWithLifecycle()
    val hasUserSelectedCity by viewModel.hasUserSelectedCity.collectAsStateWithLifecycle()
    val customPrayerCity by viewModel.customPrayerCity.collectAsStateWithLifecycle()
    val alAdhanResult by viewModel.alAdhanResult.collectAsStateWithLifecycle()
    val prayerMinuteOffsets by viewModel.prayerMinuteOffsets.collectAsStateWithLifecycle()
    val isRefreshingPrayerTimes by viewModel.isRefreshingPrayerTimes.collectAsStateWithLifecycle()
    val prayerStatusMessage by viewModel.prayerStatusMessage.collectAsStateWithLifecycle()
    val selectedCountryName = customPrayerCity?.country?.ifBlank { null } ?: if (hasUserSelectedCity) {
        IslamicCityPresets.getOrNull(selectedCityIndex.coerceIn(0, IslamicCityPresets.lastIndex))?.country
    } else {
        null
    }
    val tasbeehSoundEnabled by viewModel.tasbeehSoundEnabled.collectAsStateWithLifecycle()
    val selectedLanguageCode by viewModel.selectedLanguageCode.collectAsStateWithLifecycle()
    val khatmaCompletedDays by viewModel.khatmaCompletedDays.collectAsStateWithLifecycle()
    val tawafRoundsDone by viewModel.tawafRoundsDone.collectAsStateWithLifecycle()
    val saiRoundsDone by viewModel.saiRoundsDone.collectAsStateWithLifecycle()
    val favoriteShareCardIds by viewModel.favoriteShareCardIds.collectAsStateWithLifecycle()
    val customReminders by viewModel.customReminders.collectAsStateWithLifecycle()
    val customReminderAudioStates by viewModel.customReminderAudioStates.collectAsStateWithLifecycle()
    val homeTileOrders by viewModel.homeTileOrders.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route.orEmpty()
    val isInReader = currentRoute.startsWith("reader/")

    val palette = LocalAppPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgMid)
    ) {
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(AppRoutes.HOME) {
                HomeScreen(
                    readingState = readingState,
                    hijriDayOffset = hijriDayOffset,
                    selectedCountryName = selectedCountryName,
                    manualReadingSave = manualReadingSave,
                    homeTileOrders = homeTileOrders,
                    onSwapHomeTiles = { page, fromIdx, toIdx, defaultIds ->
                        viewModel.swapHomeTiles(page, fromIdx, toIdx, defaultIds)
                    },
                    onResetHomeTileOrders = { viewModel.resetHomeTileOrders() },
                    onNavigate = { route -> navController.navigate(route) },
                    onStartReading = {
                        navController.navigate(AppRoutes.reader(1, 1))
                    },
                    onContinueReading = {
                        navController.navigate(
                            AppRoutes.reader(
                                readingState.lastSurahNumber.coerceIn(1, 114),
                                readingState.lastAyahNumber.coerceAtLeast(1)
                            )
                        )
                    },
                    onContinueFromTarget = { surahNum, ayahNum ->
                        navController.navigate(AppRoutes.reader(surahNum, ayahNum))
                    },
                    onVoiceSearchClick = {
                        navController.navigate(AppRoutes.search(startVoice = true))
                    }
                )
            }

            composable(
                route = AppRoutes.READER,
                arguments = listOf(
                    navArgument("surahNumber") { type = NavType.IntType },
                    navArgument("ayahNumber") { type = NavType.IntType; defaultValue = 1 },
                    navArgument("muallim") { type = NavType.BoolType; defaultValue = false }
                )
            ) { entry ->
                val surahNum = entry.arguments?.getInt("surahNumber") ?: 1
                val ayahNum = entry.arguments?.getInt("ayahNumber") ?: 1
                val startMuallim = entry.arguments?.getBoolean("muallim") ?: false
                LaunchedEffect(surahNum, ayahNum) {
                    viewModel.openSurah(surahNum, ayahNum)
                }
                MushafReaderScreen(
                    state = readerState,
                    readingState = readingState,
                    favorites = favorites,
                    bookmarks = bookmarks,
                    audioState = audioState,
                    selectedReciterId = readingState.preferredReciterId,
                    readerBgIndex = readerBgIndex,
                    readerBold = readerBold,
                    initialMuallimMode = startMuallim,
                    istiadhaEnabled = istiadhaEnabled,
                    onSelectReaderBg = { viewModel.selectReaderBg(it) },
                    onToggleReaderBold = { viewModel.toggleReaderBold() },
                    onSelectReciter = { viewModel.selectReciter(it) },
                    onCycleRepeat = { viewModel.cycleAudioRepeat() },
                    onSetRepeatCount = { viewModel.setAudioRepeatCount(it) },
                    onSetPlaybackSpeed = { viewModel.setPlaybackSpeed(it) },
                    onToggleAudioPlayPause = { viewModel.audioManager.togglePlayPause() },
                    onStopAudio = { viewModel.audioManager.stopAll() },
                    onBackClick = { navController.popBackStack() },
                    onOpenSurah = { nextSurah ->
                        viewModel.openSurah(nextSurah, 1)
                    },
                    onOpenPage = { pageNum ->
                        viewModel.openPage(pageNum)
                    },
                    onLoadPageAyahs = { pageNum ->
                        viewModel.loadPageAyahsForPager(pageNum)
                    },
                    onAyahSelected = { viewModel.selectAyahForTafsir(it) },
                    onSwitchTafsirEdition = { viewModel.switchTafsirEdition(it) },
                    onToggleFavorite = { ayah, name -> viewModel.toggleFavorite(ayah, name) },
                    onToggleBookmark = { sNum, aNum, page -> viewModel.toggleBookmarkForAyah(sNum, aNum, page) },
                    onPlayMuallimAyah = { ayah, autoAdvance -> viewModel.playMuallimAyah(ayah, autoAdvance) },
                    onDownloadCurrentSurah = { cb ->
                        viewModel.downloadSurahAudio(readerState.surah, viewModel.currentReciter(), cb)
                    },
                    onSpeakTafsir = { name, num, text -> viewModel.playTafsirAudio(name, num, text) },
                    onFontSizeChange = { viewModel.updateFontSize(it) },
                    onToggleNightMode = { viewModel.toggleNightReader() }
                )
            }

            composable(AppRoutes.SURAH_LIST) {
                SurahListScreen(
                    surahs = viewModel.allSurahs,
                    onBackClick = { navController.popBackStack() },
                    onSurahClick = { surahNum -> navController.navigate(AppRoutes.reader(surahNum, 1)) },
                    onPlaySurahClick = { surah ->
                        viewModel.playSurahAudio(surah)
                    },
                    onVoiceSearchClick = {
                        navController.navigate(AppRoutes.search(startVoice = true))
                    }
                )
            }

            composable(
                route = AppRoutes.SEARCH,
                arguments = listOf(
                    navArgument("startVoice") { type = NavType.BoolType; defaultValue = false }
                )
            ) { entry ->
                val startVoice = entry.arguments?.getBoolean("startVoice") ?: false
                VoiceSearchScreen(
                    state = searchState,
                    autoStartVoice = startVoice,
                    onBackClick = { navController.popBackStack() },
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    onSearch = { query, fromVoice -> viewModel.performSearch(query, fromVoice) },
                    onToggleAutoNavigate = { viewModel.toggleAutoNavigateOnVoice() },
                    onConsumeDirectMatch = { viewModel.consumeDirectMatch() },
                    onVoiceListeningChanged = { listening, msg -> viewModel.setVoiceListening(listening, msg) },
                    onResultClick = { surahNum, ayahNum ->
                        navController.navigate(AppRoutes.reader(surahNum, ayahNum))
                    }
                )
            }

            composable(AppRoutes.AUDIO_QURAN) {
                AudioPlayerScreen(
                    modeIsTafsir = false,
                    surahs = viewModel.allSurahs,
                    selectedReciterId = readingState.preferredReciterId,
                    audioState = audioState,
                    onBackClick = { navController.popBackStack() },
                    onSelectReciter = { viewModel.selectReciter(it) },
                    onPlaySurah = { surah, reciter -> viewModel.playSurahAudio(surah, reciter) },
                    onSpeakTafsir = { name, num, text -> viewModel.playTafsirAudio(name, num, text) },
                    onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                    onSeek = { viewModel.audioManager.seekTo(it) },
                    onSeekRelative = { viewModel.audioManager.seekRelative(it) },
                    onStop = { viewModel.audioManager.stopAll() },
                    onOpenStorage = { navController.navigate(AppRoutes.STORAGE) },
                    onOpenMuallim = { surahNum ->
                        navController.navigate(AppRoutes.reader(surahNum, 1, muallim = true))
                    },
                    onDownloadSurah = { surah, reciter, cb -> viewModel.downloadSurahAudio(surah, reciter, cb) },
                    onSetSleepTimer = { viewModel.audioManager.setSleepTimerMinutes(it) }
                )
            }

            composable(AppRoutes.TAFSIR_AUDIO) {
                AudioPlayerScreen(
                    modeIsTafsir = true,
                    surahs = viewModel.allSurahs,
                    selectedReciterId = readingState.preferredReciterId,
                    audioState = audioState,
                    tafsirAudioState = tafsirAudioState,
                    onLoadTafsirAudio = { force -> viewModel.loadMp3QuranTafsir(force) },
                    onPlayTafsirEpisode = { item -> viewModel.playTafsirAudioEpisode(item) },
                    onDownloadTafsirEpisode = { item, cb -> viewModel.downloadTafsirAudioEpisode(item, cb) },
                    onIsTafsirEpisodeCached = { url -> viewModel.audioManager.isAnyCached(listOf(url)) },
                    onBackClick = { navController.popBackStack() },
                    onSelectReciter = { viewModel.selectReciter(it) },
                    onPlaySurah = { surah, reciter -> viewModel.playSurahAudio(surah, reciter) },
                    onSpeakTafsir = { name, num, text -> viewModel.playTafsirAudio(name, num, text) },
                    onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                    onSeek = { viewModel.audioManager.seekTo(it) },
                    onSeekRelative = { viewModel.audioManager.seekRelative(it) },
                    onStop = { viewModel.audioManager.stopAll() },
                    onOpenStorage = { navController.navigate(AppRoutes.STORAGE) },
                    onDownloadSurah = { surah, reciter, cb -> viewModel.downloadSurahAudio(surah, reciter, cb) },
                    onSetSleepTimer = { viewModel.audioManager.setSleepTimerMinutes(it) }
                )
            }

            composable(AppRoutes.KHATMA) {
                KhatmaScreen(
                    readingState = readingState,
                    completedDays = khatmaCompletedDays,
                    onToggleDay = { viewModel.toggleKhatmaDay(it) },
                    onBackClick = { navController.popBackStack() },
                    onOpenReading = {
                        navController.navigate(
                            AppRoutes.reader(
                                readingState.lastSurahNumber.coerceIn(1, 114),
                                readingState.lastAyahNumber.coerceAtLeast(1)
                            )
                        )
                    },
                    onSetRange = { s, e -> viewModel.updateKhatmaRange(s, e) },
                    onAdvancePages = { delta -> viewModel.advanceKhatmaCompleted(delta) }
                )
            }

            composable(AppRoutes.HIFZ) {
                HifzScreen(
                    surahs = viewModel.allSurahs,
                    progressList = hifzProgress,
                    onBackClick = { navController.popBackStack() },
                    onUpdateMemorized = { surah, count -> viewModel.updateHifz(surah, count) },
                    onOpenSurah = { num -> navController.navigate(AppRoutes.reader(num, 1)) }
                )
            }

            composable(AppRoutes.PRAYER_TIMES) {
                PrayerTimesScreen(
                    hijriDayOffset = hijriDayOffset,
                    selectedCityIndex = selectedCityIndex,
                    customCity = customPrayerCity,
                    alAdhanResult = alAdhanResult,
                    prayerMinuteOffsets = prayerMinuteOffsets,
                    isRefreshingTimings = isRefreshingPrayerTimes,
                    prayerStatusMessage = prayerStatusMessage,
                    prayerNotifyEnabled = prayerNotifyEnabled,
                    prayerNotifyMode = prayerNotifyMode,
                    useFajrAdhanAtFajr = useFajrAdhanAtFajr,
                    onSelectCityIndex = { viewModel.selectCityIndex(it) },
                    onSelectCustomCity = { viewModel.selectCustomPrayerCity(it) },
                    onRefreshTimings = { lat, lng, country, tz ->
                        viewModel.refreshPrayerTimes(lat, lng, country, tz)
                    },
                    onUpdateMinuteOffset = { key, min -> viewModel.updatePrayerMinuteOffset(key, min) },
                    onResetMinuteOffsets = { viewModel.resetPrayerMinuteOffsets() },
                    onTogglePrayerNotify = { viewModel.togglePrayerNotify() },
                    onSelectPrayerNotifyMode = { viewModel.selectPrayerNotifyMode(it) },
                    onToggleUseFajrAdhan = { viewModel.toggleUseFajrAdhan() },
                    onOpenNearbyMosques = { navController.navigate(AppRoutes.NEARBY_MOSQUES) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.QIBLA) {
                QiblaCompassScreen(
                    selectedCityIndex = selectedCityIndex,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.ADHKAR) {
                AdhkarScreen(onBackClick = { navController.popBackStack() })
            }

            composable(AppRoutes.DUAS) {
                DuasScreen(
                    customDuas = customDuas,
                    umrahPrayers = umrahPrayers,
                    onBackClick = { navController.popBackStack() },
                    onAddCustomDua = { title, text -> viewModel.addCustomDua(title, text) },
                    onDeleteCustomDua = { viewModel.deleteCustomDua(it) }
                )
            }

            composable(AppRoutes.TASBEEH) {
                TasbeehScreen(
                    items = tasbeehList,
                    soundEnabled = tasbeehSoundEnabled,
                    onToggleSound = { viewModel.toggleTasbeehSound() },
                    onBackClick = { navController.popBackStack() },
                    onIncrement = { viewModel.incrementTasbeeh(it) },
                    onReset = { viewModel.resetTasbeeh(it) },
                    onChangeTarget = { item, newTarget -> viewModel.updateTasbeehTarget(item, newTarget) }
                )
            }

            composable(AppRoutes.FAVORITES) {
                FavoritesScreen(
                    favorites = favorites,
                    bookmarks = bookmarks,
                    onBackClick = { navController.popBackStack() },
                    onOpenAyah = { surahNum, ayahNum ->
                        navController.navigate(AppRoutes.reader(surahNum, ayahNum))
                    },
                    onRemoveFavorite = { viewModel.removeFavorite(it) },
                    onRemoveBookmark = { viewModel.deleteBookmark(it) }
                )
            }

            composable(AppRoutes.SHARE_CARDS) {
                ShareCardsScreen(
                    signature = readingState.cardSignature,
                    favoriteCardIds = favoriteShareCardIds,
                    onToggleFavoriteCard = { viewModel.toggleFavoriteShareCard(it) },
                    onSignatureChange = { viewModel.updateCardSignature(it) },
                    onBackClick = { navController.popBackStack() },
                    shareCardsData = shareCardsData
                )
            }

            composable(AppRoutes.PRAYER_GUIDE) {
                PrayerGuideHubScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.RUQYAH) {
                RuqyahScreen(onBackClick = { navController.popBackStack() })
            }

            composable(AppRoutes.HAJJ_UMRAH) {
                HajjUmrahHubScreen(
                    umrahPrayers = umrahPrayers,
                    tawafRoundsDone = tawafRoundsDone,
                    saiRoundsDone = saiRoundsDone,
                    onToggleRound = { isSai, round -> viewModel.toggleUmrahRound(isSai, round) },
                    onResetRounds = { isSai -> viewModel.resetUmrahRounds(isSai) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.NAMES_OF_ALLAH) {
                NamesOfAllahScreen(onBackClick = { navController.popBackStack() })
            }

            composable(AppRoutes.NEARBY_MOSQUES) {
                NearbyMosquesScreen(onBackClick = { navController.popBackStack() })
            }

            composable(AppRoutes.DEDICATION) {
                DedicationScreen(onBackClick = { navController.popBackStack() })
            }

            composable(AppRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    readingState = readingState,
                    quranReminderEnabled = quranReminderEnabled,
                    adhkarNotifyMode = adhkarNotifyMode,
                    wirdNotifyMode = wirdNotifyMode,
                    dailyDuaEnabled = dailyDuaEnabled,
                    istiadhaEnabled = istiadhaEnabled,
                    prayerNotifyEnabled = prayerNotifyEnabled,
                    prayerNotifyMode = prayerNotifyMode,
                    useFajrAdhanAtFajr = useFajrAdhanAtFajr,
                    customRemindersEnabled = customRemindersEnabled,
                    customRemindersNotifyMode = customRemindersNotifyMode,
                    customReminders = customReminders,
                    customReminderAudioStates = customReminderAudioStates,
                    onTogglePrayerNotify = { viewModel.togglePrayerNotify() },
                    onSelectPrayerNotifyMode = { viewModel.selectPrayerNotifyMode(it) },
                    onToggleUseFajrAdhan = { viewModel.toggleUseFajrAdhan() },
                    onToggleQuranReminder = { viewModel.toggleQuranReminder() },
                    onSelectAdhkarNotifyMode = { viewModel.selectAdhkarNotifyMode(it) },
                    onSelectWirdNotifyMode = { viewModel.selectWirdNotifyMode(it) },
                    onToggleDailyDua = { viewModel.toggleDailyDua() },
                    onToggleIstiadha = { viewModel.toggleIstiadha() },
                    onToggleCustomRemindersEnabled = { viewModel.toggleCustomRemindersEnabled() },
                    onSelectCustomRemindersNotifyMode = { viewModel.selectCustomRemindersNotifyMode(it) },
                    onAddCustomReminder = { title, time, intervalMin ->
                        viewModel.addCustomReminder(title, time, intervalMin)
                    },
                    onUpdateCustomReminder = { id, title, time, intervalMin ->
                        viewModel.updateCustomReminder(id, title, time, intervalMin)
                    },
                    onRetryDownloadCustomReminder = { rem ->
                        viewModel.downloadCustomReminderAudio(rem)
                    },
                    onToggleCustomReminder = { viewModel.toggleCustomReminder(it) },
                    onDeleteCustomReminder = { viewModel.deleteCustomReminder(it) },
                    onBackClick = { navController.popBackStack() },
                    onToggleSalawat = { viewModel.toggleSalawatReminder() },
                    onToggleMorningAdhkar = { viewModel.toggleMorningAdhkarReminder() },
                    onToggleEveningAdhkar = { viewModel.toggleEveningAdhkarReminder() },
                    onToggleDailyWird = { viewModel.toggleDailyWirdReminder() },
                    onUpdateTime = { type, time -> viewModel.updateReminderTime(type, time) }
                )
            }

            composable(AppRoutes.SETTINGS) {
                SettingsScreen(
                    readingState = readingState,
                    hijriDayOffset = hijriDayOffset,
                    selectedCountryName = selectedCountryName,
                    appThemeMode = appThemeMode,
                    selectedLanguageCode = selectedLanguageCode,
                    onBackClick = { navController.popBackStack() },
                    onSelectTafsir = { viewModel.switchTafsirEdition(it) },
                    onSelectReciter = { viewModel.selectReciter(it) },
                    onSelectLanguage = { viewModel.selectLanguageCode(it) },
                    onFontSizeChange = { viewModel.updateFontSize(it) },
                    onToggleNightReader = { viewModel.toggleNightReader() },
                    onAdjustHijriOffset = { viewModel.adjustHijriOffset(it) },
                    onOpenThemePicker = { navController.navigate(AppRoutes.THEME_PICKER) },
                    onOpenIconPicker = { navController.navigate(AppRoutes.ICON_PICKER) },
                    onOpenNotifications = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                    onOpenSources = { navController.navigate(AppRoutes.SOURCES) },
                    onOpenAbout = { navController.navigate(AppRoutes.ABOUT) },
                    onOpenContact = { navController.navigate(AppRoutes.CONTACT) },
                    onOpenStorage = { navController.navigate(AppRoutes.STORAGE) }
                )
            }

            composable(AppRoutes.THEME_PICKER) {
                ThemePickerScreen(
                    currentTheme = appThemeMode,
                    onSelectTheme = { viewModel.selectAppThemeMode(it) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.ICON_PICKER) {
                AppIconPickerScreen(
                    selectedIndex = readingState.selectedIconIndex,
                    onSelectIcon = { viewModel.selectIconPreset(it) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.ABOUT) {
                AboutScreen(
                    onBackClick = { navController.popBackStack() },
                    onOpenSources = { navController.navigate(AppRoutes.SOURCES) }
                )
            }

            composable(AppRoutes.SOURCES) {
                SourcesAndLicensesScreen(
                    selectedIconIndex = readingState.selectedIconIndex,
                    onBackClick = { navController.popBackStack() },
                    onLoadLicenseText = { path -> viewModel.loadLicenseText(path) }
                )
            }

            composable(AppRoutes.STORAGE) {
                StorageScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.CONTACT) {
                ContactUsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // Persistent mini audio player overlay when audio/Tafsir is playing outside Mushaf Reader
        if (!isInReader) {
            MiniAudioPlayerBar(
                audioState = audioState,
                onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                onClose = { viewModel.audioManager.stopAll() },
                onOpenAudio = {
                    val target = if (audioState.isTafsirSpeech) AppRoutes.TAFSIR_AUDIO else AppRoutes.AUDIO_QURAN
                    navController.navigate(target) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
