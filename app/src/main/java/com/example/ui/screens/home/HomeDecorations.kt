package com.example.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed themed background with subtle Islamic geometric star watermark
 * and soft radial ambient glow adapted to the active [LocalAppPalette].
 */
@Composable
fun IslamicThemedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalAppPalette.current
    val patternAlpha = if (palette.isDark) 0.055f else 0.075f
    val glowAlpha = if (palette.isDark) 0.16f else 0.22f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft golden atmospheric bloom around the upper hero centerpiece
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentGoldBright.copy(alpha = glowAlpha),
                        palette.accentGold.copy(alpha = glowAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.23f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.5f, h * 0.23f),
                radius = w * 0.72f
            )

            // Delicate Islamic geometric 8-point star tile pattern
            val cell = 66.dp.toPx()
            val strokeColor = palette.accentGold.copy(alpha = patternAlpha)
            val cols = (w / cell).toInt() + 2
            val rows = (h / cell).toInt() + 2
            val rOuter = cell * 0.34f
            val rInner = cell * 0.19f
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val cx = col * cell + if (row % 2 == 1) cell * 0.5f else 0f
                    val cy = row * cell
                    drawEightPointStar(
                        center = Offset(cx, cy),
                        outerRadius = rOuter,
                        innerRadius = rInner,
                        color = strokeColor,
                        strokeWidth = 0.85.dp.toPx()
                    )
                }
            }
        }
        content()
    }
}

private fun DrawScope.drawEightPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    for (i in 0 until 16) {
        val angle = (i * PI / 8.0) - (PI / 2.0)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
}

/**
 * Top pointed Islamic arch frame with double golden rim and recessed header tint.
 */
@Composable
fun TopIslamicArchHeaderFrame(
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        val archTopY = h * 0.04f
        val shoulderY = h * 0.54f
        val edgeY = h * 0.78f
        val outerLeft = w * 0.0f
        val outerRight = w

        val archPath = Path().apply {
            moveTo(outerLeft, edgeY)
            cubicTo(w * 0.06f, edgeY - h * 0.06f, w * 0.14f, shoulderY, w * 0.21f, shoulderY - h * 0.03f)
            cubicTo(w * 0.24f, h * 0.26f, w * 0.34f, h * 0.12f, cx, archTopY)
            cubicTo(w * 0.66f, h * 0.12f, w * 0.76f, h * 0.26f, w * 0.79f, shoulderY - h * 0.03f)
            cubicTo(w * 0.86f, shoulderY, w * 0.94f, edgeY - h * 0.06f, outerRight, edgeY)
        }

        // Subtle dark/tinted recess above the arch curve (matching the 3 reference headers)
        val headerFill = Path().apply {
            addPath(archPath)
            lineTo(outerRight, 0f)
            lineTo(outerLeft, 0f)
            close()
        }
        drawPath(
            path = headerFill,
            color = if (palette.isDark) Color.Black.copy(alpha = 0.28f) else palette.hexTop.copy(alpha = 0.08f)
        )

        // Outer soft luminous glow along the arch curve
        drawPath(
            path = archPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    palette.accentGold.copy(alpha = 0.18f),
                    palette.accentGoldBright.copy(alpha = 0.52f),
                    palette.accentGold.copy(alpha = 0.18f)
                )
            ),
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Crisp inner golden arch line
        drawPath(
            path = archPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    palette.accentGoldSoft.copy(alpha = 0.65f),
                    palette.accentGoldBright,
                    palette.accentGoldBright,
                    palette.accentGoldSoft.copy(alpha = 0.65f)
                )
            ),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Symmetrical mosque dome & minaret silhouette drawn cleanly behind the open Mushaf hero
 * and reused delicately at the bottom horizon arch.
 */
@Composable
fun MosqueSkylineSilhouette(
    modifier: Modifier = Modifier,
    withCentralGlow: Boolean = true,
    silhouetteAlpha: Float = 0.55f
) {
    val palette = LocalAppPalette.current
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val baseY = h

        if (withCentralGlow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentGoldBright.copy(alpha = if (palette.isDark) 0.55f else 0.35f),
                        palette.accentGold.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.72f),
                    radius = w * 0.36f
                ),
                center = Offset(cx, h * 0.72f),
                radius = w * 0.36f
            )
        }

        val silColor = if (palette.isDark) {
            palette.bgBottom.copy(alpha = silhouetteAlpha.coerceIn(0f, 1f))
        } else {
            palette.hexTop.copy(alpha = (silhouetteAlpha * 0.52f).coerceIn(0f, 1f))
        }
        val rimColor = palette.accentGold.copy(alpha = if (withCentralGlow) 0.34f else 0.18f)

        val skyline = Path().apply {
            moveTo(0f, baseY)
            // Far left tower
            lineTo(w * 0.08f, baseY)
            lineTo(w * 0.08f, h * 0.56f)
            lineTo(w * 0.105f, h * 0.42f)
            lineTo(w * 0.13f, h * 0.56f)
            lineTo(w * 0.13f, baseY * 0.88f)

            // Left minaret
            lineTo(w * 0.225f, baseY * 0.88f)
            lineTo(w * 0.225f, h * 0.30f)
            lineTo(w * 0.24f, h * 0.14f)
            lineTo(w * 0.255f, h * 0.30f)
            lineTo(w * 0.255f, h * 0.72f)

            // Left small dome
            cubicTo(w * 0.26f, h * 0.52f, w * 0.34f, h * 0.52f, w * 0.355f, h * 0.72f)
            lineTo(w * 0.37f, h * 0.68f)

            // Central grand onion dome
            cubicTo(w * 0.37f, h * 0.34f, w * 0.45f, h * 0.22f, cx, h * 0.10f)
            cubicTo(w * 0.55f, h * 0.22f, w * 0.63f, h * 0.34f, w * 0.63f, h * 0.68f)
            lineTo(w * 0.645f, h * 0.72f)

            // Right small dome
            cubicTo(w * 0.66f, h * 0.52f, w * 0.74f, h * 0.52f, w * 0.745f, h * 0.72f)
            lineTo(w * 0.745f, h * 0.30f)

            // Right minaret
            lineTo(w * 0.76f, h * 0.14f)
            lineTo(w * 0.775f, h * 0.30f)
            lineTo(w * 0.775f, baseY * 0.88f)

            // Far right tower
            lineTo(w * 0.87f, baseY * 0.88f)
            lineTo(w * 0.87f, h * 0.56f)
            lineTo(w * 0.895f, h * 0.42f)
            lineTo(w * 0.92f, h * 0.56f)
            lineTo(w * 0.92f, baseY)
            lineTo(w, baseY)
            close()
        }

        drawPath(skyline, color = silColor)
        drawPath(skyline, color = rimColor, style = Stroke(width = 1.dp.toPx()))

        // Tiny finial spire & crescent dot on central dome
        drawLine(
            color = palette.accentGoldBright.copy(alpha = 0.6f),
            start = Offset(cx, h * 0.10f),
            end = Offset(cx, h * 0.02f),
            strokeWidth = 1.4.dp.toPx()
        )
        drawCircle(
            color = palette.accentGoldBright.copy(alpha = 0.65f),
            radius = 2.2.dp.toPx(),
            center = Offset(cx, h * 0.045f)
        )
    }
}

/**
 * Bottom curved golden arch frame with ornate corner lattice filigree triangles
 * matching the footer decoration of the 3 attached screenshots.
 */
@Composable
fun BottomFooterArchLayer(
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Smooth sweeping golden footer curve
        val archPath = Path().apply {
            moveTo(0f, h * 0.42f)
            quadraticTo(w * 0.16f, h * 0.08f, cx, h * 0.04f)
            quadraticTo(w * 0.84f, h * 0.08f, w, h * 0.42f)
        }
        val fillPath = Path().apply {
            addPath(archPath)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (palette.isDark) palette.bgBottom.copy(alpha = 0.94f) else palette.cardFill.copy(alpha = 0.95f),
                    if (palette.isDark) palette.bgBottom else palette.bgMid
                )
            )
        )

        // Corner golden geometric lattice triangles (left & right)
        val latticeColor = palette.accentGold.copy(alpha = 0.42f)
        drawCornerLattice(isRight = false, w = w, h = h, color = latticeColor)
        drawCornerLattice(isRight = true, w = w, h = h, color = latticeColor)

        // Soft glowing rim over arch
        drawPath(
            path = archPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    palette.accentGold.copy(alpha = 0.2f),
                    palette.accentGoldBright.copy(alpha = 0.55f),
                    palette.accentGold.copy(alpha = 0.2f)
                )
            ),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Crisp golden rim
        drawPath(
            path = archPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    palette.accentGoldSoft.copy(alpha = 0.7f),
                    palette.accentGoldBright,
                    palette.accentGoldSoft.copy(alpha = 0.7f)
                )
            ),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawCornerLattice(
    isRight: Boolean,
    w: Float,
    h: Float,
    color: Color
) {
    val edgeX = if (isRight) w else 0f
    val dir = if (isRight) -1f else 1f
    val spanX = w * 0.24f
    val step = 12.dp.toPx()

    // Diagonal lattice lines forming a delicate Islamic mashrabiya corner fan
    for (i in 0..5) {
        val t = i / 5f
        val startX = edgeX + dir * (spanX * t * 0.92f)
        val startY = 0f
        val endX = edgeX
        val endY = h * (0.28f + t * 0.52f)
        drawLine(color = color, start = Offset(startX, startY), end = Offset(endX, endY), strokeWidth = 1.dp.toPx())
    }
    for (i in 0..4) {
        val y = h * 0.08f + i * step
        val endX = edgeX + dir * (spanX * (1f - i * 0.16f)).coerceAtLeast(8f)
        drawLine(color = color.copy(alpha = 0.34f), start = Offset(edgeX, y), end = Offset(endX, y - step * 0.9f), strokeWidth = 0.9.dp.toPx())
    }
}

/* ============================================================================
 * Custom Islamic Vector Icons matching the 3 attached screenshots exactly
 * ============================================================================ */

@Composable
fun OpenBookTileIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val top = h * 0.18f
        val bot = h * 0.84f
        val dip = h * 0.12f

        val leftPage = Path().apply {
            moveTo(w * 0.08f, top)
            quadraticTo(cx * 0.55f, top - h * 0.06f, cx, top + dip)
            lineTo(cx, bot)
            quadraticTo(cx * 0.55f, bot - dip * 1.1f, w * 0.08f, bot - dip * 0.6f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(cx, top + dip)
            quadraticTo(cx + (w - cx) * 0.45f, top - h * 0.06f, w * 0.92f, top)
            lineTo(w * 0.92f, bot - dip * 0.6f)
            quadraticTo(cx + (w - cx) * 0.45f, bot - dip * 1.1f, cx, bot)
            close()
        }
        drawPath(leftPage, color = color)
        drawPath(rightPage, color = color)
        // Center crease line
        drawLine(
            color = Color.Black.copy(alpha = 0.42f),
            start = Offset(cx, top + dip),
            end = Offset(cx, bot),
            strokeWidth = 1.6.dp.toPx()
        )
        // Tiny dark verse lines on pages for crisp Quran silhouette
        val lineC = Color.Black.copy(alpha = 0.42f)
        val lw = 1.2.dp.toPx()
        drawLine(lineC, Offset(w * 0.20f, h * 0.40f), Offset(w * 0.40f, h * 0.43f), strokeWidth = lw, cap = StrokeCap.Round)
        drawLine(lineC, Offset(w * 0.20f, h * 0.56f), Offset(w * 0.38f, h * 0.59f), strokeWidth = lw, cap = StrokeCap.Round)
        drawLine(lineC, Offset(w * 0.60f, h * 0.43f), Offset(w * 0.80f, h * 0.40f), strokeWidth = lw, cap = StrokeCap.Round)
        drawLine(lineC, Offset(w * 0.62f, h * 0.59f), Offset(w * 0.80f, h * 0.56f), strokeWidth = lw, cap = StrokeCap.Round)
    }
}

@Composable
fun DuaHandsIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Left cupped hand
        val leftHand = Path().apply {
            moveTo(cx - w * 0.05f, h * 0.86f)
            lineTo(w * 0.20f, h * 0.66f)
            quadraticTo(w * 0.14f, h * 0.44f, w * 0.22f, h * 0.22f)
            lineTo(w * 0.28f, h * 0.20f)
            lineTo(w * 0.31f, h * 0.45f)
            lineTo(w * 0.36f, h * 0.15f)
            lineTo(w * 0.42f, h * 0.18f)
            lineTo(w * 0.43f, h * 0.52f)
            lineTo(cx - w * 0.05f, h * 0.72f)
        }
        // Right cupped hand (mirrored)
        val rightHand = Path().apply {
            moveTo(cx + w * 0.05f, h * 0.86f)
            lineTo(w * 0.80f, h * 0.66f)
            quadraticTo(w * 0.86f, h * 0.44f, w * 0.78f, h * 0.22f)
            lineTo(w * 0.72f, h * 0.20f)
            lineTo(w * 0.69f, h * 0.45f)
            lineTo(w * 0.64f, h * 0.15f)
            lineTo(w * 0.58f, h * 0.18f)
            lineTo(w * 0.57f, h * 0.52f)
            lineTo(cx + w * 0.05f, h * 0.72f)
        }
        drawPath(leftHand, color = color, style = stroke)
        drawPath(rightHand, color = color, style = stroke)
    }
}

@Composable
fun PrayerMatIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padX = w * 0.20f
        val rectW = w - padX * 2
        val top = h * 0.14f
        val bot = h * 0.82f

        // Fringes top & bottom
        for (i in 0..4) {
            val fx = padX + rectW * (i / 4f)
            drawLine(color, Offset(fx, top - h * 0.08f), Offset(fx, top), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color, Offset(fx, bot), Offset(fx, bot + h * 0.08f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
        }

        // Main rug body
        drawRoundRect(
            color = color.copy(alpha = 0.22f),
            topLeft = Offset(padX, top),
            size = Size(rectW, bot - top),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(padX, top),
            size = Size(rectW, bot - top),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Inner mihrab arch
        val arch = Path().apply {
            moveTo(padX + rectW * 0.22f, bot - h * 0.12f)
            lineTo(padX + rectW * 0.22f, top + h * 0.28f)
            quadraticTo(w / 2f, top + h * 0.08f, padX + rectW * 0.78f, top + h * 0.28f)
            lineTo(padX + rectW * 0.78f, bot - h * 0.12f)
            close()
        }
        drawPath(arch, color = color, style = Stroke(width = 1.3.dp.toPx()))
    }
}

@Composable
fun KaabaIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val topY = h * 0.18f
        val midY = h * 0.34f
        val botY = h * 0.84f
        val leftX = w * 0.16f
        val rightX = w * 0.84f

        // Isometric cube
        val cubeBody = Path().apply {
            moveTo(leftX, midY)
            lineTo(cx, topY)
            lineTo(rightX, midY)
            lineTo(rightX, botY - h * 0.10f)
            lineTo(cx, botY)
            lineTo(leftX, botY - h * 0.10f)
            close()
        }
        drawPath(cubeBody, color = color)

        // Dark contrast kiswa shading on left face
        val leftFace = Path().apply {
            moveTo(leftX, midY)
            lineTo(cx, h * 0.48f)
            lineTo(cx, botY)
            lineTo(leftX, botY - h * 0.10f)
            close()
        }
        drawPath(leftFace, color = Color.Black.copy(alpha = 0.28f))

        // Top face slight highlight
        val topFace = Path().apply {
            moveTo(leftX, midY)
            lineTo(cx, topY)
            lineTo(rightX, midY)
            lineTo(cx, h * 0.48f)
            close()
        }
        drawPath(topFace, color = Color.White.copy(alpha = 0.18f))

        // Golden Hizam band across both side faces
        val bandTopLeft = Path().apply {
            moveTo(leftX, midY + h * 0.10f)
            lineTo(cx, h * 0.58f)
            lineTo(rightX, midY + h * 0.10f)
        }
        drawPath(bandTopLeft, color = Color.Black.copy(alpha = 0.65f), style = Stroke(width = 3.6.dp.toPx()))
        drawPath(bandTopLeft, color = color, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun CrescentStarIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.46f
        val cy = h * 0.52f
        val r = w * 0.34f

        val crescent = Path().apply {
            moveTo(cx + r * 0.52f, cy - r * 0.85f)
            cubicTo(cx - r * 0.78f, cy - r * 1.15f, cx - r * 1.18f, cy + r * 0.95f, cx + r * 0.52f, cy + r * 0.85f)
            cubicTo(cx - r * 0.32f, cy + r * 0.62f, cx - r * 0.32f, cy - r * 0.62f, cx + r * 0.52f, cy - r * 0.85f)
            close()
        }
        drawPath(crescent, color = color)

        // Small crisp star near the horns
        val sx = w * 0.68f
        val sy = h * 0.34f
        val sr = w * 0.13f
        val star = Path()
        for (i in 0 until 10) {
            val ang = (i * PI / 5.0) - (PI / 2.0)
            val rad = if (i % 2 == 0) sr else sr * 0.45f
            val px = sx + (rad * cos(ang)).toFloat()
            val py = sy + (rad * sin(ang)).toFloat()
            if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
        }
        star.close()
        drawPath(star, color = color)
    }
}

@Composable
fun MosqueDomeIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseY = h * 0.86f

        // Slender minaret on right
        drawRect(color, topLeft = Offset(w * 0.72f, h * 0.24f), size = Size(w * 0.12f, baseY - h * 0.24f))
        val spire = Path().apply {
            moveTo(w * 0.70f, h * 0.24f)
            lineTo(w * 0.78f, h * 0.10f)
            lineTo(w * 0.86f, h * 0.24f)
            close()
        }
        drawPath(spire, color = color)

        // Main dome building
        val dome = Path().apply {
            moveTo(w * 0.14f, baseY)
            lineTo(w * 0.14f, h * 0.60f)
            cubicTo(w * 0.14f, h * 0.34f, w * 0.36f, h * 0.24f, w * 0.42f, h * 0.18f)
            cubicTo(w * 0.48f, h * 0.24f, w * 0.68f, h * 0.34f, w * 0.68f, h * 0.60f)
            lineTo(w * 0.68f, baseY)
            close()
        }
        drawPath(dome, color = color)

        // Tiny arched door cutout
        val door = Path().apply {
            moveTo(w * 0.35f, baseY)
            lineTo(w * 0.35f, h * 0.68f)
            quadraticTo(w * 0.41f, h * 0.58f, w * 0.47f, h * 0.68f)
            lineTo(w * 0.47f, baseY)
            close()
        }
        drawPath(door, color = Color.Black.copy(alpha = 0.45f))

        // Tiny crescent/finial on dome
        rotate(degrees = 0f) {
            drawLine(color, Offset(w * 0.42f, h * 0.18f), Offset(w * 0.42f, h * 0.08f), strokeWidth = 1.4.dp.toPx())
        }
    }
}
