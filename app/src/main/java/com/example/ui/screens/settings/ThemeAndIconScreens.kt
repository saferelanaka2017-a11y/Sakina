package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AvailableAppIcons
import com.example.ui.components.ThemedAppIconBadge
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.paletteForTheme
import com.example.util.AppThemeMode
import com.example.util.ArabicUtils

/**
 * 3x3 grid of miniature phone mockups matching `تغيير المظهر` screenshot.
 */
@Composable
fun ThemePickerScreen(
    currentTheme: AppThemeMode,
    onSelectTheme: (AppThemeMode) -> Unit,
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "تغيير المظهر",
                onBackClick = onBackClick,
                backTestTag = "theme_picker_back"
            )
            Text(
                text = "اختر مظهر التطبيق المفضل — يتغير فورًا في جميع الشاشات",
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AppThemeMode.entries, key = { it.id }) { mode ->
                    val selected = mode == currentTheme
                    val previewPalette = paletteForTheme(mode)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectTheme(mode) }
                            .padding(2.dp)
                            .testTag("theme_mockup_${mode.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.56f)
                                .clip(RoundedCornerShape(18.dp))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) palette.accentGoldBright else palette.cardBorder,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .background(
                                    Brush.verticalGradient(
                                        listOf(previewPalette.bgTop, previewPalette.bgMid, previewPalette.bgBottom)
                                    )
                                )
                        ) {
                            MiniPhonePreview(
                                hexTop = previewPalette.hexTop,
                                hexBottom = previewPalette.hexBottom,
                                gold = previewPalette.accentGoldBright,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentGoldBright),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "مختار",
                                        tint = palette.onAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = mode.labelArabic,
                            fontFamily = CairoFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = if (selected) palette.accentGoldBright else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPhonePreview(
    hexTop: Color,
    hexBottom: Color,
    gold: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Top tiny brand bar
        drawRoundRect(
            color = gold.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.25f, 0f),
            size = Size(w * 0.5f, h * 0.035f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Mini open book
        val bookY = h * 0.12f
        val bookH = h * 0.22f
        val leftPage = Path().apply {
            moveTo(w * 0.1f, bookY + bookH * 0.1f)
            lineTo(w * 0.49f, bookY)
            lineTo(w * 0.49f, bookY + bookH)
            lineTo(w * 0.1f, bookY + bookH * 0.9f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.51f, bookY)
            lineTo(w * 0.9f, bookY + bookH * 0.1f)
            lineTo(w * 0.9f, bookY + bookH * 0.9f)
            lineTo(w * 0.51f, bookY + bookH)
            close()
        }
        drawPath(leftPage, color = gold.copy(alpha = 0.9f))
        drawPath(rightPage, color = gold.copy(alpha = 0.78f))
        // Mini honeycomb tiles (1 + 2 + 1 + 2 + 1)
        val hexW = w * 0.29f
        val hexH = h * 0.13f
        val center = w / 2f
        val topHexY = h * 0.44f
        val positions = listOf(
            Offset(center, topHexY),
            Offset(center - hexW * 0.95f, topHexY + hexH * 0.58f),
            Offset(center + hexW * 0.95f, topHexY + hexH * 0.58f),
            Offset(center, topHexY + hexH * 1.15f),
            Offset(center - hexW * 0.95f, topHexY + hexH * 1.72f),
            Offset(center + hexW * 0.95f, topHexY + hexH * 1.72f),
            Offset(center, topHexY + hexH * 2.3f)
        )
        positions.forEachIndexed { idx, c ->
            val p = Path().apply {
                moveTo(c.x, c.y - hexH * 0.48f)
                lineTo(c.x + hexW * 0.48f, c.y - hexH * 0.24f)
                lineTo(c.x + hexW * 0.48f, c.y + hexH * 0.24f)
                lineTo(c.x, c.y + hexH * 0.48f)
                lineTo(c.x - hexW * 0.48f, c.y + hexH * 0.24f)
                lineTo(c.x - hexW * 0.48f, c.y - hexH * 0.24f)
                close()
            }
            drawPath(p, color = if (idx % 2 == 0) hexTop else hexBottom)
        }
        // Bottom mini footer line
        drawRoundRect(
            color = gold.copy(alpha = 0.4f),
            topLeft = Offset(w * 0.2f, h * 0.93f),
            size = Size(w * 0.6f, h * 0.025f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

/**
 * 3x3 grid of selectable app icon designs matching `أيقونة التطبيق` screenshot.
 */
@Composable
fun AppIconPickerScreen(
    selectedIndex: Int,
    onSelectIcon: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val icons = AvailableAppIcons.take(9)

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "أيقونة التطبيق",
                onBackClick = onBackClick,
                backTestTag = "icon_picker_back"
            )
            Text(
                text = "اختر تصميم أيقونة المصحف المحفوظ في التطبيق",
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(icons, key = { it.index }) { preset ->
                    val isSelected = selectedIndex == preset.index
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelectIcon(preset.index) }
                            .padding(2.dp)
                            .testTag("icon_grid_item_${preset.index}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) palette.accentGoldBright else palette.cardBorder,
                                    shape = RoundedCornerShape(24.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedAppIconBadge(
                                presetIndex = preset.index,
                                size = 104.dp,
                                showLabel = true,
                                cornerRadius = 22.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(6.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentGoldBright),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "مختارة",
                                        tint = palette.onAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val label = if (preset.index == 0) "متوافقة مع المظهر" else preset.nameArabic
                        Text(
                            text = "${ArabicUtils.toArabicDigits(preset.index + 1)} • $label",
                            fontFamily = CairoFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.5.sp,
                            color = if (isSelected) palette.accentGoldBright else palette.textSecondary,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                val chosenName = if (selectedIndex == 0) "متوافقة مع المظهر" else {
                    AvailableAppIcons.firstOrNull { it.index == selectedIndex }?.nameArabic ?: "متوافقة مع المظهر"
                }
                Text(
                    text = "تم حفظ اختيارك داخل التطبيق ($chosenName) — وتتغير الأيقونة الأولى تلقائيًا مع كل مظهر.",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.5.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
