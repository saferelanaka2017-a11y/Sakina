package com.example.ui.screens.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette

/**
 * Pointy-top hexagon shape matching the honeycomb geometry in the reference screenshots.
 */
object PointyHexagonShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = buildHexagonPath(size.width, size.height, inset = 0f)
        return Outline.Generic(path)
    }
}

private fun buildHexagonPath(width: Float, height: Float, inset: Float): Path {
    val cx = width / 2f
    val left = inset
    val right = width - inset
    val top = inset
    val bottom = height - inset
    val yTopShoulder = top + (bottom - top) * 0.25f
    val yBottomShoulder = top + (bottom - top) * 0.75f
    return Path().apply {
        moveTo(cx, top)
        lineTo(right, yTopShoulder)
        lineTo(right, yBottomShoulder)
        lineTo(cx, bottom)
        lineTo(left, yBottomShoulder)
        lineTo(left, yTopShoulder)
        close()
    }
}

@Composable
fun HexagonTile(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    customIcon: (@Composable (Color, Modifier) -> Unit)? = null,
    largeIcon: Boolean = false,
    highlightedBorder: Boolean = false,
    isDragging: Boolean = false,
    isDropTarget: Boolean = false,
    testTag: String = "hex_tile",
    width: Dp = 108.dp,
    height: Dp = 118.dp,
    onClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.10f
            isDropTarget -> 1.04f
            isPressed -> 0.94f
            else -> 1f
        },
        animationSpec = spring(stiffness = 550f),
        label = "hex_press_scale"
    )
    val effectiveHighlight = highlightedBorder || isDragging || isDropTarget

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .scale(scale)
            .clip(PointyHexagonShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.accentGoldBright.copy(alpha = 0.25f)),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val outerStrokeW = if (effectiveHighlight) 2.6.dp.toPx() else 1.8.dp.toPx()
            val outerPath = buildHexagonPath(w, h, inset = outerStrokeW * 0.55f)
            val innerPath = buildHexagonPath(w, h, inset = 5.dp.toPx())

            // Rich deep 3D beveled gradient fill matching the active theme
            drawPath(
                path = outerPath,
                brush = Brush.verticalGradient(
                    colors = if (isPressed) {
                        listOf(palette.hexBottom, palette.hexBottom)
                    } else {
                        listOf(palette.hexTop, palette.hexBottom)
                    },
                    startY = 0f,
                    endY = h
                )
            )

            // Faint geometric diamond watermark inside the hexagon
            val cx = w / 2f
            val cy = h / 2f
            val wmColor = palette.accentGoldBright.copy(alpha = if (isDropTarget) 0.16f else 0.08f)
            val diamondPath = Path().apply {
                moveTo(cx, cy - h * 0.28f)
                lineTo(cx + w * 0.30f, cy)
                lineTo(cx, cy + h * 0.28f)
                lineTo(cx - w * 0.30f, cy)
                close()
            }
            drawPath(diamondPath, color = wmColor, style = Stroke(width = 1.dp.toPx()))
            drawCircle(color = wmColor, radius = w * 0.20f, center = Offset(cx, cy), style = Stroke(width = 0.9.dp.toPx()))

            // Top specular sheen
            drawPath(
                path = Path().apply {
                    moveTo(cx, outerStrokeW)
                    lineTo(w - outerStrokeW, h * 0.25f)
                    lineTo(cx, h * 0.50f)
                    lineTo(outerStrokeW, h * 0.25f)
                    close()
                },
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = if (isDragging) 0.18f else 0.11f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.52f
                )
            )

            // Subtle outer glow for highlighted, dragging, or drop target tile
            if (effectiveHighlight) {
                drawPath(
                    path = outerPath,
                    color = palette.accentGoldBright.copy(
                        alpha = when {
                            isDragging -> 0.55f
                            isDropTarget -> 0.42f
                            else -> 0.28f
                        }
                    ),
                    style = Stroke(width = if (isDragging) 7.dp.toPx() else 5.dp.toPx(), join = StrokeJoin.Miter)
                )
            }

            // Crisp metallic outer gold border
            drawPath(
                path = outerPath,
                brush = Brush.linearGradient(
                    colors = if (effectiveHighlight) {
                        listOf(palette.accentGoldBright, palette.accentGold, palette.accentGoldBright)
                    } else {
                        listOf(
                            palette.accentGoldBright.copy(alpha = 0.92f),
                            palette.accentGoldSoft.copy(alpha = 0.72f),
                            palette.accentGoldBright.copy(alpha = 0.85f)
                        )
                    },
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                style = Stroke(
                    width = outerStrokeW,
                    join = StrokeJoin.Miter,
                    cap = StrokeCap.Round
                )
            )

            // Signature inner thin gold inset hexagon border
            drawPath(
                path = innerPath,
                color = palette.accentGold.copy(alpha = if (effectiveHighlight) 0.68f else 0.36f),
                style = Stroke(width = 0.95.dp.toPx(), join = StrokeJoin.Miter)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val iconSize = if (largeIcon) 27.dp else 20.dp
            when {
                customIcon != null -> {
                    customIcon(palette.hexContent, Modifier.size(iconSize))
                    Spacer(modifier = Modifier.height(if (largeIcon) 5.dp else 3.dp))
                }
                icon != null -> {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = palette.hexContent,
                        modifier = Modifier.size(iconSize)
                    )
                    Spacer(modifier = Modifier.height(if (largeIcon) 5.dp else 3.dp))
                }
            }

            Text(
                text = title,
                color = palette.hexContent,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (title.length > 14) 11.2.sp else 13.5.sp,
                lineHeight = if (title.length > 14) 14.5.sp else 17.5.sp,
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    color = palette.hexContent.copy(alpha = 0.88f),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
