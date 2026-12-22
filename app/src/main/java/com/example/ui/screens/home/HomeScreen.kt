package com.example.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.local.ReadingStateEntity
import com.example.navigation.AppRoutes
import com.example.ui.screens.settings.ResumeReadingDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.ManualReadingSave
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

private data class HexItemSpec(
    val id: String,
    val title: String,
    val route: String,
    val testTag: String,
    val subtitle: String? = null,
    val icon: ImageVector? = null,
    val customIcon: (@Composable (Color, Modifier) -> Unit)? = null,
    val largeIcon: Boolean = false,
    val highlighted: Boolean = false
)

private fun applySavedOrder(
    defaults: List<HexItemSpec>,
    savedIds: List<String>?
): List<HexItemSpec> {
    if (savedIds.isNullOrEmpty()) return defaults
    val byId = defaults.associateBy { it.id }
    return buildList(defaults.size) {
        savedIds.forEach { id ->
            val item = byId[id]
            if (item != null && none { it.id == id }) add(item)
        }
        defaults.forEach { item ->
            if (none { it.id == item.id }) add(item)
        }
    }
}

@Composable
fun HomeScreen(
    readingState: ReadingStateEntity,
    hijriDayOffset: Int = 0,
    selectedCountryName: String? = null,
    manualReadingSave: ManualReadingSave? = null,
    homeTileOrders: Map<Int, List<String>> = emptyMap(),
    onSwapHomeTiles: (page: Int, fromIndex: Int, toIndex: Int, defaultIds: List<String>) -> Unit = { _, _, _, _ -> },
    onResetHomeTileOrders: () -> Unit = {},
    onNavigate: (String) -> Unit,
    onStartReading: () -> Unit,
    onContinueReading: () -> Unit,
    onContinueFromTarget: (surahNumber: Int, ayahNumber: Int) -> Unit = { _, _ -> onContinueReading() },
    @Suppress("UNUSED_PARAMETER") onVoiceSearchClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var clockNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                clockNowMs = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(selectedCountryName, clockNowMs) {
        val waitMs = ArabicUtils.millisUntilNextDayInCountry(selectedCountryName, clockNowMs)
        delay(waitMs)
        clockNowMs = System.currentTimeMillis()
    }

    val hijriDetails = remember(hijriDayOffset, selectedCountryName, clockNowMs) {
        ArabicUtils.getCurrentHijriDateDetails(hijriDayOffset, selectedCountryName, clockNowMs)
    }
    val hijriDate = hijriDetails.formattedDate
    val dailyDua = remember(hijriDetails) {
        ArabicUtils.getDailyFooterDua(hijriDetails)
    }

    var showResumeDialog by remember { mutableStateOf(false) }
    var isDraggingAnyTile by remember { mutableStateOf(false) }
    var isFlippingBook by remember { mutableStateOf(false) }
    var pendingBookOpenAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val hasAutoSave = readingState.lastSurahNumber > 1 ||
        readingState.lastAyahNumber > 1 ||
        readingState.lastPage > 1
    val hasSavedReading = manualReadingSave != null || hasAutoSave
    val hasCustomOrder = homeTileOrders.isNotEmpty()

    val khatmaSubtitle = remember(readingState.khatmaStartPage, readingState.khatmaEndPage) {
        "ص ${ArabicUtils.toArabicDigits(readingState.khatmaStartPage)} - ${ArabicUtils.toArabicDigits(readingState.khatmaEndPage)}"
    }

    val appNameAr = stringResource(R.string.app_name)
    val appNameEn = stringResource(R.string.app_name_en)
    val titleColor = if (palette.isDark) palette.accentGoldBright else palette.textPrimary
    val titleSubColor = if (palette.isDark) palette.accentGold else palette.textSecondary
    val titleShadow = Shadow(
        color = if (palette.isDark) Color.Black.copy(alpha = 0.55f) else Color.Transparent,
        offset = Offset(0f, 2f),
        blurRadius = 6f
    )

    IslamicThemedBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minScreenHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minScreenHeight)
                    .verticalScroll(rememberScrollState(), enabled = !isDraggingAnyTile),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // === TOP SECTION: Pointed Islamic Arch + Bell/Logo/Gear + Mosque + Open Mushaf ===
                Box(modifier = Modifier.fillMaxWidth()) {
                    TopIslamicArchHeaderFrame(modifier = Modifier.align(Alignment.TopCenter))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { onNavigate(AppRoutes.NOTIFICATIONS) },
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .testTag("home_notifications_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = stringResource(R.string.action_notifications),
                                        tint = if (palette.isDark) palette.accentGoldBright else palette.accentGold,
                                        modifier = Modifier.size(27.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = appNameAr,
                                        style = TextStyle(
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 31.sp,
                                            lineHeight = 32.sp,
                                            color = titleColor,
                                            shadow = titleShadow,
                                            textAlign = TextAlign.Center
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = appNameEn,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 3.2.sp,
                                        lineHeight = 13.sp,
                                        color = titleSubColor,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }

                                IconButton(
                                    onClick = { onNavigate(AppRoutes.SETTINGS) },
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .testTag("home_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = stringResource(R.string.action_settings),
                                        tint = if (palette.isDark) palette.accentGoldBright else palette.accentGold,
                                        modifier = Modifier.size(27.dp)
                                    )
                                }
                            }
                        }

                        OpenMushafHero(
                            isFlipping = isFlippingBook,
                            onFlipFinished = {
                                val action = pendingBookOpenAction
                                pendingBookOpenAction = null
                                isFlippingBook = false
                                action?.invoke()
                            },
                            onStartReadingClick = {
                                if (hasSavedReading) {
                                    showResumeDialog = true
                                } else {
                                    pendingBookOpenAction = onStartReading
                                    isFlippingBook = true
                                }
                            },
                            onDedicationClick = { onNavigate(AppRoutes.DEDICATION) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // === MIDDLE SECTION: 3-page swipeable & drag-reorderable Honeycomb Grid ===
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = !isDraggingAnyTile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(366.dp)
                        .testTag("home_honeycomb_pager")
                ) { page ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        when (page) {
                            0 -> {
                                val defaults = remember(khatmaSubtitle) { buildPrimaryTiles(khatmaSubtitle) }
                                val defaultIds = remember(defaults) { defaults.map { it.id } }
                                val ordered = remember(defaults, homeTileOrders[0]) {
                                    applySavedOrder(defaults, homeTileOrders[0])
                                }
                                ReorderableHoneycombLayout(
                                    pageIndex = 0,
                                    tiles = ordered,
                                    slotCoords = SEVEN_TILE_SLOTS,
                                    onDragActiveChange = { isDraggingAnyTile = it },
                                    onSwapTiles = { from, to ->
                                        onSwapHomeTiles(0, from, to, defaultIds)
                                    },
                                    onTileClick = { item ->
                                        when (item.route) {
                                            "continue_reading" -> onContinueReading()
                                            "open_quran" -> onStartReading()
                                            else -> onNavigate(item.route)
                                        }
                                    }
                                )
                            }
                            1 -> {
                                val defaults = remember { buildSecondaryTiles() }
                                val defaultIds = remember(defaults) { defaults.map { it.id } }
                                val ordered = remember(defaults, homeTileOrders[1]) {
                                    applySavedOrder(defaults, homeTileOrders[1])
                                }
                                ReorderableHoneycombLayout(
                                    pageIndex = 1,
                                    tiles = ordered,
                                    slotCoords = SEVEN_TILE_SLOTS,
                                    onDragActiveChange = { isDraggingAnyTile = it },
                                    onSwapTiles = { from, to ->
                                        onSwapHomeTiles(1, from, to, defaultIds)
                                    },
                                    onTileClick = { item -> onNavigate(item.route) }
                                )
                            }
                            else -> {
                                val defaults = remember { buildTertiaryTiles() }
                                val defaultIds = remember(defaults) { defaults.map { it.id } }
                                val ordered = remember(defaults, homeTileOrders[2]) {
                                    applySavedOrder(defaults, homeTileOrders[2])
                                }
                                ReorderableHoneycombLayout(
                                    pageIndex = 2,
                                    tiles = ordered,
                                    slotCoords = FIVE_TILE_SLOTS,
                                    onDragActiveChange = { isDraggingAnyTile = it },
                                    onSwapTiles = { from, to ->
                                        onSwapHomeTiles(2, from, to, defaultIds)
                                    },
                                    onTileClick = { item -> onNavigate(item.route) }
                                )
                            }
                        }
                    }
                }

                // === BOTTOM SECTION: Drag Hint / Reset Chip + Pagination Dots + Mosque Footer ===
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = isDraggingAnyTile,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.cardFillElevated,
                            border = BorderStroke(1.dp, palette.accentGoldBright.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .padding(bottom = 2.dp)
                                .testTag("home_drag_hint_pill")
                        ) {
                            Text(
                                text = "اسحب الزر وأفلته فوق موضع آخر للتبديل",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = palette.accentGoldBright,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // 3 Pagination Dots (RTL order: rightmost dot = page 0)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val visualOrder = listOf(2, 1, 0)
                                visualOrder.forEach { targetPage ->
                                    val isActive = pagerState.currentPage == targetPage
                                    val dotColor by animateColorAsState(
                                        targetValue = if (isActive) palette.accentGoldBright else palette.textSecondary.copy(alpha = 0.45f),
                                        label = "dot_color"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(width = 28.dp, height = 48.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                scope.launch { pagerState.animateScrollToPage(targetPage) }
                                            }
                                            .testTag("home_dot_$targetPage"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (isActive) 10.dp else 8.5.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                }
                            }
                        }

                        if (hasCustomOrder && !isDraggingAnyTile) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.cardFill.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onResetHomeTileOrders)
                                    .testTag("home_reset_order_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = "إعادة الترتيب الافتراضي",
                                        tint = if (palette.isDark) palette.accentGoldBright else palette.accentGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "الترتيب الافتراضي",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        color = if (palette.isDark) palette.accentGoldBright else palette.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Bottom mosque skyline rising delicately above the curved golden arch footer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                    ) {
                        MosqueSkylineSilhouette(
                            withCentralGlow = false,
                            silhouetteAlpha = 0.40f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .align(Alignment.TopCenter)
                        )

                        BottomFooterArchLayer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .align(Alignment.BottomCenter)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 12.dp, top = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dailyDua,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                lineHeight = 23.sp,
                                color = if (palette.isDark) palette.accentGoldBright else palette.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                modifier = Modifier
                                    .padding(horizontal = 24.dp)
                                    .testTag("home_daily_dua_text")
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 36.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(1.dp)
                                        .background(palette.accentGold.copy(alpha = 0.55f))
                                )
                                Text(
                                    text = hijriDate,
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = if (palette.isDark) palette.textPrimary else palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp)
                                        .testTag("home_hijri_date_text")
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(1.dp)
                                        .background(palette.accentGold.copy(alpha = 0.55f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResumeDialog) {
        val isManual = manualReadingSave != null
        val targetSurah = manualReadingSave?.surahNumber ?: readingState.lastSurahNumber.coerceIn(1, 114)
        val targetAyah = manualReadingSave?.ayahNumber ?: readingState.lastAyahNumber.coerceAtLeast(1)
        val targetName = manualReadingSave?.surahName ?: readingState.lastSurahName
        val targetPage = manualReadingSave?.page ?: readingState.lastPage
        val targetTime = manualReadingSave?.savedAtMs ?: readingState.updatedAt

        ResumeReadingDialog(
            surahName = targetName,
            pageNumber = targetPage,
            savedAtMs = targetTime,
            isManualSave = isManual,
            onStartFresh = {
                showResumeDialog = false
                pendingBookOpenAction = onStartReading
                isFlippingBook = true
            },
            onContinueReading = {
                showResumeDialog = false
                pendingBookOpenAction = { onContinueFromTarget(targetSurah, targetAyah) }
                isFlippingBook = true
            },
            onDismiss = { showResumeDialog = false }
        )
    }
}

/** Normalized slot coordinate in units of (colOffsetX, halfRowY). */
private data class HexSlotCoord(val colUnits: Float, val halfRowUnits: Float)

private val SEVEN_TILE_SLOTS = listOf(
    HexSlotCoord(0f, -2f),  // centerTop
    HexSlotCoord(0f, 0f),   // centerMid
    HexSlotCoord(0f, 2f),   // centerBottom
    HexSlotCoord(1f, -1f),  // rightTop
    HexSlotCoord(1f, 1f),   // rightBottom
    HexSlotCoord(-1f, -1f), // leftTop
    HexSlotCoord(-1f, 1f)   // leftBottom
)

private val FIVE_TILE_SLOTS = listOf(
    HexSlotCoord(0f, 0f),   // centerMid
    HexSlotCoord(1f, -1f),  // rightTop
    HexSlotCoord(1f, 1f),   // rightBottom
    HexSlotCoord(-1f, -1f), // leftTop
    HexSlotCoord(-1f, 1f)   // leftBottom
)

@Composable
private fun ReorderableHoneycombLayout(
    pageIndex: Int,
    tiles: List<HexItemSpec>,
    slotCoords: List<HexSlotCoord>,
    onDragActiveChange: (Boolean) -> Unit,
    onSwapTiles: (fromIndex: Int, toIndex: Int) -> Unit,
    onTileClick: (HexItemSpec) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val latestOnSwap by rememberUpdatedState(onSwapTiles)
    val latestOnDragActive by rememberUpdatedState(onDragActiveChange)

    var draggingSlotIdx by remember(pageIndex) { mutableStateOf<Int?>(null) }
    var hoverSlotIdx by remember(pageIndex) { mutableStateOf<Int?>(null) }
    var dragDelta by remember(pageIndex) { mutableStateOf(Offset.Zero) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            val availableW = maxWidth
            val tileW: Dp = ((availableW - 18.dp) / 3.06f).coerceIn(88.dp, 108.dp)
            val tileH: Dp = tileW * 1.07f
            val gapX = 5.dp
            val gapY = 5.dp
            val colOffsetX = tileW + gapX
            val rowStepY = tileH + gapY
            val halfRowY = rowStepY / 2f

            val colOffsetPx = with(density) { colOffsetX.toPx() }
            val halfRowPx = with(density) { halfRowY.toPx() }
            val maxSnapDistancePx = with(density) { (tileW * 0.78f).toPx() }

            val slotCentersPx = remember(slotCoords, colOffsetPx, halfRowPx) {
                slotCoords.map { Offset(it.colUnits * colOffsetPx, it.halfRowUnits * halfRowPx) }
            }

            Box(
                modifier = Modifier
                    .width(tileW * 3 + gapX * 2)
                    .height(tileH * 3 + gapY * 2),
                contentAlignment = Alignment.Center
            ) {
                tiles.forEachIndexed { slotIdx, item ->
                    val coord = slotCoords.getOrNull(slotIdx) ?: return@forEachIndexed
                    val slotX = colOffsetX * coord.colUnits
                    val slotY = halfRowY * coord.halfRowUnits
                    val isDragging = draggingSlotIdx == slotIdx
                    val isDropTarget = hoverSlotIdx == slotIdx && draggingSlotIdx != null && draggingSlotIdx != slotIdx

                    // Non-moving slot anchor holds the long-press drag listener so gestures never cancel mid-drag
                    Box(
                        modifier = Modifier
                            .offset(x = slotX, y = slotY)
                            .zIndex(if (isDragging) 12f else if (isDropTarget) 4f else 1f)
                            .pointerInput(pageIndex, slotIdx, slotCentersPx) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingSlotIdx = slotIdx
                                        hoverSlotIdx = slotIdx
                                        dragDelta = Offset.Zero
                                        latestOnDragActive(true)
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val nextDelta = dragDelta + dragAmount
                                        dragDelta = nextDelta
                                        val origin = slotCentersPx[slotIdx]
                                        val floatingCenter = origin + nextDelta
                                        var closestIdx = slotIdx
                                        var closestDist = Float.MAX_VALUE
                                        slotCentersPx.forEachIndexed { candidateIdx, center ->
                                            val d = hypot(
                                                (floatingCenter.x - center.x).toDouble(),
                                                (floatingCenter.y - center.y).toDouble()
                                            ).toFloat()
                                            if (d < closestDist) {
                                                closestDist = d
                                                closestIdx = candidateIdx
                                            }
                                        }
                                        val resolvedHover = if (closestDist <= maxSnapDistancePx) closestIdx else slotIdx
                                        if (resolvedHover != hoverSlotIdx) {
                                            hoverSlotIdx = resolvedHover
                                            if (resolvedHover != slotIdx) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        val from = draggingSlotIdx
                                        val to = hoverSlotIdx
                                        draggingSlotIdx = null
                                        hoverSlotIdx = null
                                        dragDelta = Offset.Zero
                                        latestOnDragActive(false)
                                        if (from != null && to != null && from != to) {
                                            latestOnSwap(from, to)
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    },
                                    onDragCancel = {
                                        draggingSlotIdx = null
                                        hoverSlotIdx = null
                                        dragDelta = Offset.Zero
                                        latestOnDragActive(false)
                                    }
                                )
                            }
                    ) {
                        HexagonTile(
                            title = item.title,
                            subtitle = item.subtitle,
                            icon = item.icon,
                            customIcon = item.customIcon,
                            largeIcon = item.largeIcon,
                            highlightedBorder = item.highlighted,
                            isDragging = isDragging,
                            isDropTarget = isDropTarget,
                            testTag = item.testTag,
                            width = tileW,
                            height = tileH,
                            modifier = Modifier.graphicsLayer {
                                if (isDragging) {
                                    translationX = dragDelta.x
                                    translationY = dragDelta.y
                                    shape = PointyHexagonShape
                                    shadowElevation = 18.dp.toPx()
                                    clip = false
                                }
                            },
                            onClick = {
                                if (draggingSlotIdx == null) {
                                    onTileClick(item)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun buildPrimaryTiles(khatmaSubtitle: String): List<HexItemSpec> = listOf(
    HexItemSpec(
        id = "continue_reading",
        title = "متابعة\nالقراءة",
        route = "continue_reading",
        testTag = "tile_continue_reading",
        icon = Icons.Outlined.BookmarkBorder,
        highlighted = true
    ),
    HexItemSpec(
        id = "prayer_times",
        title = "مواقيت\nالصلاة",
        route = AppRoutes.PRAYER_TIMES,
        testTag = "tile_prayer_times",
        icon = Icons.Rounded.Schedule
    ),
    HexItemSpec(
        id = "listen_tafsir",
        title = "الاستماع\nللتفسير",
        route = AppRoutes.TAFSIR_AUDIO,
        testTag = "tile_listen_tafsir",
        icon = Icons.Rounded.VolumeUp
    ),
    HexItemSpec(
        id = "listen_quran",
        title = "الاستماع\nللقرآن",
        route = AppRoutes.AUDIO_QURAN,
        testTag = "tile_listen_quran",
        icon = Icons.Rounded.Headphones
    ),
    HexItemSpec(
        id = "qibla",
        title = "القبلة",
        route = AppRoutes.QIBLA,
        testTag = "tile_qibla",
        icon = Icons.Rounded.Explore,
        largeIcon = true
    ),
    HexItemSpec(
        id = "khatma",
        title = "الختمة",
        subtitle = khatmaSubtitle,
        route = AppRoutes.KHATMA,
        testTag = "tile_khatma",
        icon = Icons.AutoMirrored.Rounded.MenuBook
    ),
    HexItemSpec(
        id = "quran",
        title = "القرآن",
        route = "open_quran",
        testTag = "tile_quran",
        customIcon = { c, m -> OpenBookTileIcon(color = c, modifier = m) },
        largeIcon = true
    )
)

private fun buildSecondaryTiles(): List<HexItemSpec> = listOf(
    HexItemSpec(
        id = "search_quran",
        title = "البحث في\nالقرآن",
        route = AppRoutes.SEARCH,
        testTag = "tile_search_quran",
        icon = Icons.Rounded.Search
    ),
    HexItemSpec(
        id = "duas",
        title = "الأدعية",
        route = AppRoutes.DUAS,
        testTag = "tile_duas",
        customIcon = { c, m -> DuaHandsIcon(color = c, modifier = m) },
        largeIcon = true
    ),
    HexItemSpec(
        id = "share_cards",
        title = "بطاقات\nللمشاركة",
        route = AppRoutes.SHARE_CARDS,
        testTag = "tile_share_cards",
        icon = Icons.Outlined.Smartphone
    ),
    HexItemSpec(
        id = "surahs",
        title = "السور",
        route = AppRoutes.SURAH_LIST,
        testTag = "tile_surahs",
        icon = Icons.AutoMirrored.Rounded.FormatListBulleted
    ),
    HexItemSpec(
        id = "favorites",
        title = "الآيات\nالمفضلة",
        route = AppRoutes.FAVORITES,
        testTag = "tile_favorites",
        icon = Icons.Outlined.FavoriteBorder
    ),
    HexItemSpec(
        id = "adhkar",
        title = "أذكار الصباح\nوالمساء",
        route = AppRoutes.ADHKAR,
        testTag = "tile_adhkar",
        icon = Icons.Rounded.WbSunny
    ),
    HexItemSpec(
        id = "tasbeeh",
        title = "التسابيح",
        route = AppRoutes.TASBEEH,
        testTag = "tile_tasbeeh",
        icon = Icons.Rounded.TouchApp
    )
)

private fun buildTertiaryTiles(): List<HexItemSpec> = listOf(
    HexItemSpec(
        id = "prayer_guide",
        title = "الصلاة",
        route = AppRoutes.PRAYER_GUIDE,
        testTag = "tile_prayer_guide",
        customIcon = { c, m -> PrayerMatIcon(color = c, modifier = m) },
        largeIcon = true
    ),
    HexItemSpec(
        id = "ruqyah",
        title = "الرقية\nالشرعية",
        route = AppRoutes.RUQYAH,
        testTag = "tile_ruqyah",
        customIcon = { c, m -> DuaHandsIcon(color = c, modifier = m) }
    ),
    HexItemSpec(
        id = "hajj_umrah",
        title = "الحج و\nالعمرة",
        route = AppRoutes.HAJJ_UMRAH,
        testTag = "tile_hajj_umrah",
        customIcon = { c, m -> KaabaIcon(color = c, modifier = m) }
    ),
    HexItemSpec(
        id = "names_of_allah",
        title = "أسماء\nالله",
        route = AppRoutes.NAMES_OF_ALLAH,
        testTag = "tile_names_of_allah",
        customIcon = { c, m -> CrescentStarIcon(color = c, modifier = m) }
    ),
    HexItemSpec(
        id = "nearby_mosques",
        title = "المساجد\nالقريبة",
        route = AppRoutes.NEARBY_MOSQUES,
        testTag = "tile_nearby_mosques",
        customIcon = { c, m -> MosqueDomeIcon(color = c, modifier = m) }
    )
)
