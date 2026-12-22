package com.example.ui.screens.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ThemedOpenBookEmblem
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette

@Composable
fun DedicationScreen(onBackClick: () -> Unit) {
    val palette = LocalAppPalette.current
    val accentFg = if (palette.isDark) palette.accentGoldBright else palette.textPrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        // Subtle atmospheric golden bokeh glow matching the active theme
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accentGold.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.045f),
                    radius = size.minDimension * 0.22f
                ),
                radius = size.minDimension * 0.22f,
                center = Offset(size.width * 0.88f, size.height * 0.045f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accentGold.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.48f, size.height * 0.045f),
                    radius = size.minDimension * 0.28f
                ),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.48f, size.height * 0.045f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accentGold.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.22f, size.height * 0.90f),
                    radius = size.minDimension * 0.30f
                ),
                radius = size.minDimension * 0.30f,
                center = Offset(size.width * 0.22f, size.height * 0.90f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("dedication_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = stringResource(R.string.action_back),
                        tint = accentFg,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                DedicationBookCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.5.dp, palette.accentGoldBright, CircleShape)
                        .clickable(role = Role.Button, onClick = onBackClick)
                        .testTag("dedication_close_button"),
                    shape = CircleShape,
                    color = palette.cardFill.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier
                            .height(52.dp)
                            .padding(horizontal = 30.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.action_close),
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = accentFg
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = accentFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun DedicationBookCard(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    val headingColor = if (palette.isDark) palette.accentGoldBright else palette.textPrimary
    val goldAccent = if (palette.isDark) palette.accentGold else palette.accentGold

    BoxWithConstraints(modifier = modifier) {
        val portraitSize = if (maxWidth < 310.dp) 62.dp else 72.dp
        val cardShape = RoundedCornerShape(14.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.7f else 0.25f),
                    spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.7f else 0.25f)
                )
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.cardFillElevated, palette.cardFill)
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val edgeStart = 10.dp.toPx()
                val edgeTop = 18.dp.toPx()
                val edgeBottom = size.height - 18.dp.toPx()

                drawLine(
                    color = palette.pageEdge,
                    start = Offset(edgeStart, edgeTop),
                    end = Offset(edgeStart, edgeBottom),
                    strokeWidth = 1.6.dp.toPx()
                )
                drawLine(
                    color = palette.pageEdge.copy(alpha = 0.75f),
                    start = Offset(edgeStart + 2.6.dp.toPx(), edgeTop),
                    end = Offset(edgeStart + 2.6.dp.toPx(), edgeBottom),
                    strokeWidth = 0.9.dp.toPx()
                )
                drawLine(
                    color = palette.pageEdge.copy(alpha = 0.9f),
                    start = Offset(edgeStart + 4.4.dp.toPx(), edgeTop),
                    end = Offset(edgeStart + 4.4.dp.toPx(), edgeBottom),
                    strokeWidth = 1.2.dp.toPx()
                )

                val outerLeft = 28.dp.toPx()
                val outerRight = size.width - 18.dp.toPx()
                val outerTop = 26.dp.toPx()
                val outerBottom = size.height - 26.dp.toPx()

                drawRect(
                    color = palette.accentGoldSoft,
                    topLeft = Offset(outerLeft, outerTop),
                    size = Size(outerRight - outerLeft, outerBottom - outerTop),
                    style = Stroke(width = 1.4.dp.toPx())
                )

                val inset = 5.5.dp.toPx()
                drawRect(
                    color = palette.accentGoldSoft.copy(alpha = 0.72f),
                    topLeft = Offset(outerLeft + inset, outerTop + inset),
                    size = Size((outerRight - outerLeft) - inset * 2f, (outerBottom - outerTop) - inset * 2f),
                    style = Stroke(width = 0.85.dp.toPx())
                )

                val starSize = 11.dp.toPx()
                val corners = listOf(
                    Offset(outerLeft, outerTop),
                    Offset(outerRight, outerTop),
                    Offset(outerLeft, outerBottom),
                    Offset(outerRight, outerBottom)
                )
                corners.forEach { corner ->
                    drawRect(
                        color = palette.accentGoldBright,
                        topLeft = Offset(corner.x - starSize / 2f, corner.y - starSize / 2f),
                        size = Size(starSize, starSize)
                    )
                    rotate(degrees = 45f, pivot = corner) {
                        drawRect(
                            color = palette.accentGoldBright,
                            topLeft = Offset(corner.x - starSize / 2f, corner.y - starSize / 2f),
                            size = Size(starSize, starSize)
                        )
                    }
                }
            }

            ThemedRibbonBookmark(
                ribbonTop = palette.ribbonTop,
                ribbonBottom = palette.ribbonBottom,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 50.dp)
                    .size(width = 26.dp, height = 68.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 32.dp,
                        end = 42.dp,
                        top = 42.dp,
                        bottom = 44.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(portraitSize + 18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(portraitSize)
                            .shadow(elevation = 6.dp, shape = CircleShape)
                            .clip(CircleShape)
                            .background(palette.cardFillElevated)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dedication_parents),
                            contentDescription = stringResource(R.string.dedication_portrait_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = 1.05f
                                    scaleY = 1.05f
                                }
                                .clip(CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(2.2.dp, palette.accentGoldBright, CircleShape)
                        )
                    }

                    ThemedOpenBookEmblem(
                        coverTop = palette.accentGoldBright,
                        coverBottom = palette.accentGoldSoft,
                        innerAccent = palette.cardFill,
                        ribbonTop = palette.ribbonTop,
                        ribbonBottom = palette.ribbonBottom,
                        spineColor = palette.pageSurface,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(width = 86.dp, height = 54.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.dedication_title),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 31.sp,
                    color = headingColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.dedication_subtitle),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.dedication_names),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    lineHeight = 30.sp,
                    color = headingColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                ThemedDiamondDivider(modifier = Modifier.fillMaxWidth(0.84f))

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.dedication_prayer_body),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    lineHeight = 35.sp,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.dedication_reward_dua),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.5.sp,
                    lineHeight = 30.sp,
                    color = palette.textPrimary.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.dedication_author),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = goldAccent,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(1.dp)
                        .background(palette.accentGoldSoft.copy(alpha = 0.45f))
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.dedication_fatiha_request),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    lineHeight = 22.sp,
                    color = goldAccent,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ThemedRibbonBookmark(
    ribbonTop: Color,
    ribbonBottom: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val notchY = h - w * 0.56f

        val shadowPath = Path().apply {
            moveTo(2.dp.toPx(), 0f)
            lineTo(w + 2.dp.toPx(), 0f)
            lineTo(w + 2.dp.toPx(), h + 2.dp.toPx())
            lineTo(w / 2f + 2.dp.toPx(), notchY + 2.dp.toPx())
            lineTo(2.dp.toPx(), h + 2.dp.toPx())
            close()
        }
        drawPath(path = shadowPath, color = Color.Black.copy(alpha = 0.25f))

        val ribbonPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h)
            lineTo(w / 2f, notchY)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = ribbonPath,
            brush = Brush.verticalGradient(colors = listOf(ribbonTop, ribbonBottom))
        )
    }
}

@Composable
private fun ThemedDiamondDivider(modifier: Modifier = Modifier) {
    val palette = LocalAppPalette.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.accentGoldSoft.copy(alpha = 0.55f))
        )
        DiamondGlyph(
            size = 8.dp,
            color = palette.accentGoldBright,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.accentGoldSoft.copy(alpha = 0.55f))
        )
    }
}

@Composable
private fun DiamondGlyph(
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val side = this.size.minDimension * 0.72f
        val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
        rotate(degrees = 45f, pivot = center) {
            drawRect(color = color, topLeft = topLeft, size = Size(side, side))
        }
    }
}
