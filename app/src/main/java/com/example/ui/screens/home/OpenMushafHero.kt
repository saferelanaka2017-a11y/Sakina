package com.example.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalAppPalette
import kotlin.math.PI
import kotlin.math.sin

/**
 * Ornate glowing open Mushaf centerpiece matching the 3 attached screenshots:
 * thick gilded stacked page blocks, theme-colored deep leather cover pages,
 * ornate golden corner brackets, center spine light bloom, crimson swallowtail
 * ribbon bookmark, interactive «بدء القراءة» / «الإهداء» halves, and a 3D
 * right-to-left page-flip animation revealing an inner parchment Mushaf page.
 */
@Composable
fun OpenMushafHero(
    isFlipping: Boolean = false,
    onFlipFinished: () -> Unit = {},
    onStartReadingClick: () -> Unit,
    onDedicationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    val density = LocalDensity.current.density
    val labelColor = palette.hexContent
    val glowShadow = androidx.compose.ui.graphics.Shadow(
        color = Color.Black.copy(alpha = 0.55f),
        offset = Offset(0f, 3f),
        blurRadius = 6f
    )

    val flipProgress = remember { Animatable(0f) }

    LaunchedEffect(isFlipping) {
        if (isFlipping) {
            flipProgress.snapTo(0f)
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
            onFlipFinished()
        } else {
            flipProgress.snapTo(0f)
        }
    }

    val progress = flipProgress.value
    val liftSin = sin(progress * PI).toFloat().coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .height(210.dp)
            .padding(horizontal = 10.dp)
    ) {
        // Subtle mosque dome & minarets glowing behind the open book
        MosqueSkylineSilhouette(
            withCentralGlow = true,
            silhouetteAlpha = 0.62f,
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 4.dp)
        )

        // Base open Mushaf structure (outer stand, gilding, left page, revealed inner right parchment page)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 26.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val bookTop = h * 0.08f
            val bookBottom = h * 0.90f
            val spineDip = h * 0.06f
            val coverOuterLeft = w * 0.015f
            val coverOuterRight = w * 0.985f

            // Ambient shadow under the open Mushaf
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = if (palette.isDark) 0.68f else 0.30f),
                        Color.Transparent
                    ),
                    center = Offset(cx, bookBottom + h * 0.03f),
                    radius = w * 0.48f
                ),
                topLeft = Offset(w * 0.02f, bookBottom - h * 0.04f),
                size = Size(w * 0.96f, h * 0.16f)
            )

            // Outer ornate dark stand / base cover frame
            val outerStand = Path().apply {
                moveTo(coverOuterLeft, bookTop + h * 0.06f)
                lineTo(cx, bookTop + spineDip + h * 0.04f)
                lineTo(coverOuterRight, bookTop + h * 0.06f)
                lineTo(w, bookBottom + h * 0.05f)
                lineTo(cx, bookBottom + h * 0.02f)
                lineTo(0f, bookBottom + h * 0.05f)
                close()
            }
            drawPath(
                path = outerStand,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.bgBottom, Color.Black.copy(alpha = 0.85f))
                )
            )
            drawPath(
                path = outerStand,
                color = palette.accentGold.copy(alpha = 0.65f),
                style = Stroke(width = 1.4.dp.toPx())
            )

            // Gilded thick stacked pages fanning out along Left and Right sides
            val pageLeftOuter = w * 0.048f
            val pageLeftInner = w * 0.095f
            val pageRightOuter = w * 0.952f
            val pageRightInner = w * 0.905f

            val leftGild = Path().apply {
                moveTo(pageLeftOuter, bookTop + h * 0.03f)
                lineTo(pageLeftInner, bookTop)
                lineTo(pageLeftInner, bookBottom - h * 0.02f)
                lineTo(pageLeftOuter, bookBottom + h * 0.01f)
                close()
            }
            drawPath(
                path = leftGild,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        palette.accentGoldSoft,
                        palette.accentGoldBright,
                        palette.accentGold
                    ),
                    startX = pageLeftOuter,
                    endX = pageLeftInner
                )
            )

            val rightGild = Path().apply {
                moveTo(pageRightInner, bookTop)
                lineTo(pageRightOuter, bookTop + h * 0.03f)
                lineTo(pageRightOuter, bookBottom + h * 0.01f)
                lineTo(pageRightInner, bookBottom - h * 0.02f)
                close()
            }
            drawPath(
                path = rightGild,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        palette.accentGold,
                        palette.accentGoldBright,
                        palette.accentGoldSoft
                    ),
                    startX = pageRightInner,
                    endX = pageRightOuter
                )
            )

            // Bottom curved gilded edge stacks
            val bottomLeftGild = Path().apply {
                moveTo(pageLeftOuter, bookBottom + h * 0.01f)
                quadraticTo(cx * 0.56f, bookBottom - h * 0.14f, cx, bookBottom - h * 0.01f)
                lineTo(cx, bookBottom + h * 0.03f)
                quadraticTo(cx * 0.56f, bookBottom - h * 0.06f, pageLeftOuter, bookBottom + h * 0.04f)
                close()
            }
            val bottomRightGild = Path().apply {
                moveTo(cx, bookBottom - h * 0.01f)
                quadraticTo(cx + (pageRightOuter - cx) * 0.44f, bookBottom - h * 0.14f, pageRightOuter, bookBottom + h * 0.01f)
                lineTo(pageRightOuter, bookBottom + h * 0.04f)
                quadraticTo(cx + (pageRightOuter - cx) * 0.44f, bookBottom - h * 0.06f, cx, bookBottom + h * 0.03f)
                close()
            }
            drawPath(
                bottomLeftGild,
                brush = Brush.verticalGradient(listOf(palette.accentGoldBright, palette.accentGoldSoft))
            )
            drawPath(
                bottomRightGild,
                brush = Brush.verticalGradient(listOf(palette.accentGoldBright, palette.accentGoldSoft))
            )

            // Main Left Page (deep rich cover/theme color matching the 3 attached screenshots)
            val leftPage = Path().apply {
                moveTo(pageLeftInner, bookTop)
                quadraticTo(cx * 0.60f, bookTop - h * 0.04f, cx - 2f, bookTop + spineDip)
                lineTo(cx - 2f, bookBottom - h * 0.04f)
                quadraticTo(cx * 0.60f, bookBottom - h * 0.14f, pageLeftInner, bookBottom - h * 0.02f)
                close()
            }
            drawPath(
                path = leftPage,
                brush = Brush.horizontalGradient(
                    colors = listOf(palette.hexBottom, palette.hexTop, palette.hexBottom),
                    startX = pageLeftInner,
                    endX = cx
                )
            )

            // Under-layer for Right Page: reveals warm illuminated Mushaf parchment while flipping!
            val rightPage = Path().apply {
                moveTo(cx + 2f, bookTop + spineDip)
                quadraticTo(cx + (pageRightInner - cx) * 0.40f, bookTop - h * 0.04f, pageRightInner, bookTop)
                lineTo(pageRightInner, bookBottom - h * 0.02f)
                quadraticTo(cx + (pageRightInner - cx) * 0.40f, bookBottom - h * 0.14f, cx + 2f, bookBottom - h * 0.04f)
                close()
            }
            if (isFlipping || progress > 0f) {
                drawPath(
                    path = rightPage,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFEEE3C8), Color(0xFFFDF8EC), Color(0xFFF3E9D2)),
                        startX = cx,
                        endX = pageRightInner
                    )
                )
                drawParchmentQuranLines(
                    left = cx + 14.dp.toPx(),
                    right = pageRightInner - 14.dp.toPx(),
                    top = bookTop + 14.dp.toPx(),
                    bottom = bookBottom - h * 0.11f,
                    goldColor = Color(0xFF9C7830),
                    inkColor = Color(0xFF2D2417)
                )
                // Cast shadow receding off the flipping leaf
                drawPath(
                    path = rightPage,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.28f * (1f - progress * 0.7f)),
                            Color.Transparent
                        ),
                        startX = cx,
                        endX = cx + (pageRightInner - cx) * (0.65f - progress * 0.35f).coerceAtLeast(0.18f)
                    )
                )
            } else {
                drawPath(
                    path = rightPage,
                    brush = Brush.horizontalGradient(
                        colors = listOf(palette.hexBottom, palette.hexTop, palette.hexBottom),
                        startX = cx,
                        endX = pageRightInner
                    )
                )
                drawPageInnerOrnament(
                    left = cx + 10.dp.toPx(),
                    right = pageRightInner - 8.dp.toPx(),
                    top = bookTop + 8.dp.toPx(),
                    bottom = bookBottom - h * 0.07f,
                    color = palette.accentGold.copy(alpha = 0.55f)
                )
            }

            // Crisp golden outline framing both open pages
            val goldFrameColor = palette.accentGoldBright.copy(alpha = 0.85f)
            drawPath(leftPage, color = goldFrameColor, style = Stroke(width = 1.4.dp.toPx()))
            drawPath(rightPage, color = goldFrameColor, style = Stroke(width = 1.4.dp.toPx()))

            // Delicate inner ornate frame & corner brackets on left page
            drawPageInnerOrnament(
                left = pageLeftInner + 8.dp.toPx(),
                right = cx - 10.dp.toPx(),
                top = bookTop + 8.dp.toPx(),
                bottom = bookBottom - h * 0.07f,
                color = palette.accentGold.copy(alpha = 0.55f)
            )

            // Luminous central spine highlight & soft vertical bloom
            val bloomAlpha = 0.30f + liftSin * 0.28f
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.accentGoldBright.copy(alpha = bloomAlpha),
                        Color.Transparent
                    ),
                    startX = cx - 26.dp.toPx(),
                    endX = cx + 26.dp.toPx()
                ),
                topLeft = Offset(cx - 26.dp.toPx(), bookTop),
                size = Size(52.dp.toPx(), bookBottom - bookTop)
            )
            drawLine(
                color = palette.accentGoldBright,
                start = Offset(cx, bookTop + spineDip - 4f),
                end = Offset(cx, bookBottom + h * 0.02f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Subtle silk crimson swallowtail ribbon bookmark on the left page
            val rLeft = w * 0.145f
            val rRight = w * 0.195f
            val rMid = (rLeft + rRight) / 2f
            val rTop = bookTop - h * 0.02f
            val rBottom = h * 0.33f
            val ribbonShadow = Path().apply {
                moveTo(rLeft + 3f, rTop + 4f)
                lineTo(rRight + 3f, rTop + 4f)
                lineTo(rRight + 3f, rBottom + 4f)
                lineTo(rMid + 3f, rBottom - h * 0.055f + 4f)
                lineTo(rLeft + 3f, rBottom + 4f)
                close()
            }
            drawPath(ribbonShadow, color = Color.Black.copy(alpha = 0.35f))

            val ribbon = Path().apply {
                moveTo(rLeft, rTop)
                lineTo(rRight, rTop)
                lineTo(rRight, rBottom)
                lineTo(rMid, rBottom - h * 0.055f)
                lineTo(rLeft, rBottom)
                close()
            }
            drawPath(
                path = ribbon,
                brush = Brush.verticalGradient(listOf(palette.ribbonTop, palette.ribbonBottom))
            )
            drawPath(ribbon, color = palette.accentGoldBright.copy(alpha = 0.35f), style = Stroke(width = 0.7.dp.toPx()))
        }

        // Animated 3D flipping right leaf (pivots around central spine when «بدء القراءة» is tapped)
        if (isFlipping || progress > 0f) {
            val showingBackFace = progress >= 0.5f
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 26.dp)
                        .zIndex(8f)
                ) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight())
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                cameraDistance = 16f * density
                                rotationY = -180f * progress
                                // Subtle lift as page arches over the spine
                                translationY = -liftSin * 6.dp.toPx()
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val leafRight = w * 0.81f
                            val bookTop = h * 0.08f
                            val bookBottom = h * 0.90f
                            val spineDip = h * 0.06f

                            val leafPath = Path().apply {
                                moveTo(2f, bookTop + spineDip)
                                quadraticTo(leafRight * 0.40f, bookTop - h * 0.04f, leafRight, bookTop)
                                lineTo(leafRight, bookBottom - h * 0.02f)
                                quadraticTo(leafRight * 0.40f, bookBottom - h * 0.14f, 2f, bookBottom - h * 0.04f)
                                close()
                            }

                            if (!showingBackFace) {
                                // Front face: theme-colored leather cover page turning upward
                                drawPath(
                                    path = leafPath,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(palette.hexBottom, palette.hexTop, palette.hexBottom),
                                        startX = 0f,
                                        endX = leafRight
                                    )
                                )
                                drawPageInnerOrnament(
                                    left = 10.dp.toPx(),
                                    right = leafRight - 8.dp.toPx(),
                                    top = bookTop + 8.dp.toPx(),
                                    bottom = bookBottom - h * 0.07f,
                                    color = palette.accentGold.copy(alpha = 0.6f)
                                )
                                // Progressive crease darkening while lifting
                                drawPath(
                                    path = leafPath,
                                    color = Color.Black.copy(alpha = liftSin * 0.28f)
                                )
                            } else {
                                // Back face: warm illuminated parchment leaf settling onto the left side
                                drawPath(
                                    path = leafPath,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFEDE1C5), Color(0xFFFDF8EC), Color(0xFFF4EAD4)),
                                        startX = 0f,
                                        endX = leafRight
                                    )
                                )
                                drawParchmentQuranLines(
                                    left = 14.dp.toPx(),
                                    right = leafRight - 14.dp.toPx(),
                                    top = bookTop + 14.dp.toPx(),
                                    bottom = bookBottom - h * 0.11f,
                                    goldColor = Color(0xFF9C7830),
                                    inkColor = Color(0xFF332919)
                                )
                                drawPath(
                                    path = leafPath,
                                    color = Color.Black.copy(alpha = (1f - progress) * 0.35f)
                                )
                            }

                            drawPath(
                                path = leafPath,
                                color = palette.accentGoldBright.copy(alpha = 0.9f),
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                        }

                        if (!showingBackFace) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 6.dp, end = 34.dp, top = 14.dp, bottom = 22.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "بدء القراءة",
                                    style = TextStyle(
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 28.sp,
                                        color = labelColor,
                                        shadow = glowShadow,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive overlay: Left ("الإهداء") & Right ("بدء القراءة")
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 38.dp, end = 38.dp, top = 40.dp, bottom = 22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            enabled = !isFlipping,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = palette.accentGoldBright.copy(alpha = 0.22f)),
                            onClick = onDedicationClick
                        )
                        .testTag("home_dedication_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "الإهداء",
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = labelColor,
                            shadow = glowShadow,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            enabled = !isFlipping,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = palette.accentGoldBright.copy(alpha = 0.22f)),
                            onClick = onStartReadingClick
                        )
                        .testTag("home_start_reading_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isFlipping && progress == 0f) {
                        Text(
                            text = "بدء القراءة",
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = labelColor,
                                shadow = glowShadow,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawParchmentQuranLines(
    left: Float,
    right: Float,
    top: Float,
    bottom: Float,
    goldColor: Color,
    inkColor: Color
) {
    val width = (right - left).coerceAtLeast(10f)
    val height = (bottom - top).coerceAtLeast(10f)

    // Delicate gold border around the revealed Mushaf page
    drawRoundRect(
        color = goldColor.copy(alpha = 0.65f),
        topLeft = Offset(left - 4.dp.toPx(), top - 4.dp.toPx()),
        size = Size(width + 8.dp.toPx(), height + 8.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
    )

    // Surah header cartouche bar
    drawRoundRect(
        color = goldColor.copy(alpha = 0.25f),
        topLeft = Offset(left + width * 0.1f, top + height * 0.08f),
        size = Size(width * 0.8f, height * 0.12f),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawRoundRect(
        color = goldColor.copy(alpha = 0.72f),
        topLeft = Offset(left + width * 0.1f, top + height * 0.08f),
        size = Size(width * 0.8f, height * 0.12f),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
        style = Stroke(width = 0.9.dp.toPx())
    )

    // Stylized horizontal calligraphy lines representing Quranic verses on parchment
    val lineCount = 6
    val startY = top + height * 0.30f
    val gapY = (height * 0.58f) / lineCount
    for (i in 0 until lineCount) {
        val y = startY + i * gapY
        val sideInset = if (i == lineCount - 1) width * 0.18f else width * 0.04f
        drawLine(
            color = inkColor.copy(alpha = 0.42f),
            start = Offset(left + sideInset, y),
            end = Offset(right - sideInset, y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawPageInnerOrnament(
    left: Float,
    right: Float,
    top: Float,
    bottom: Float,
    color: Color
) {
    val corner = 14.dp.toPx()
    // Inner thin rectangular border
    drawLine(color, Offset(left, top), Offset(right, top), strokeWidth = 0.8.dp.toPx())
    drawLine(color, Offset(left, bottom), Offset(right, bottom), strokeWidth = 0.8.dp.toPx())
    drawLine(color, Offset(left, top), Offset(left, bottom), strokeWidth = 0.8.dp.toPx())
    drawLine(color, Offset(right, top), Offset(right, bottom), strokeWidth = 0.8.dp.toPx())

    // Subtle geometric triangular corner flourishes
    val tl = Path().apply {
        moveTo(left, top)
        lineTo(left + corner, top)
        lineTo(left, top + corner)
        close()
    }
    val tr = Path().apply {
        moveTo(right, top)
        lineTo(right - corner, top)
        lineTo(right, top + corner)
        close()
    }
    val bl = Path().apply {
        moveTo(left, bottom)
        lineTo(left + corner, bottom)
        lineTo(left, bottom - corner)
        close()
    }
    val br = Path().apply {
        moveTo(right, bottom)
        lineTo(right - corner, bottom)
        lineTo(right, bottom - corner)
        close()
    }
    val stroke = Stroke(width = 1.dp.toPx())
    drawPath(tl, color = color.copy(alpha = 0.72f), style = stroke)
    drawPath(tr, color = color.copy(alpha = 0.72f), style = stroke)
    drawPath(bl, color = color.copy(alpha = 0.72f), style = stroke)
    drawPath(br, color = color.copy(alpha = 0.72f), style = stroke)
}
