package com.example.ui.screens.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AyahItem
import com.example.data.model.ReciterInfo
import com.example.data.model.SurahInfo
import com.example.data.seed.SurahCatalog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import kotlin.math.roundToInt

const val DEFAULT_MUSHAF_FONT_SP = 24f
const val MIN_MUSHAF_FONT_SP = 18f
const val MAX_MUSHAF_FONT_SP = 44f

data class ReaderBgPreset(
    val bg: Color,
    val card: Color,
    val text: Color,
    val subText: Color,
    val isDark: Boolean,
    val nameArabic: String
)

val ReaderBgPresets = listOf(
    ReaderBgPreset(Color(0xFF0A1322), Color(0xFF101D30), Color(0xFFF3EFE6), Color(0xFFDFBE70), true, "كحلي ليلي"),
    ReaderBgPreset(Color(0xFFFAF5E8), Color(0xFFFFFDF7), Color(0xFF17261E), Color(0xFF8C6A2A), false, "كريمي مصحف"),
    ReaderBgPreset(Color(0xFFFFFFFF), Color(0xFFFBFBFB), Color(0xFF14181F), Color(0xFF6B5A34), false, "أبيض نقي"),
    ReaderBgPreset(Color(0xFFF2E6CA), Color(0xFFF8EFDA), Color(0xFF2B1F12), Color(0xFF8C6226), false, "رق قديم"),
    ReaderBgPreset(Color(0xFF0E1D16), Color(0xFF14281E), Color(0xFFF1EFE7), Color(0xFFDCC078), true, "أخضر داكن"),
    ReaderBgPreset(Color(0xFF141416), Color(0xFF1E1E22), Color(0xFFF4F1EA), Color(0xFFE0BF6C), true, "أسود ذهبي"),
    ReaderBgPreset(Color(0xFF241016), Color(0xFF331720), Color(0xFFF7EFEF), Color(0xFFE2C17A), true, "عنابي"),
    ReaderBgPreset(Color(0xFF231811), Color(0xFF302118), Color(0xFFF5EFE6), Color(0xFFD9B670), true, "بني دافئ"),
    ReaderBgPreset(Color(0xFF1B2027), Color(0xFF252C36), Color(0xFFF0F2F5), Color(0xFFD8BE82), true, "فحمي"),
    ReaderBgPreset(Color(0xFFEAECE5), Color(0xFFF4F6F0), Color(0xFF1D2D22), Color(0xFF6B6A44), false, "زيتوني فاتح"),
    ReaderBgPreset(Color(0xFFE7EFF4), Color(0xFFF2F7FA), Color(0xFF152938), Color(0xFF5D768A), false, "سماوي هادئ"),
    ReaderBgPreset(Color(0xFFF3ECE6), Color(0xFFFAF5F0), Color(0xFF38241C), Color(0xFF946444), false, "رملي ناعم"),
    ReaderBgPreset(Color(0xFF1A2535), Color(0xFF223045), Color(0xFFEEF1F5), Color(0xFFE0C070), true, "أزرق حجري"),
    ReaderBgPreset(Color(0xFF2C261D), Color(0xFF3A3226), Color(0xFFF6EFE0), Color(0xFFE3C67C), true, "قهوة داكنة"),
    ReaderBgPreset(Color(0xFFEBDCC2), Color(0xFFF4E8D4), Color(0xFF2E1E0F), Color(0xFF8C5D28), false, "كراميل فاتح"),
    ReaderBgPreset(Color(0xFF0A0A0A), Color(0xFF141414), Color(0xFFEAE6DC), Color(0xFFCFA958), true, "ليلي عميق")
)

object QuranPageMeta {
    // Exact Juz start pages derived from the bundled KFGQPC Hafs v30 dataset (pages 1..604)
    val JUZ_START_PAGES = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
        202, 222, 242, 262, 282, 302, 322, 342, 362, 382,
        401, 422, 441, 462, 482, 502, 522, 542, 562, 582
    )

    fun juzForPage(page: Int): Int {
        val p = page.coerceIn(1, 604)
        for (i in JUZ_START_PAGES.lastIndex downTo 0) {
            if (p >= JUZ_START_PAGES[i]) return i + 1
        }
        return 1
    }

    fun hizbForPage(page: Int, juzHint: Int? = null): Int {
        val p = page.coerceIn(1, 604)
        val juz = (juzHint ?: juzForPage(p)).coerceIn(1, 30)
        val start = JUZ_START_PAGES[juz - 1]
        val end = if (juz < 30) JUZ_START_PAGES[juz] - 1 else 604
        val mid = start + ((end - start + 1) / 2)
        return if (p >= mid) juz * 2 else juz * 2 - 1
    }
}

fun ReciterInfo.shortDisplayName(): String = when (id) {
    "minshawi" -> "المنشاوي"
    "alafasy" -> "العفاسي"
    "husary" -> "الحصري"
    "abdulbasit" -> "عبد الباسط"
    "sudais" -> "السديس"
    "maher" -> "المعيقلي"
    else -> nameArabic.substringBefore(" (").substringAfterLast(" ")
}

data class SurahPageSection(
    val surah: SurahInfo,
    val ayahs: List<AyahItem>,
    val showHeader: Boolean
)

fun groupPageAyahsIntoSections(pageAyahs: List<AyahItem>): List<SurahPageSection> {
    if (pageAyahs.isEmpty()) return emptyList()
    val sections = ArrayList<SurahPageSection>(4)
    var currentSurahNum = pageAyahs.first().surahNumber
    var bucket = ArrayList<AyahItem>()
    for (ayah in pageAyahs) {
        if (ayah.surahNumber != currentSurahNum) {
            sections.add(
                SurahPageSection(
                    surah = SurahCatalog.byNumber(currentSurahNum),
                    ayahs = bucket,
                    showHeader = bucket.firstOrNull()?.numberInSurah == 1
                )
            )
            currentSurahNum = ayah.surahNumber
            bucket = ArrayList()
        }
        bucket.add(ayah)
    }
    if (bucket.isNotEmpty()) {
        sections.add(
            SurahPageSection(
                surah = SurahCatalog.byNumber(currentSurahNum),
                ayahs = bucket,
                showHeader = bucket.firstOrNull()?.numberInSurah == 1
            )
        )
    }
    return sections
}

@Composable
fun SurahCartoucheBanner(
    surahName: String,
    frameTint: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_surah_frame),
            contentDescription = "إطار سورة $surahName",
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(frameTint),
            modifier = Modifier.fillMaxSize()
        )
        Text(
            text = "سورة $surahName",
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            color = textColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 42.dp)
        )
    }
}

private data class AyahCharRange(
    val ayah: AyahItem,
    val start: Int,
    val end: Int
)

@Composable
fun FlowingQuranParagraph(
    ayahs: List<AyahItem>,
    fontSizeSp: Float,
    bold: Boolean,
    textColor: Color,
    markerColor: Color,
    activeAyahKey: Pair<Int, Int>? = null,
    muallimDimOthers: Boolean = false,
    highlightPillColor: Color = Color(0xFFF6ECCE),
    onAyahTap: (AyahItem) -> Unit,
    onAyahLongPress: ((AyahItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val activeKey = activeAyahKey
    val hasActiveOnSection = activeKey != null && ayahs.any {
        it.surahNumber == activeKey.first && it.numberInSurah == activeKey.second
    }
    val dimInactive = muallimDimOthers && activeKey != null

    val (annotated, ranges) = remember(ayahs, textColor, markerColor, activeKey, dimInactive) {
        val list = ArrayList<AyahCharRange>(ayahs.size)
        val text = buildAnnotatedString {
            ayahs.forEachIndexed { idx, ayah ->
                val isActive = activeKey != null &&
                    ayah.surahNumber == activeKey.first &&
                    ayah.numberInSurah == activeKey.second
                val ayahColor = when {
                    isActive -> textColor
                    dimInactive -> textColor.copy(alpha = 0.22f)
                    else -> textColor
                }
                val ayahMarkerColor = when {
                    isActive -> markerColor
                    dimInactive -> markerColor.copy(alpha = 0.22f)
                    else -> markerColor
                }
                val startOffset = length
                val raw = ayah.text.trim()
                val markerIdx = raw.indexOf('\u06dd')
                if (markerIdx >= 0) {
                    pushStyle(SpanStyle(color = ayahColor))
                    append(raw.substring(0, markerIdx))
                    pop()
                    pushStyle(SpanStyle(color = ayahMarkerColor))
                    append(raw.substring(markerIdx))
                    pop()
                } else {
                    pushStyle(SpanStyle(color = ayahColor))
                    append(raw)
                    pop()
                    pushStyle(SpanStyle(color = ayahMarkerColor))
                    append(" \u06dd${ArabicUtils.toArabicDigits(ayah.numberInSurah)}")
                    pop()
                }
                val endOffset = length
                list.add(AyahCharRange(ayah = ayah, start = startOffset, end = endOffset))
                if (idx < ayahs.lastIndex) {
                    append("  ")
                }
            }
        }
        text to list
    }

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    val activeRange = remember(ranges, activeKey) {
        if (activeKey == null) null
        else ranges.firstOrNull {
            it.ayah.surahNumber == activeKey.first && it.ayah.numberInSurah == activeKey.second
        }
    }

    Text(
        text = annotated,
        style = TextStyle(
            fontFamily = AmiriQuranFontFamily,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 2.15f).sp,
            textAlign = TextAlign.Center,
            textDirection = TextDirection.ContentOrRtl
        ),
        onTextLayout = { textLayoutResult = it },
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val layout = textLayoutResult ?: return@drawBehind
                val range = activeRange ?: return@drawBehind
                if (!hasActiveOnSection) return@drawBehind
                val maxChar = (annotated.length - 1).coerceAtLeast(0)
                val safeStart = range.start.coerceIn(0, maxChar)
                val safeEnd = (range.end - 1).coerceIn(safeStart, maxChar)
                val startLine = layout.getLineForOffset(safeStart)
                val endLine = layout.getLineForOffset(safeEnd)
                val hPad = 8.dp.toPx()
                val vPad = 3.dp.toPx()

                for (line in startLine..endLine) {
                    val lineStartOff = layout.getLineStart(line)
                    val lineEndOff = (layout.getLineEnd(line, visibleEnd = true) - 1).coerceAtLeast(lineStartOff)
                    val segStart = maxOf(safeStart, lineStartOff)
                    val segEnd = minOf(safeEnd, lineEndOff)
                    val startBox = layout.getBoundingBox(segStart)
                    val endBox = layout.getBoundingBox(segEnd)
                    val left = minOf(startBox.left, endBox.left) - hPad
                    val right = maxOf(startBox.right, endBox.right) + hPad
                    val top = layout.getLineTop(line) + vPad
                    val bottom = layout.getLineBottom(line) - vPad
                    val pillH = (bottom - top).coerceAtLeast(12f)
                    val radius = (pillH / 2f).coerceAtMost(24.dp.toPx())
                    drawRoundRect(
                        color = highlightPillColor,
                        topLeft = Offset(left.coerceAtLeast(0f), top),
                        size = Size((right - left).coerceAtMost(size.width), pillH),
                        cornerRadius = CornerRadius(radius, radius)
                    )
                }
            }
            .pointerInput(ranges) {
                detectTapGestures(
                    onTap = { pos ->
                        val layout = textLayoutResult ?: return@detectTapGestures
                        val offset = layout.getOffsetForPosition(pos)
                        val hit = ranges.firstOrNull { offset in it.start..it.end }
                        if (hit != null) {
                            onAyahTap(hit.ayah)
                        }
                    },
                    onLongPress = { pos ->
                        val cb = onAyahLongPress ?: return@detectTapGestures
                        val layout = textLayoutResult ?: return@detectTapGestures
                        val offset = layout.getOffsetForPosition(pos)
                        val hit = ranges.firstOrNull { offset in it.start..it.end }
                        if (hit != null) {
                            cb(hit.ayah)
                        }
                    }
                )
            }
    )
}

@Composable
fun FourQuadrantSwatch(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    Canvas(modifier = modifier.clip(CircleShape)) {
        val hw = size.width / 2f
        val hh = size.height / 2f
        drawRect(palette.pageSurfaceAlt, Offset(0f, 0f), Size(hw, hh))
        drawRect(palette.accentGoldBright, Offset(hw, 0f), Size(hw, hh))
        drawRect(palette.hexTop, Offset(0f, hh), Size(hw, hh))
        drawRect(palette.bgBottom, Offset(hw, hh), Size(hw, hh))
    }
}

/**
 * Conflict-free two-finger pinch-to-zoom modifier that updates font size live for instant line reflow.
 * Single-finger taps, vertical scrolling, and horizontal page swipes pass through untouched.
 */
fun Modifier.pinchZoomFont(
    currentFontSize: () -> Float,
    onZoomStart: () -> Unit = {},
    onZoomChange: (Float) -> Unit,
    onZoomEnd: (Float) -> Unit
): Modifier = composed {
    val latestCurrent by rememberUpdatedState(currentFontSize)
    val latestOnStart by rememberUpdatedState(onZoomStart)
    val latestOnChange by rememberUpdatedState(onZoomChange)
    val latestOnEnd by rememberUpdatedState(onZoomEnd)

    pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var isPinching = false
            var liveSize = latestCurrent()
            var lastEmitted = (liveSize * 2f).roundToInt() / 2f
            while (true) {
                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                val pressed = event.changes.filter { it.pressed }
                if (pressed.isEmpty()) {
                    if (isPinching) {
                        val finalSize = ((liveSize * 2f).roundToInt() / 2f)
                            .coerceIn(MIN_MUSHAF_FONT_SP, MAX_MUSHAF_FONT_SP)
                        latestOnEnd(finalSize)
                    }
                    break
                }
                if (pressed.size >= 2) {
                    val zoom = event.calculateZoom()
                    if (!isPinching) {
                        isPinching = true
                        liveSize = latestCurrent()
                        lastEmitted = (liveSize * 2f).roundToInt() / 2f
                        latestOnStart()
                    }
                    if (zoom.isFinite() && zoom != 1f) {
                        liveSize = (liveSize * zoom).coerceIn(MIN_MUSHAF_FONT_SP, MAX_MUSHAF_FONT_SP)
                        val quantized = ((liveSize * 2f).roundToInt() / 2f)
                            .coerceIn(MIN_MUSHAF_FONT_SP, MAX_MUSHAF_FONT_SP)
                        if (quantized != lastEmitted) {
                            lastEmitted = quantized
                            latestOnChange(quantized)
                        }
                    }
                    event.changes.forEach { it.consume() }
                } else if (isPinching) {
                    event.changes.forEach { it.consume() }
                }
            }
        }
    }
}
