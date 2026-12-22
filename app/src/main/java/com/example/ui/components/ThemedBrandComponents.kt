package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvailableAppIcons
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette

/**
 * Vector open-Mushaf book emblem that dynamically adapts its covers, pages,
 * lines, spine, and ribbon bookmark to the active [LocalAppPalette].
 */
@Composable
fun ThemedOpenBookEmblem(
    modifier: Modifier = Modifier,
    coverTop: Color = LocalAppPalette.current.accentGoldBright,
    coverBottom: Color = LocalAppPalette.current.accentGoldSoft,
    innerAccent: Color = LocalAppPalette.current.bgBottom,
    ribbonTop: Color = LocalAppPalette.current.ribbonTop,
    ribbonBottom: Color = LocalAppPalette.current.ribbonBottom,
    spineColor: Color = LocalAppPalette.current.pageSurface
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val topY = h * 0.14f
        val bottomY = h * 0.90f
        val dip = h * 0.08f
        val edgeOffset = w * 0.07f

        // Outer jacket silhouette
        val jacketLeft = Path().apply {
            moveTo(0f, topY + dip * 0.55f)
            lineTo(cx, topY + dip)
            lineTo(cx, bottomY)
            lineTo(0f, bottomY - dip * 0.55f)
            close()
        }
        val jacketRight = Path().apply {
            moveTo(cx, topY + dip)
            lineTo(w, topY + dip * 0.55f)
            lineTo(w, bottomY - dip * 0.55f)
            lineTo(cx, bottomY)
            close()
        }
        drawPath(jacketLeft, color = coverBottom.copy(alpha = 0.85f))
        drawPath(jacketRight, color = coverBottom.copy(alpha = 0.85f))

        // Inner arched pages
        val pageBrush = Brush.verticalGradient(listOf(coverTop, coverBottom))
        val leftPage = Path().apply {
            moveTo(edgeOffset, topY)
            quadraticTo(cx * 0.52f, topY - h * 0.05f, cx - w * 0.01f, topY + dip)
            lineTo(cx - w * 0.01f, bottomY - h * 0.03f)
            quadraticTo(cx * 0.52f, bottomY - dip * 1.4f, edgeOffset, bottomY - dip * 0.55f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(cx + w * 0.01f, topY + dip)
            quadraticTo(cx + (w - cx) * 0.48f, topY - h * 0.05f, w - edgeOffset, topY)
            lineTo(w - edgeOffset, bottomY - dip * 0.55f)
            quadraticTo(cx + (w - cx) * 0.48f, bottomY - dip * 1.4f, cx + w * 0.01f, bottomY - h * 0.03f)
            close()
        }
        drawPath(leftPage, brush = pageBrush)
        drawPath(rightPage, brush = pageBrush)

        // Spine highlight line
        drawLine(
            color = spineColor.copy(alpha = 0.8f),
            start = Offset(cx, topY + dip),
            end = Offset(cx, bottomY),
            strokeWidth = (w * 0.025f).coerceAtLeast(1.2f)
        )

        // Stylized verse lines
        val lineStroke = (h * 0.032f).coerceAtLeast(1.2f)
        val lineColor = innerAccent.copy(alpha = 0.65f)
        drawLine(lineColor, Offset(w * 0.16f, h * 0.48f), Offset(w * 0.41f, h * 0.50f), strokeWidth = lineStroke)
        drawLine(lineColor, Offset(w * 0.16f, h * 0.60f), Offset(w * 0.39f, h * 0.62f), strokeWidth = lineStroke)
        drawLine(lineColor, Offset(w * 0.16f, h * 0.72f), Offset(w * 0.36f, h * 0.74f), strokeWidth = lineStroke)
        drawLine(lineColor, Offset(w * 0.59f, h * 0.56f), Offset(w * 0.84f, h * 0.54f), strokeWidth = lineStroke)
        drawLine(lineColor, Offset(w * 0.59f, h * 0.68f), Offset(w * 0.80f, h * 0.66f), strokeWidth = lineStroke)

        // Swallowtail ribbon bookmark on left page
        val rLeft = w * 0.18f
        val rRight = w * 0.285f
        val rMid = (rLeft + rRight) / 2f
        val rTop = 0f
        val rBottom = h * 0.36f
        val ribbon = Path().apply {
            moveTo(rLeft, rTop)
            lineTo(rRight, rTop)
            lineTo(rRight, rBottom)
            lineTo(rMid, rBottom - h * 0.075f)
            lineTo(rLeft, rBottom)
            close()
        }
        drawPath(ribbon, brush = Brush.verticalGradient(listOf(ribbonTop, ribbonBottom)))
    }
}

/**
 * Theme-adaptive El Mushaf brand lockup (`── ◆ [book] | المصحف / EL MUSHAF ◆ ──`).
 * Ensures razor-sharp readability and perfect color harmony across all 9 themes.
 */
@Composable
fun ThemedBrandLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = LocalAppPalette.current
    val textColor = if (palette.isDark) palette.accentGoldBright else palette.textPrimary
    val lineColor = if (palette.isDark) palette.accentGoldSoft.copy(alpha = 0.65f) else palette.accentGold.copy(alpha = 0.75f)
    val bookTop = if (palette.isDark) palette.hexTop else palette.hexTop
    val bookBottom = if (palette.isDark) palette.hexBottom else palette.hexBottom
    val lineAccent = if (palette.isDark) palette.accentGoldBright else palette.hexContent

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (!compact) {
                OrnamentLine(color = lineColor, diamondLeft = false, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
            }

            ThemedOpenBookEmblem(
                coverTop = bookTop,
                coverBottom = bookBottom,
                innerAccent = lineAccent,
                ribbonTop = palette.ribbonTop,
                ribbonBottom = palette.ribbonBottom,
                spineColor = palette.accentGoldBright,
                modifier = Modifier.size(width = if (compact) 46.dp else 54.dp, height = if (compact) 30.dp else 34.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .width(1.2.dp)
                    .height(if (compact) 28.dp else 32.dp)
                    .background(lineColor)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "سكينة",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 19.sp else 21.sp,
                    lineHeight = if (compact) 20.sp else 22.sp,
                    color = textColor,
                    maxLines = 1
                )
                Text(
                    text = "Sakina",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (compact) 7.5.sp else 8.5.sp,
                    letterSpacing = 2.6.sp,
                    lineHeight = 9.sp,
                    color = if (palette.isDark) palette.accentGold else palette.textSecondary,
                    maxLines = 1
                )
            }

            if (!compact) {
                Spacer(modifier = Modifier.width(8.dp))
                OrnamentLine(color = lineColor, diamondLeft = true, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun OrnamentLine(
    color: Color,
    diamondLeft: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.height(10.dp)) {
        val cy = size.height / 2f
        val dSize = 5.5.dp.toPx()
        val diamondX = if (diamondLeft) dSize else size.width - dSize
        val lineStart = if (diamondLeft) diamondX + dSize * 0.4f else 0f
        val lineEnd = if (diamondLeft) size.width else diamondX - dSize * 0.4f
        if (lineEnd > lineStart) {
            drawLine(
                color = color,
                start = Offset(lineStart, cy),
                end = Offset(lineEnd, cy),
                strokeWidth = 1.dp.toPx()
            )
        }
        rotate(degrees = 45f, pivot = Offset(diamondX, cy)) {
            drawRect(
                color = color,
                topLeft = Offset(diamondX - dSize / 2f, cy - dSize / 2f),
                size = Size(dSize, dSize)
            )
        }
    }
}

/**
 * Displays the app icon badge harmonized with the active theme.
 * When [presetIndex] == 0 ("تتكيف مع المظهر"), its colors automatically follow [LocalAppPalette].
 * Otherwise it renders the chosen icon preset (1..10) cleanly framed with the active theme border.
 */
@Composable
fun ThemedAppIconBadge(
    presetIndex: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    showLabel: Boolean = size >= 64.dp,
    cornerRadius: Dp = (size * 0.24f)
) {
    val palette = LocalAppPalette.current
    val preset = AvailableAppIcons.firstOrNull { it.index == presetIndex }

    val isAdaptive = presetIndex == 0 || preset == null
    val bgTop = if (isAdaptive) palette.hexTop else Color(preset!!.backgroundHex)
    val bgBottom = if (isAdaptive) palette.hexBottom else Color(preset!!.backgroundHex)
    val bookTop = if (isAdaptive) palette.accentGoldBright else Color(preset!!.accentHex)
    val bookBottom = if (isAdaptive) palette.accentGoldSoft else Color(preset!!.accentHex).copy(alpha = 0.82f)
    val innerInk = if (isAdaptive) palette.bgBottom else Color(preset!!.backgroundHex)
    val ribbonTop = if (isAdaptive) palette.ribbonTop else Color(preset!!.ribbonHex)
    val ribbonBottom = if (isAdaptive) palette.ribbonBottom else Color(preset!!.ribbonHex).copy(alpha = 0.78f)
    val frameColor = if (isAdaptive) palette.accentGoldSoft.copy(alpha = 0.85f) else palette.accentGold.copy(alpha = 0.65f)
    val labelColor = if (isAdaptive) palette.hexContent else Color(preset!!.accentHex)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(1.2.dp, frameColor, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        // Subtle inner corner shimmer
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.06f),
                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                size = Size(this.size.width - 4.dp.toPx(), this.size.height * 0.45f),
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = (size * 0.12f))
        ) {
            ThemedOpenBookEmblem(
                coverTop = bookTop,
                coverBottom = bookBottom,
                innerAccent = innerInk,
                ribbonTop = ribbonTop,
                ribbonBottom = ribbonBottom,
                spineColor = bgBottom,
                modifier = Modifier.size(width = size * 0.64f, height = size * 0.42f)
            )
            if (showLabel) {
                Spacer(modifier = Modifier.height(size * 0.05f))
                Text(
                    text = "سكينة",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.145f).sp,
                    color = labelColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
