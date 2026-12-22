package com.example.ui.screens.reader

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AyahItem
import com.example.data.model.ReciterInfo
import com.example.data.model.SurahInfo
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.AudioPlaybackState

@Composable
fun MushafMuallimView(
    pagerState: PagerState,
    currentSurah: SurahInfo,
    currentPageNumber: Int,
    activeReciter: ReciterInfo,
    audioState: AudioPlaybackState,
    fontSizeSp: Float,
    readerBold: Boolean,
    dimOthers: Boolean,
    pagePreset: ReaderBgPreset,
    useLightPaperDefault: Boolean,
    isBookmarked: Boolean,
    onZoomStart: () -> Unit = {},
    onZoomChange: (Float) -> Unit = {},
    onZoomEnd: (Float) -> Unit = {},
    onLoadPageAyahs: suspend (Int) -> List<AyahItem>,
    onToggleBookmark: (surahNumber: Int, ayahNumber: Int, page: Int) -> Unit,
    onPlayAyah: (AyahItem) -> Unit,
    onAyahLongPress: (AyahItem) -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenSurahSheet: () -> Unit,
    onOpenReciterSheet: () -> Unit,
    onOpenPageJumpSheet: () -> Unit,
    onOpenAudioOptionsSheet: () -> Unit,
    onOpenSettingsSheet: () -> Unit,
    onCycleRepeat: () -> Unit,
    onDownloadSurah: (onDone: (Boolean) -> Unit) -> Unit,
    onHomeClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current

    // Dark rich dock honoring the active theme (deep navy in classic Navy theme, matching Screenshot 2)
    val dockColor = if (palette.isDark) palette.bgBottom else Color(0xFF101C2E)
    val dockAccent = if (palette.isDark) palette.accentGold else Color(0xFFD8BE78)
    val dockPillBg = if (palette.isDark) palette.cardFill.copy(alpha = 0.72f) else Color(0xFF1A2A42)
    val dockPillBorder = dockAccent.copy(alpha = 0.42f)

    // Crisp white/ivory page in light mode (Screenshot 2) or user's dark preset in night mode
    val pageBg = if (useLightPaperDefault) Color(0xFFFDFCFA) else pagePreset.bg
    val pageInk = if (useLightPaperDefault) Color(0xFF14181F) else pagePreset.text
    val pageGold = if (useLightPaperDefault) Color(0xFF936D23) else palette.accentGold
    val pageFrameTint = if (useLightPaperDefault) Color(0xFF966E1E) else pagePreset.subText
    val pageHighlightPill = if (useLightPaperDefault) Color(0xFFF6ECCE) else palette.accentGold.copy(alpha = 0.24f)

    val currentJuz = QuranPageMeta.juzForPage(currentPageNumber)
    val currentHizb = QuranPageMeta.hizbForPage(currentPageNumber, currentJuz)
    val isZoomedIn = fontSizeSp > DEFAULT_MUSHAF_FONT_SP + 0.5f
    var currentPageCanSwipe by remember { mutableStateOf(true) }

    val activeAyahKey: Pair<Int, Int>? = if (!audioState.isTafsirSpeech && audioState.currentAyahNumber != null) {
        audioState.currentSurahNumber to audioState.currentAyahNumber
    } else null

    val statusText = when {
        audioState.errorMessage != null -> audioState.errorMessage
        !audioState.isTafsirSpeech && audioState.currentAyahNumber != null -> {
            val ayahArabic = ArabicUtils.toArabicDigits(audioState.currentAyahNumber)
            val repIdx = ArabicUtils.toArabicDigits(audioState.currentRepeatIndex.coerceIn(1, audioState.repeatCount))
            val repTotal = ArabicUtils.toArabicDigits(audioState.repeatCount)
            "الآية $ayahArabic — التكرار $repIdx من $repTotal"
        }
        audioState.isDownloading -> "جاري تحميل السورة للاستماع دون إنترنت..."
        else -> "اضغط على أي آية أو زر التشغيل للبدء"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(dockColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // === TOP MUSHAF PAGE CARD (rounded bottom corners + crisp gold border) ===
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(pageBg, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .border(
                        width = 1.4.dp,
                        color = pageGold.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .statusBarsPadding()
                    .pinchZoomFont(
                        currentFontSize = { fontSizeSp },
                        onZoomStart = onZoomStart,
                        onZoomChange = onZoomChange,
                        onZoomEnd = onZoomEnd
                    )
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Page top header: Juz (start/right) | Surah Name (center) | Bookmark Ribbon (end/left)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "الجزء ${ArabicUtils.toArabicDigits(currentJuz)}",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = pageInk
                        )

                        Text(
                            text = currentSurah.nameArabic,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = pageInk,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenSurahSheet)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )

                        IconButton(
                            onClick = {
                                val targetAyah = activeAyahKey?.second ?: 1
                                onToggleBookmark(currentSurah.number, targetAyah, currentPageNumber)
                            },
                            modifier = Modifier.testTag("muallim_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) "إزالة العلامة" else "حفظ علامة",
                                tint = pageGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Swipeable Mushaf pages with active-ayah highlight & dimming
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = currentPageCanSwipe,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("muallim_pager")
                    ) { pageIndex ->
                        val pageNum = pageIndex + 1
                        val pageAyahs by produceState<List<AyahItem>?>(initialValue = null, key1 = pageNum) {
                            value = onLoadPageAyahs(pageNum)
                        }

                        val ayahs = pageAyahs
                        if (ayahs == null) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = pageGold, strokeWidth = 2.dp)
                            }
                        } else {
                            val sections = groupPageAyahsIntoSections(ayahs)
                            val pageScrollState = rememberScrollState()
                            val atBottom by remember(pageScrollState, isZoomedIn) {
                                derivedStateOf {
                                    !isZoomedIn ||
                                        pageScrollState.maxValue <= 8 ||
                                        pageScrollState.value >= pageScrollState.maxValue - 18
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
                                }
                            }
                            val canOverflow = pageScrollState.maxValue > 8
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(pageScrollState)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = if (isZoomedIn && canOverflow) Arrangement.Top else Arrangement.Center
                            ) {
                                sections.forEachIndexed { secIdx, section ->
                                    if (secIdx > 0) Spacer(modifier = Modifier.height(14.dp))
                                    if (section.showHeader) {
                                        SurahCartoucheBanner(
                                            surahName = section.surah.nameArabic,
                                            frameTint = pageFrameTint,
                                            textColor = pageInk,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        if (section.surah.number != 1 && section.surah.number != 9) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ",
                                                fontFamily = AmiriQuranFontFamily,
                                                fontWeight = if (readerBold) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = (fontSizeSp + 1f).coerceAtMost(28f).sp,
                                                color = pageInk,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }

                                    FlowingQuranParagraph(
                                        ayahs = section.ayahs,
                                        fontSizeSp = fontSizeSp,
                                        bold = readerBold,
                                        textColor = pageInk,
                                        markerColor = pageGold,
                                        activeAyahKey = activeAyahKey,
                                        muallimDimOthers = dimOthers,
                                        highlightPillColor = pageHighlightPill,
                                        onAyahTap = onPlayAyah,
                                        onAyahLongPress = onAyahLongPress
                                    )
                                }
                                Spacer(modifier = Modifier.height(28.dp))
                            }
                        }
                    }

                    // Bottom corners inside page: Hizb (right) | Page Number (left)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الحزب ${ArabicUtils.toArabicDigits(currentHizb)}",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = pageInk
                        )

                        Spacer(modifier = Modifier.width(80.dp))

                        Text(
                            text = ArabicUtils.toArabicDigits(currentPageNumber),
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = pageInk,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenPageJumpSheet)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .testTag("muallim_page_number")
                        )
                    }
                }
            }

            // === BOTTOM DARK DOCK (Overlapping Button + Flanking Pills + 5 Utility Icons + Status Text) ===
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(dockColor)
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Flanking Pills row: Surah (right) | space for overlapping button | Reciter (left)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DockPickerPill(
                            label = currentSurah.nameArabic,
                            bg = dockPillBg,
                            border = dockPillBorder,
                            accent = dockAccent,
                            onClick = onOpenSurahSheet,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("muallim_surah_pill")
                        )
                        Spacer(modifier = Modifier.width(92.dp))
                        DockPickerPill(
                            label = activeReciter.shortDisplayName(),
                            bg = dockPillBg,
                            border = dockPillBorder,
                            accent = dockAccent,
                            onClick = onOpenReciterSheet,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("muallim_reciter_pill")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 5-icon utility bar (RTL right -> left): Equalizer | Wi-Fi/Offline | Repeat Badge | Gear | Home
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        IconButton(
                            onClick = onOpenAudioOptionsSheet,
                            modifier = Modifier.testTag("muallim_audio_options_button")
                        ) {
                            EqualizerBarsIcon(color = dockAccent, modifier = Modifier.size(24.dp))
                        }

                        IconButton(
                            onClick = {
                                onDownloadSurah { ok ->
                                    Toast.makeText(
                                        context,
                                        if (ok) "تم تحميل سورة ${currentSurah.nameArabic} للاستماع دون إنترنت"
                                        else "تعذر التحميل الآن، تحقق من الاتصال",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            enabled = !audioState.isDownloading,
                            modifier = Modifier.testTag("muallim_offline_download_button")
                        ) {
                            when {
                                audioState.isDownloading -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = dockAccent,
                                        strokeWidth = 2.dp
                                    )
                                }
                                audioState.isCurrentCached -> {
                                    Icon(
                                        Icons.Rounded.CloudDone,
                                        contentDescription = "محفوظة محليًا",
                                        tint = dockAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                else -> {
                                    Icon(
                                        Icons.Rounded.Wifi,
                                        contentDescription = "تحميل للاستماع دون إنترنت",
                                        tint = dockAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        // Outlined rounded-square repeat badge "٢×"
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.4.dp, dockAccent, RoundedCornerShape(12.dp))
                                .clickable(onClick = onCycleRepeat)
                                .testTag("muallim_repeat_badge"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${ArabicUtils.toArabicDigits(audioState.repeatCount)}×",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = dockAccent
                            )
                        }

                        IconButton(
                            onClick = onOpenSettingsSheet,
                            modifier = Modifier.testTag("muallim_settings_button")
                        ) {
                            Icon(
                                Icons.Rounded.Settings,
                                contentDescription = "الإعدادات",
                                tint = dockAccent,
                                modifier = Modifier.size(25.dp)
                            )
                        }

                        IconButton(
                            onClick = onHomeClick,
                            modifier = Modifier.testTag("muallim_home_button")
                        ) {
                            Icon(
                                Icons.Rounded.Home,
                                contentDescription = "الرئيسية",
                                tint = dockAccent,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Bottom tiny gold status line: "الآية ٣ — التكرار ١ من ٢"
                    Text(
                        text = statusText,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (audioState.errorMessage != null) palette.errorColor else dockAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("muallim_status_text")
                    )
                }

                // === OVERLAPPING BIG CIRCULAR GOLD PLAY / PAUSE / BUFFER BUTTON ===
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-38).dp)
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(dockColor)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(dockAccent)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("muallim_main_play_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (audioState.isLoading) {
                        BufferingArcSpinner(
                            color = dockColor,
                            modifier = Modifier.size(34.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (audioState.isPlaying && !audioState.isTafsirSpeech) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                            tint = dockColor,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockPickerPill(
    label: String,
    bg: Color,
    border: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EqualizerBarsIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barW = size.width * 0.2f
        val gap = size.width * 0.14f
        val totalW = barW * 3 + gap * 2
        val startX = (size.width - totalW) / 2f
        val heights = listOf(0.55f, 0.92f, 0.42f)
        heights.forEachIndexed { idx, frac ->
            val h = size.height * frac
            drawRoundRect(
                color = color,
                topLeft = Offset(startX + idx * (barW + gap), size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

@Composable
private fun BufferingArcSpinner(
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "muallim_buffer_spin")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing)
        ),
        label = "muallim_buffer_angle"
    )
    Canvas(modifier = modifier) {
        drawArc(
            color = color,
            startAngle = angle - 90f,
            sweepAngle = 250f,
            useCenter = false,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
