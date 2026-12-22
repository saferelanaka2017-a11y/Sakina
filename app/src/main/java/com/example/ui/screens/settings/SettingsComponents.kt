package com.example.ui.screens.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils



fun shareElMushafApp(context: Context) {
    val shareText = buildString {
        appendLine("تطبيق سكينة (Sakina)")
        appendLine("اقرأ القرآن الكريم بالرسم العثماني مع التفسير الميسر، التلاوات الصوتية، البحث الصوتي، الأذكار، ومواقيت الصلاة.")
        append("الدال على الخير كفاعله.")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "شارك التطبيق"))
}

@Composable
fun MidnightNavyBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalAppPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        content()
    }
}

@Composable
fun MidnightTopBar(
    title: String,
    onBackClick: () -> Unit,
    titleIcon: ImageVector? = null,
    backTestTag: String = "midnight_top_bar_back",
    trailingContent: @Composable (() -> Unit)? = null
) {
    val palette = LocalAppPalette.current
    val fgColor = if (palette.isDark) palette.accentGold else palette.textPrimary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .height(52.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(48.dp)
                .testTag(backTestTag)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "رجوع",
                tint = fgColor,
                modifier = Modifier.size(30.dp)
            )
        }
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (titleIcon != null) {
                Icon(
                    imageVector = titleIcon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = fgColor
            )
        }
        if (trailingContent != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailingContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HijriDateAdjustSheet(
    dayOffset: Int,
    selectedCountryName: String? = null,
    onOffsetChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val details = ArabicUtils.getCurrentHijriDateDetails(dayOffset, selectedCountryName)
    val adjustedDate = details.formattedDate
    val offsetLabel = ArabicUtils.formatHijriOffsetLabel(dayOffset)
    val gold = palette.accentGold

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 6.dp)
                    .size(width = 48.dp, height = 5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(gold)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "تعديل التاريخ الهجري",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = gold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "حسب البلد: ${details.profile.countryNameArabic} (${if (details.profile.useUmmAlQura) "تقويم أم القرى" else "التقويم الهجري"})",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = gold.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "إذا اختلف التاريخ في بلدك بيوم أو يومين، عدّله من هنا. يتغير في التطبيق والويدجت.",
                fontFamily = CairoFontFamily,
                fontSize = 14.sp,
                lineHeight = 23.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val canDecrease = dayOffset > -2
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.2.dp,
                            color = if (canDecrease) palette.accentGoldSoft else palette.accentGoldSoft.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                        .clickable(enabled = canDecrease) {
                            onOffsetChange(dayOffset - 1)
                        }
                        .testTag("hijri_decrease_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "إنقاص يوم",
                        tint = if (canDecrease) gold else gold.copy(alpha = 0.3f),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = adjustedDate,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = if (palette.isDark) gold else palette.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("hijri_adjusted_date_text")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = offsetLabel,
                        fontFamily = CairoFontFamily,
                        fontSize = 14.5.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("hijri_offset_label")
                    )
                }

                val canIncrease = dayOffset < 2
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.2.dp,
                            color = if (canIncrease) palette.accentGoldSoft else palette.accentGoldSoft.copy(alpha = 0.3f),
                            shape = CircleShape
                        )
                        .clickable(enabled = canIncrease) {
                            onOffsetChange(dayOffset + 1)
                        }
                        .testTag("hijri_increase_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "زيادة يوم",
                        tint = if (canIncrease) gold else gold.copy(alpha = 0.3f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ResumeReadingDialog(
    surahName: String,
    pageNumber: Int,
    savedAtMs: Long,
    isManualSave: Boolean,
    onStartFresh: () -> Unit,
    onContinueReading: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    val relativeTime = ArabicUtils.formatRelativeTimeArabic(savedAtMs)
    val saveTypeLabel = if (isManualSave) "الحفظ اليدوي" else "الحفظ التلقائي"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp)
                .testTag("resume_reading_dialog"),
            shape = RoundedCornerShape(30.dp),
            color = palette.dialogSurface,
            border = BorderStroke(1.dp, palette.cardBorder),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = palette.accentGold,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "هل تريد البدء من جديد؟",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "لديك قراءة محفوظة ($saveTypeLabel) عند سورة $surahName — صفحة ${ArabicUtils.toArabicDigits(pageNumber)} • $relativeTime",
                    fontFamily = CairoFontFamily,
                    fontSize = 15.5.sp,
                    lineHeight = 26.sp,
                    color = palette.textPrimary.copy(alpha = 0.92f),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(22.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onStartFresh)
                            .testTag("resume_dialog_start_fresh"),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.1.dp, palette.accentGoldSoft.copy(alpha = 0.85f))
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 28.dp, vertical = 12.dp)
                                .height(26.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "البدء من جديد",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp,
                                color = palette.accentGold
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onContinueReading)
                            .testTag("resume_dialog_continue"),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.1.dp, palette.accentGoldSoft.copy(alpha = 0.85f))
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 28.dp, vertical = 12.dp)
                                .height(26.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "متابعة القراءة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp,
                                color = palette.accentGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsSectionHint(text: String) {
    val palette = LocalAppPalette.current
    Text(
        text = text,
        fontFamily = CairoFontFamily,
        fontSize = 12.5.sp,
        color = palette.textSecondary
    )
}
