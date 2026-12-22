package com.example.ui.screens.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.ReadingStateEntity
import com.example.data.model.AvailableReciters
import com.example.data.model.AyahItem
import com.example.data.seed.SurahCatalog
import com.example.ui.ReaderUiState
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.AudioPlaybackState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MushafReaderScreen(
    state: ReaderUiState,
    readingState: ReadingStateEntity,
    favorites: List<FavoriteAyahEntity>,
    bookmarks: List<BookmarkEntity> = emptyList(),
    audioState: AudioPlaybackState = AudioPlaybackState(),
    selectedReciterId: String = AvailableReciters.first().id,
    readerBgIndex: Int = 0,
    readerBold: Boolean = false,
    initialMuallimMode: Boolean = false,
    istiadhaEnabled: Boolean = true,
    onSelectReaderBg: (Int) -> Unit = {},
    onToggleReaderBold: () -> Unit = {},
    onSelectReciter: (String) -> Unit = {},
    onCycleRepeat: () -> Unit = {},
    onSetRepeatCount: (Int) -> Unit = {},
    onSetPlaybackSpeed: (Float) -> Unit = {},
    onToggleAudioPlayPause: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    onBackClick: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenPage: (Int) -> Unit = {},
    onLoadPageAyahs: suspend (Int) -> List<AyahItem> = { emptyList() },
    onAyahSelected: (AyahItem?) -> Unit,
    onSwitchTafsirEdition: (String) -> Unit,
    onToggleFavorite: (AyahItem, String) -> Unit,
    onToggleBookmark: (surahNumber: Int, ayahNumber: Int, page: Int) -> Unit = { _, _, _ -> },
    onPlayMuallimAyah: (AyahItem, Boolean) -> Unit = { _, _ -> },
    onDownloadCurrentSurah: ((Boolean) -> Unit) -> Unit = { cb -> cb(false) },
    onSpeakTafsir: (String, Int, String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleNightMode: () -> Unit
) {
    val palette = LocalAppPalette.current
    val scope = rememberCoroutineScope()

    var isMuallimMode by remember(initialMuallimMode) { mutableStateOf(initialMuallimMode) }
    var dimOthers by remember { mutableStateOf(true) }
    var autoAdvance by remember { mutableStateOf(true) }
    var muallimLightPaper by remember { mutableStateOf(true) }

    var showToolbars by remember { mutableStateOf(true) }
    var showBgSheet by remember { mutableStateOf(false) }
    var showSurahSheet by remember { mutableStateOf(false) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showPageJumpSheet by remember { mutableStateOf(false) }
    var showAudioOptionsSheet by remember { mutableStateOf(false) }
    var showMuallimSettingsSheet by remember { mutableStateOf(false) }

    // Live font size for frame-by-frame reflow during pinch-to-zoom without DB churn
    var liveFontSizeSp by remember { mutableFloatStateOf(readingState.fontSizeSp.coerceIn(MIN_MUSHAF_FONT_SP, MAX_MUSHAF_FONT_SP)) }
    var isPinching by remember { mutableStateOf(false) }
    var showZoomBadge by remember { mutableStateOf(false) }
    var currentPageCanSwipe by remember { mutableStateOf(true) }
    var bgToastLabel by remember { mutableStateOf<String?>(null) }
    var showIstiadhaBanner by remember { mutableStateOf(istiadhaEnabled) }

    LaunchedEffect(istiadhaEnabled) {
        if (istiadhaEnabled && showIstiadhaBanner) {
            delay(4500)
            showIstiadhaBanner = false
        } else if (!istiadhaEnabled) {
            showIstiadhaBanner = false
        }
    }

    LaunchedEffect(readingState.fontSizeSp, isPinching) {
        if (!isPinching) {
            liveFontSizeSp = readingState.fontSizeSp.coerceIn(MIN_MUSHAF_FONT_SP, MAX_MUSHAF_FONT_SP)
        }
    }

    LaunchedEffect(showZoomBadge, isPinching) {
        if (showZoomBadge && !isPinching) {
            delay(1400)
            showZoomBadge = false
        }
    }

    LaunchedEffect(bgToastLabel) {
        if (bgToastLabel != null) {
            delay(1400)
            bgToastLabel = null
        }
    }

    val isZoomedIn = liveFontSizeSp > DEFAULT_MUSHAF_FONT_SP + 0.5f

    val safeBgIdx = readerBgIndex.coerceIn(0, ReaderBgPresets.lastIndex)
    val pagePreset = ReaderBgPresets[safeBgIdx]
    val activeReciter = AvailableReciters.firstOrNull { it.id == selectedReciterId } ?: AvailableReciters.first()

    val pagerState = rememberPagerState(
        initialPage = (state.currentPage - 1).coerceIn(0, 603),
        pageCount = { 604 }
    )

    val latestStatePage by rememberUpdatedState(state.currentPage)

    // Keep pager synchronized when ViewModel changes currentPage (surah pick, search jump, auto-advance)
    LaunchedEffect(state.currentPage) {
        val targetIndex = (state.currentPage - 1).coerceIn(0, 603)
        if (pagerState.currentPage != targetIndex && !pagerState.isScrollInProgress) {
            if (abs(pagerState.currentPage - targetIndex) <= 2) {
                pagerState.animateScrollToPage(targetIndex)
            } else {
                pagerState.scrollToPage(targetIndex)
            }
        }
    }

    // Notify ViewModel when user manually swipes to a new Mushaf page
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage + 1 }
            .distinctUntilChanged()
            .collect { pageNum ->
                if (!pagerState.isScrollInProgress && pageNum != latestStatePage) {
                    onOpenPage(pageNum)
                }
            }
    }

    val currentPageNumber = pagerState.currentPage + 1
    val currentDisplaySurah = state.surah
    val activeAyahNumber = if (!audioState.isTafsirSpeech && audioState.currentAyahNumber != null) {
        audioState.currentAyahNumber
    } else null
    val isCurrentBookmarked = bookmarks.any {
        it.surahNumber == currentDisplaySurah.number &&
            (activeAyahNumber == null || it.ayahNumber == activeAyahNumber)
    }

    Box(modifier = Modifier.fillMaxSize()) {
    if (isMuallimMode) {
        MushafMuallimView(
            pagerState = pagerState,
            currentSurah = currentDisplaySurah,
            currentPageNumber = currentPageNumber,
            activeReciter = activeReciter,
            audioState = audioState,
            fontSizeSp = liveFontSizeSp,
            readerBold = readerBold,
            dimOthers = dimOthers,
            pagePreset = pagePreset,
            useLightPaperDefault = muallimLightPaper,
            isBookmarked = isCurrentBookmarked,
            onZoomStart = {
                isPinching = true
                showZoomBadge = true
            },
            onZoomChange = { nextSize ->
                liveFontSizeSp = nextSize
                showZoomBadge = true
            },
            onZoomEnd = { finalSize ->
                isPinching = false
                liveFontSizeSp = finalSize
                onFontSizeChange(finalSize)
            },
            onLoadPageAyahs = onLoadPageAyahs,
            onToggleBookmark = onToggleBookmark,
            onPlayAyah = { ayah -> onPlayMuallimAyah(ayah, autoAdvance) },
            onAyahLongPress = { ayah -> onAyahSelected(ayah) },
            onTogglePlayPause = {
                if (audioState.isTafsirSpeech || audioState.currentAyahNumber == null || audioState.currentSurahNumber != currentDisplaySurah.number) {
                    scope.launch {
                        val pageItems = onLoadPageAyahs(currentPageNumber)
                        val firstAyah = pageItems.firstOrNull() ?: state.ayahs.firstOrNull()
                        if (firstAyah != null) {
                            onPlayMuallimAyah(firstAyah, autoAdvance)
                        }
                    }
                } else {
                    onToggleAudioPlayPause()
                }
            },
            onOpenSurahSheet = { showSurahSheet = true },
            onOpenReciterSheet = { showReciterSheet = true },
            onOpenPageJumpSheet = { showPageJumpSheet = true },
            onOpenAudioOptionsSheet = { showAudioOptionsSheet = true },
            onOpenSettingsSheet = { showMuallimSettingsSheet = true },
            onCycleRepeat = onCycleRepeat,
            onDownloadSurah = onDownloadCurrentSurah,
            onHomeClick = onBackClick
        )
    } else {
        // === SCREENSHOT 1: FULL-SCREEN FLOWING MUSHAF READING MODE ===
        val frameColor = if (pagePreset.isDark) palette.accentGold.copy(alpha = 0.55f) else palette.accentGold.copy(alpha = 0.72f)
        val bannerTint = if (pagePreset.isDark) pagePreset.text.copy(alpha = 0.88f) else pagePreset.subText
        val markerTint = if (pagePreset.isDark) pagePreset.text.copy(alpha = 0.9f) else pagePreset.subText
        val toolbarBg = if (pagePreset.isDark) palette.sheetSurface.copy(alpha = 0.94f) else pagePreset.card.copy(alpha = 0.96f)
        val toolbarText = if (pagePreset.isDark) Color(0xFFF3EFE6) else pagePreset.text

        var activeScrollToBottom by remember { mutableStateOf<(() -> Unit)?>(null) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pagePreset.bg)
                .pinchZoomFont(
                    currentFontSize = { liveFontSizeSp },
                    onZoomStart = {
                        isPinching = true
                        showZoomBadge = true
                    },
                    onZoomChange = { nextSize ->
                        liveFontSizeSp = nextSize
                        showZoomBadge = true
                    },
                    onZoomEnd = { finalSize ->
                        isPinching = false
                        liveFontSizeSp = finalSize
                        onFontSizeChange(finalSize)
                    }
                )
        ) {
            // Outer thin gold rounded Mushaf frame matching Screenshot 1
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .border(
                        width = 1.dp,
                        color = frameColor,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clip(RoundedCornerShape(18.dp))
            ) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = currentPageCanSwipe,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("mushaf_reading_pager")
                ) { pageIndex ->
                    val pageNum = pageIndex + 1
                    val pageAyahs by produceState<List<AyahItem>?>(initialValue = null, key1 = pageNum) {
                        value = onLoadPageAyahs(pageNum)
                    }

                    val ayahs = pageAyahs
                    if (ayahs == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = palette.accentGold)
                        }
                    } else {
                        val sections = groupPageAyahsIntoSections(ayahs)
                        val toggleInteraction = remember { MutableInteractionSource() }
                        val pageScrollState = rememberScrollState()
                        val atBottom by remember(pageScrollState, isZoomedIn) {
                            derivedStateOf {
                                !isZoomedIn ||
                                    pageScrollState.maxValue <= 8 ||
                                    pageScrollState.value >= pageScrollState.maxValue - 18
                            }
                        }

                        val scrollToBottomAction = remember(pageScrollState, scope) {
                            {
                                scope.launch {
                                    pageScrollState.animateScrollTo(pageScrollState.maxValue)
                                }
                                Unit
                            }
                        }

                        LaunchedEffect(isZoomedIn) {
                            if (!isZoomedIn) {
                                currentPageCanSwipe = true
                            }
                        }

                        LaunchedEffect(pageIndex, pagerState.currentPage, atBottom, isZoomedIn) {
                            if (pageIndex == pagerState.currentPage) {
                                currentPageCanSwipe = if (!isZoomedIn) true else atBottom
                                activeScrollToBottom = scrollToBottomAction
                            }
                        }

                        val canOverflow = pageScrollState.maxValue > 8
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    indication = null,
                                    interactionSource = toggleInteraction
                                ) { showToolbars = !showToolbars },
                            contentAlignment = if (isZoomedIn && canOverflow) Alignment.TopCenter else Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(pageScrollState)
                                    .padding(
                                        start = 14.dp,
                                        end = 14.dp,
                                        top = if (showToolbars) 76.dp else 28.dp,
                                        bottom = if (showToolbars) 96.dp else 38.dp
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = if (isZoomedIn && canOverflow) Arrangement.Top else Arrangement.Center
                            ) {
                                sections.forEachIndexed { secIdx, section ->
                                    if (secIdx > 0) Spacer(modifier = Modifier.height(18.dp))
                                    if (section.showHeader) {
                                        SurahCartoucheBanner(
                                            surahName = section.surah.nameArabic,
                                            frameTint = bannerTint,
                                            textColor = pagePreset.text
                                        )
                                        if (section.surah.number != 1 && section.surah.number != 9) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                                                fontFamily = AmiriQuranFontFamily,
                                                fontWeight = if (readerBold) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = (liveFontSizeSp + 1f).coerceAtMost(38f).sp,
                                                color = pagePreset.text,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }

                                    FlowingQuranParagraph(
                                        ayahs = section.ayahs,
                                        fontSizeSp = liveFontSizeSp,
                                        bold = readerBold,
                                        textColor = pagePreset.text,
                                        markerColor = markerTint,
                                        activeAyahKey = if (
                                            !audioState.isTafsirSpeech && audioState.isPlaying && audioState.currentAyahNumber != null
                                        ) {
                                            audioState.currentSurahNumber to audioState.currentAyahNumber
                                        } else null,
                                        muallimDimOthers = false,
                                        highlightPillColor = palette.accentGold.copy(alpha = 0.22f),
                                        onAyahTap = { tappedAyah -> onAyahSelected(tappedAyah) }
                                    )
                                }
                            }
                        }
                    }
                }

                // === FLOATING TOP PILL TOOLBAR (Screenshot 1) ===
                AnimatedVisibility(
                    visible = showToolbars,
                    enter = fadeIn() + slideInVertically { -it },
                    exit = fadeOut() + slideOutVertically { -it },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = toolbarBg,
                        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.8f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // RTL Start (Right): ≡ اختر السورة
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showSurahSheet = true }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("reader_pick_surah_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.FormatListBulleted,
                                    contentDescription = "اختر السورة",
                                    tint = toolbarText,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "اختر السورة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = toolbarText
                                )
                            }

                            // Center: الصفحة + small outlined pill [١]
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showPageJumpSheet = true }
                                    .padding(horizontal = 6.dp, vertical = 8.dp)
                                    .testTag("reader_page_pill_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "الصفحة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = toolbarText
                                )
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, toolbarText.copy(alpha = 0.45f), RoundedCornerShape(50))
                                        .padding(horizontal = 16.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ArabicUtils.toArabicDigits(currentPageNumber),
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = toolbarText
                                    )
                                }
                            }

                            // RTL End (Left): ⌂ الرئيسية
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onBackClick)
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("reader_home_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Home,
                                    contentDescription = "الرئيسية",
                                    tint = toolbarText,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "الرئيسية",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = toolbarText
                                )
                            }
                        }
                    }
                }

                // Re-open toolbars button when hidden
                AnimatedVisibility(
                    visible = !showToolbars,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = toolbarBg,
                        border = BorderStroke(1.dp, frameColor),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showToolbars = true }
                            .testTag("reader_show_toolbar_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = "إظهار الأدوات",
                                tint = toolbarText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Live zoom percentage badge while pinching
                AnimatedVisibility(
                    visible = showZoomBadge,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("reader_zoom_badge")
                ) {
                    val pct = ((liveFontSizeSp / DEFAULT_MUSHAF_FONT_SP) * 100f).roundToInt()
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = toolbarBg,
                        border = BorderStroke(1.dp, frameColor),
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = "${ArabicUtils.toArabicDigits(pct)}٪",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = palette.accentGold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                }

                // Transient background preset name pill when cycling colors
                AnimatedVisibility(
                    visible = bgToastLabel != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (showToolbars) 68.dp else 18.dp)
                        .testTag("reader_bg_toast_pill")
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = toolbarBg,
                        border = BorderStroke(1.dp, frameColor),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = bgToastLabel.orEmpty(),
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = toolbarText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                // Bottom-of-page swipe lock notice when zoomed in and not yet scrolled to the bottom
                AnimatedVisibility(
                    visible = isZoomedIn && !currentPageCanSwipe,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (showToolbars) 72.dp else 18.dp, start = 20.dp, end = 20.dp)
                        .testTag("reader_scroll_to_flip_hint")
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = toolbarBg,
                        border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.65f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { activeScrollToBottom?.invoke() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "الانتقال لأسفل الصفحة",
                                tint = palette.accentGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "اكمل قراءة الصفحة لأسفل لتقليبها",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = toolbarText
                            )
                        }
                    }
                }

                // === FLOATING BOTTOM PILL TOOLBAR (Screenshot 1) ===
                AnimatedVisibility(
                    visible = showToolbars,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = toolbarBg,
                        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.8f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(
                                onClick = {
                                    val next = (liveFontSizeSp + 2f).coerceAtMost(MAX_MUSHAF_FONT_SP)
                                    liveFontSizeSp = next
                                    showZoomBadge = true
                                    onFontSizeChange(next)
                                },
                                modifier = Modifier.testTag("reader_font_plus")
                            ) {
                                Text("A", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = toolbarText)
                            }
                            IconButton(
                                onClick = {
                                    liveFontSizeSp = DEFAULT_MUSHAF_FONT_SP
                                    showZoomBadge = true
                                    onFontSizeChange(DEFAULT_MUSHAF_FONT_SP)
                                },
                                modifier = Modifier.testTag("reader_font_reset")
                            ) {
                                Text("⊘", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = toolbarText.copy(alpha = 0.8f))
                            }
                            IconButton(
                                onClick = {
                                    val next = (liveFontSizeSp - 2f).coerceAtLeast(MIN_MUSHAF_FONT_SP)
                                    liveFontSizeSp = next
                                    showZoomBadge = true
                                    onFontSizeChange(next)
                                },
                                modifier = Modifier.testTag("reader_font_minus")
                            ) {
                                Text("a", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = toolbarText.copy(alpha = 0.65f))
                            }

                            // 4-quadrant swatch: tap cycles 16 colors, long-press opens 16-color grid
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .combinedClickable(
                                        onClick = {
                                            val nextIdx = (safeBgIdx + 1) % ReaderBgPresets.size
                                            muallimLightPaper = !ReaderBgPresets[nextIdx].isDark
                                            onSelectReaderBg(nextIdx)
                                            bgToastLabel = "${ReaderBgPresets[nextIdx].nameArabic} (${ArabicUtils.toArabicDigits(nextIdx + 1)}/${ArabicUtils.toArabicDigits(ReaderBgPresets.size)})"
                                        },
                                        onLongClick = { showBgSheet = true }
                                    )
                                    .testTag("reader_bg_swatch"),
                                contentAlignment = Alignment.Center
                            ) {
                                FourQuadrantSwatch(modifier = Modifier.size(24.dp))
                            }

                            IconButton(
                                onClick = onToggleReaderBold,
                                modifier = Modifier.testTag("reader_bold_toggle")
                            ) {
                                Icon(
                                    Icons.Rounded.FormatBold,
                                    contentDescription = "خط عريض",
                                    tint = if (readerBold) palette.accentGold else toolbarText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    onToggleNightMode()
                                    val nextIdx = if (pagePreset.isDark) 1 else 0
                                    onSelectReaderBg(nextIdx)
                                },
                                modifier = Modifier.testTag("reader_night_mode_button")
                            ) {
                                Icon(
                                    if (pagePreset.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = "الوضع الليلي",
                                    tint = toolbarText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Switch to Mushaf Mu'allim (Teacher/Audio-Synced Mode - Screenshot 2)
                            IconButton(
                                onClick = { isMuallimMode = true },
                                modifier = Modifier.testTag("reader_switch_muallim_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Headphones,
                                    contentDescription = "المصحف المعلم",
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = { showToolbars = false },
                                modifier = Modifier.testTag("reader_hide_toolbar")
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "إخفاء الشريط",
                                    tint = toolbarText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // === ISTI'ADHA REMINDER NOTIFICATION PILL (matches user screenshot) ===
    AnimatedVisibility(
        visible = showIstiadhaBanner,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(top = 8.dp, start = 18.dp, end = 18.dp)
            .testTag("reader_istiadha_banner")
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF143C32),
            border = BorderStroke(1.dp, Color(0xFFD6B96E).copy(alpha = 0.55f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .clip(RoundedCornerShape(28.dp))
                .clickable { showIstiadhaBanner = false }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "فَإِذَا قَرَأْتَ الْقُرْءَانَ فَاسْتَعِذْ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ",
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    color = Color(0xFFFBF8F0),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "[سورة ${currentDisplaySurah.nameArabic}]",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = Color(0xFFE7D39C),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    } // end root Box

    // === SHARED SHEETS ===
    if (showBgSheet) {
        ReaderBackgroundSheet(
            selectedIndex = safeBgIdx,
            onSelect = { idx ->
                muallimLightPaper = !ReaderBgPresets[idx].isDark
                onSelectReaderBg(idx)
            },
            onDismiss = { showBgSheet = false }
        )
    }

    if (showSurahSheet) {
        ReaderSurahPickerSheet(
            currentSurahNumber = currentDisplaySurah.number,
            onSelectSurah = { sNum ->
                onOpenSurah(sNum)
                scope.launch {
                    val targetPage = (SurahCatalog.byNumber(sNum).startPage - 1).coerceIn(0, 603)
                    if (abs(pagerState.currentPage - targetPage) <= 2) {
                        pagerState.animateScrollToPage(targetPage)
                    } else {
                        pagerState.scrollToPage(targetPage)
                    }
                }
            },
            onDismiss = { showSurahSheet = false }
        )
    }

    if (showReciterSheet) {
        ReaderReciterPickerSheet(
            activeReciter = activeReciter,
            onSelectReciter = { reciterId ->
                onSelectReciter(reciterId)
                // If actively reciting in Mu'allim mode, seamlessly re-play current ayah with the new reciter
                val activeNum = audioState.currentAyahNumber
                if (isMuallimMode && activeNum != null && !audioState.isTafsirSpeech) {
                    scope.launch {
                        val pageItems = onLoadPageAyahs(currentPageNumber)
                        val ayah = pageItems.firstOrNull {
                            it.surahNumber == audioState.currentSurahNumber && it.numberInSurah == activeNum
                        }
                        if (ayah != null) onPlayMuallimAyah(ayah, autoAdvance)
                    }
                }
            },
            onDismiss = { showReciterSheet = false }
        )
    }

    if (showPageJumpSheet) {
        ReaderPageJumpSheet(
            currentPage = currentPageNumber,
            onJumpToPage = { page ->
                onOpenPage(page)
                scope.launch {
                    val targetPage = (page - 1).coerceIn(0, 603)
                    if (abs(pagerState.currentPage - targetPage) <= 2) {
                        pagerState.animateScrollToPage(targetPage)
                    } else {
                        pagerState.scrollToPage(targetPage)
                    }
                }
            },
            onDismiss = { showPageJumpSheet = false }
        )
    }

    if (showAudioOptionsSheet) {
        MuallimAudioOptionsSheet(
            playbackSpeed = audioState.playbackSpeed,
            repeatCount = audioState.repeatCount,
            onSelectSpeed = onSetPlaybackSpeed,
            onSelectRepeat = onSetRepeatCount,
            onOpenTafsir = {
                scope.launch {
                    val pageItems = onLoadPageAyahs(currentPageNumber)
                    val target = pageItems.firstOrNull { it.numberInSurah == audioState.currentAyahNumber }
                        ?: pageItems.firstOrNull()
                    if (target != null) onAyahSelected(target)
                }
            },
            onSwitchToReadingMode = {
                onStopAudio()
                isMuallimMode = false
            },
            onDismiss = { showAudioOptionsSheet = false }
        )
    }

    if (showMuallimSettingsSheet) {
        MuallimSettingsSheet(
            fontSizeSp = readingState.fontSizeSp,
            readerBold = readerBold,
            dimOthers = dimOthers,
            autoAdvance = autoAdvance,
            isDarkPage = !muallimLightPaper && pagePreset.isDark,
            onFontSizeChange = onFontSizeChange,
            onToggleBold = onToggleReaderBold,
            onToggleDimOthers = { dimOthers = !dimOthers },
            onToggleAutoAdvance = { autoAdvance = !autoAdvance },
            onToggleNightPage = {
                if (muallimLightPaper) {
                    muallimLightPaper = false
                    if (!pagePreset.isDark) onSelectReaderBg(0)
                } else {
                    muallimLightPaper = true
                }
            },
            onOpenBgSheet = { showBgSheet = true },
            onSwitchToReadingMode = { isMuallimMode = false },
            onDismiss = { showMuallimSettingsSheet = false }
        )
    }

    val selectedAyah = state.selectedAyahForTafsir
    if (selectedAyah != null) {
        val isFav = favorites.any { it.globalNumber == selectedAyah.globalNumber }
        val isBookmarkedAyah = bookmarks.any {
            it.surahNumber == selectedAyah.surahNumber && it.ayahNumber == selectedAyah.numberInSurah
        }
        val ayahSurahName = SurahCatalog.byNumber(selectedAyah.surahNumber).nameArabic
        ReaderTafsirSheet(
            ayah = selectedAyah,
            surahName = ayahSurahName,
            selectedTafsirEditionId = state.selectedTafsirEditionId,
            isFavorite = isFav,
            isBookmarked = isBookmarkedAyah,
            onDismiss = { onAyahSelected(null) },
            onSwitchTafsirEdition = onSwitchTafsirEdition,
            onPlayAyahInMuallim = { ayah ->
                isMuallimMode = true
                onPlayMuallimAyah(ayah, autoAdvance)
            },
            onSpeakTafsir = onSpeakTafsir,
            onToggleFavorite = onToggleFavorite,
            onToggleBookmark = { ayah -> onToggleBookmark(ayah.surahNumber, ayah.numberInSurah, ayah.page) }
        )
    }
}
