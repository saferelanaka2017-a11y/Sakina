package com.example.ui.screens.tools

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HifzProgressEntity
import com.example.data.local.ReadingStateEntity
import com.example.data.model.SurahInfo
import com.example.ui.components.VerseNumberMedallion
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import kotlin.math.ceil

@Composable
fun KhatmaScreen(
    readingState: ReadingStateEntity,
    completedDays: Set<Int> = emptySet(),
    onToggleDay: (Int) -> Unit = {},
    onBackClick: () -> Unit,
    onOpenReading: () -> Unit,
    onSetRange: (Int, Int) -> Unit,
    onAdvancePages: (Int) -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current

    val doneCount = completedDays.size
    val currentDay = remember(completedDays) {
        (1..30).firstOrNull { it !in completedDays } ?: 30
    }
    val progress = (doneCount / 30f).coerceIn(0f, 1f)
    val percent = (progress * 100).toInt()
    val missedDays = ((currentDay - 1) - doneCount).coerceAtLeast(0)
    val remainingPages = (604 - doneCount * 20).coerceAtLeast(20)
    val remainingDays = (30 - doneCount).coerceAtLeast(1)
    val dailyPagesNeeded = ceil(remainingPages.toFloat() / remainingDays.toFloat()).toInt().coerceAtLeast(4)

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(
                title = "الختمة",
                onBackClick = onBackClick
            )

            // Circular % Progress Ring
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 11.dp.toPx()
                    drawArc(
                        color = palette.cardBorder,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = palette.accentGold,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${ArabicUtils.toArabicDigits(percent)}%",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = palette.accentGold
                    )
                    Text(
                        text = "اليوم ${ArabicUtils.toArabicDigits(currentDay)} من ٣٠",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        color = palette.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Daily Wird card + gold Start Reading button
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ورد اليوم",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = palette.accentGold
                        )
                        Text(
                            text = "ص ${ArabicUtils.toArabicDigits(readingState.khatmaStartPage)} - ${ArabicUtils.toArabicDigits(readingState.khatmaEndPage)}",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = palette.textPrimary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenReading,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("khatma_start_reading")
                        ) {
                            Text(
                                text = "ابدأ القراءة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = palette.onAccent
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onToggleDay(currentDay)
                                onAdvancePages(dailyPagesNeeded)
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, palette.accentGold),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("khatma_mark_done")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تم اليوم", fontFamily = CairoFontFamily, color = palette.accentGold, fontSize = 12.5.sp)
                        }
                    }
                }
            }

            // Missed days banner + distribute remaining
            if (missedDays > 0 || remainingDays > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardFillElevated,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (missedDays > 0) "لديك ${ArabicUtils.toArabicDigits(missedDays)} أيام متأخرة"
                                else "المعدل المقترح: ${ArabicUtils.toArabicDigits(dailyPagesNeeded)} صفحة يوميًا",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "متبقٍ ${ArabicUtils.toArabicDigits(remainingPages)} صفحة على ${ArabicUtils.toArabicDigits(remainingDays)} يومًا",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.bgMid,
                            border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    val start = readingState.khatmaStartPage
                                    onSetRange(start, (start + dailyPagesNeeded).coerceAtMost(604))
                                }
                                .testTag("khatma_distribute_remaining")
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "وزّع الباقي",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = palette.accentGold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Invite a friend share intent
            OutlinedButton(
                onClick = {
                    val text = "أدعوك لمشاركتي في ختمة القرآن الكريم! أتممت ${ArabicUtils.toArabicDigits(doneCount)} من ٣٠ يومًا عبر تطبيق سكينة."
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, "دعوة صديق للختمة"))
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .testTag("khatma_invite_friend")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("+ دعوة صديق", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "خطة ٣٠ يومًا (اضغط على اليوم لتحديثه)",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.textSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // 6-column 30-day grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                items(30) { idx ->
                    val day = idx + 1
                    val isDone = day in completedDays
                    val isToday = day == currentDay
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isDone -> palette.accentGold
                            isToday -> palette.cardFillElevated
                            else -> palette.cardFill
                        },
                        border = BorderStroke(
                            width = if (isToday && !isDone) 1.5.dp else 1.dp,
                            color = if (isDone || isToday) palette.accentGold else palette.cardBorder
                        ),
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleDay(day) }
                            .testTag("khatma_day_$day")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ArabicUtils.toArabicDigits(day),
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isDone) palette.onAccent else palette.textPrimary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun HifzScreen(
    surahs: List<SurahInfo>,
    progressList: List<HifzProgressEntity>,
    onBackClick: () -> Unit,
    onUpdateMemorized: (SurahInfo, Int) -> Unit,
    onOpenSurah: (Int) -> Unit
) {
    val palette = LocalAppPalette.current
    val progressMap = progressList.associateBy { it.surahNumber }
    val totalMemorized = progressList.sumOf { it.memorizedAyahs }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "حفظ القرآن",
                onBackClick = onBackClick
            )
            Text(
                text = "إجمالي الآيات المحفوظة: ${ArabicUtils.toArabicDigits(totalMemorized)}",
                fontFamily = CairoFontFamily,
                fontSize = 12.5.sp,
                color = palette.accentGold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(surahs.sortedByDescending { it.number }, key = { it.number }) { surah ->
                    val memorized = progressMap[surah.number]?.memorizedAyahs ?: 0
                    val ratio = if (surah.ayahCount > 0) memorized.toFloat() / surah.ayahCount else 0f
                    val complete = memorized == surah.ayahCount && memorized > 0
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                1.dp,
                                if (complete) palette.accentGold else palette.cardBorder,
                                RoundedCornerShape(18.dp)
                            )
                            .clickable { onOpenSurah(surah.number) }
                            .testTag("hifz_surah_${surah.number}"),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardFill
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VerseNumberMedallion(number = surah.number, size = 34.dp, textColor = palette.accentGold)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سورة ${surah.nameArabic}",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = palette.accentGold
                                    )
                                    Text(
                                        text = "${ArabicUtils.toArabicDigits(memorized)} / ${ArabicUtils.toArabicDigits(surah.ayahCount)} آية",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onUpdateMemorized(surah, memorized - 1) }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "نقص آية", tint = palette.textSecondary)
                                    }
                                    IconButton(onClick = { onUpdateMemorized(surah, memorized + 1) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "إضافة آية محفوظة", tint = palette.accentGold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { ratio.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = palette.accentGold,
                                trackColor = palette.bgBottom
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(64.dp)) }
            }
        }
    }
}
