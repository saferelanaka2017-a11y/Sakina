package com.example.ui.screens.tools

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomDuaEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.TasbeehEntity
import com.example.data.model.UmrahPrayersData
import com.example.data.seed.IslamicContentSeed
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.BookmarkBurgundy
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.ImageSaveUtils
import com.example.util.SoundEffectsHelper
import kotlinx.coroutines.launch

@Composable
fun AdhkarScreen(onBackClick: () -> Unit) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isEvening by remember { mutableStateOf(false) }
    val category = if (isEvening) "أذكار المساء" else "أذكار الصباح"
    val counts = remember { mutableStateMapOf<Int, Int>() }
    val itemsList = remember(category) {
        IslamicContentSeed.adhkar.filter { it.category == category }
    }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "أذكار الصباح والمساء",
                onBackClick = onBackClick
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.accentGold,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { isEvening = !isEvening }
                        .testTag("adhkar_switch_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isEvening) "المساء" else "الصباح",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = palette.onAccent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.SwapHoriz,
                            contentDescription = "تبديل",
                            tint = palette.onAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val pairs = itemsList.take(5).map { it.text to "${it.reference} • التكرار: ${it.targetCount}" }
                            val bmp = ImageSaveUtils.renderTextPosterBitmap(context, category, pairs)
                            ImageSaveUtils.shareBitmapAsPng(context, bmp, "مشاركة $category")
                            bmp.recycle()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("adhkar_share_image")
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة كصورة", fontFamily = CairoFontFamily, color = palette.accentGold, fontSize = 12.5.sp)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itemsList, key = { it.id }) { item ->
                    val done = counts[item.id] ?: 0
                    val remaining = (item.targetCount - done).coerceAtLeast(0)
                    val isComplete = remaining == 0

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = if (isComplete) 1.5.dp else 1.dp,
                                color = if (isComplete) palette.accentGold else palette.cardBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                if (!isComplete) {
                                    counts[item.id] = done + 1
                                }
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = palette.cardFill
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = item.text,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 36.sp,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.reference,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.5.sp,
                                    color = palette.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isComplete) palette.accentGold else palette.cardFillElevated,
                                    border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            counts[item.id] = if (isComplete) 0 else done + 1
                                        }
                                        .testTag("dhikr_count_${item.id}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isComplete) "تم ✓" else "التكرار: ${ArabicUtils.toArabicDigits(remaining)}",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (isComplete) palette.onAccent else palette.accentGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(50.dp)) }
            }
        }
    }
}

@Composable
fun DuasScreen(
    customDuas: List<CustomDuaEntity>,
    umrahPrayers: UmrahPrayersData? = null,
    onBackClick: () -> Unit,
    onAddCustomDua: (title: String, text: String) -> Unit,
    onDeleteCustomDua: (Int) -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val tabs = listOf("أدعية عامة", "أدعية من القرآن", "أدعيتي")
    var selectedTab by remember { mutableIntStateOf(0) }
    var pagerIdx by remember(selectedTab) { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newText by remember { mutableStateOf("") }

    val quranicDuas = remember {
        IslamicContentSeed.duas.filter { it.source.contains("سورة") || it.source.contains("البقرة") || it.source.contains("آل عمران") || it.source.contains("الأنبياء") || it.source.contains("القصص") || it.source.contains("طه") || it.source.contains("الفرقان") }
            .ifEmpty { IslamicContentSeed.duas }
    }
    val generalDuas = remember { IslamicContentSeed.duas }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(
                title = "الأدعية",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_custom_dua_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "إضافة دعاء", tint = palette.accentGold)
                    }
                }
            )

            // Segmented Tabs
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val selected = idx == selectedTab
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) palette.accentGold else palette.cardFill,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedTab = idx }
                                .testTag("duas_tab_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (selected) palette.onAccent else palette.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (selectedTab == 2 && customDuas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "لا توجد أدعية خاصة بعد",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = palette.accentGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "اضغط + لإضافة أدعيتك الخاصة وحفظها.",
                            fontFamily = CairoFontFamily,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                        ) {
                            Text("إضافة دعاء", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                val activeSize = when (selectedTab) {
                    0 -> generalDuas.size
                    1 -> quranicDuas.size
                    else -> customDuas.size
                }
                val safeIdx = pagerIdx.coerceIn(0, (activeSize - 1).coerceAtLeast(0))

                val title: String
                val body: String
                val source: String
                val customId: Int?
                when (selectedTab) {
                    0 -> {
                        val d = generalDuas[safeIdx]
                        title = d.title; body = d.text; source = d.source; customId = null
                    }
                    1 -> {
                        val d = quranicDuas[safeIdx]
                        title = d.title; body = d.text; source = d.source; customId = null
                    }
                    else -> {
                        val d = customDuas[safeIdx]
                        title = d.title; body = d.text; source = "دعاء خاص"; customId = d.id
                    }
                }

                // Pager Controls <  dots 1/N  >
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { if (safeIdx > 0) pagerIdx = safeIdx - 1 },
                        enabled = safeIdx > 0,
                        modifier = Modifier.testTag("dua_prev")
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "السابق", tint = palette.accentGold)
                    }

                    Text(
                        text = "${ArabicUtils.toArabicDigits(safeIdx + 1)} / ${ArabicUtils.toArabicDigits(activeSize)}",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = palette.accentGold
                    )

                    IconButton(
                        onClick = { if (safeIdx < activeSize - 1) pagerIdx = safeIdx + 1 },
                        enabled = safeIdx < activeSize - 1,
                        modifier = Modifier.testTag("dua_next")
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "التالي", tint = palette.accentGold)
                    }
                }

                // Centered Uthmani Dua Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = palette.cardFill,
                    border = BorderStroke(1.2.dp, palette.accentGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = title,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = palette.accentGold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = body,
                            fontFamily = if (selectedTab == 1) AmiriQuranFontFamily else AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 42.sp,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = source,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(body))
                                        Toast.makeText(context, "تم نسخ الدعاء", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", tint = palette.accentGold)
                                }
                                IconButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "$title\n\n$body\n\n— تطبيق سكينة")
                                        }
                                        context.startActivity(Intent.createChooser(intent, "مشاركة الدعاء"))
                                    }
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = palette.accentGold)
                                }
                                if (customId != null) {
                                    IconButton(onClick = { onDeleteCustomDua(customId) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = BookmarkBurgundy)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = palette.dialogSurface,
            title = {
                Text("إضافة دعاء خاص", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, color = palette.accentGold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("عنوان الدعاء", fontFamily = CairoFontFamily, color = palette.textSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentGold,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )
                    OutlinedTextField(
                        value = newText,
                        onValueChange = { newText = it },
                        label = { Text("نص الدعاء", fontFamily = CairoFontFamily, color = palette.textSecondary) },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentGold,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newText.isNotBlank()) {
                            onAddCustomDua(newTitle.ifBlank { "دعاء خاص" }, newText)
                            newTitle = ""
                            newText = ""
                            selectedTab = 2
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                ) {
                    Text("حفظ", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily, color = palette.textSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbeehScreen(
    items: List<TasbeehEntity>,
    soundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    onBackClick: () -> Unit,
    onIncrement: (TasbeehEntity) -> Unit,
    onReset: (TasbeehEntity) -> Unit,
    onChangeTarget: (TasbeehEntity, Int) -> Unit = { _, _ -> }
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val list = items.ifEmpty { IslamicContentSeed.defaultTasbeeh }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val safeIdx = selectedIdx.coerceIn(0, (list.size - 1).coerceAtLeast(0))
    val active = list[safeIdx]

    var showStatsSheet by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var targetInput by remember(active.target) { mutableStateOf(active.target.toString()) }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(
                title = "",
                onBackClick = onBackClick
            )

            // Huge full-height tappable rounded card matching screenshot
            Surface(
                shape = RoundedCornerShape(34.dp),
                color = palette.cardFillElevated.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.7f)),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .clickable {
                        val willComplete = (active.count + 1) >= active.target.coerceAtLeast(1)
                        if (soundEnabled) SoundEffectsHelper.playTasbeehClick()
                        if (willComplete) {
                            SoundEffectsHelper.vibrateHeavy(context)
                        } else {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            SoundEffectsHelper.vibrateLight(context)
                        }
                        onIncrement(active)
                    }
                    .testTag("tasbeeh_tap_circle")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Big Centered Gold Counter
                    Text(
                        text = active.count.toString(),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 84.sp,
                        color = palette.accentGold,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    // Gold Dhikr Title near bottom
                    Text(
                        text = active.title,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = palette.accentGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 24.dp, vertical = 34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Page indicator (e.g. 2 / 9)
            Text(
                text = "${safeIdx + 1} / ${list.size}",
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Floating bottom capsule: < + ↻ bars volume >
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(
                        onClick = { selectedIdx = if (safeIdx > 0) safeIdx - 1 else list.lastIndex },
                        modifier = Modifier.testTag("tasbeeh_prev")
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "السابق", tint = palette.accentGold)
                    }
                    IconButton(
                        onClick = {
                            targetInput = active.target.toString()
                            showTargetDialog = true
                        },
                        modifier = Modifier.testTag("tasbeeh_target_button")
                    ) {
                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = "تعديل الهدف", tint = palette.accentGold)
                    }
                    IconButton(
                        onClick = { onReset(active) },
                        modifier = Modifier.testTag("tasbeeh_reset")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", tint = palette.accentGold)
                    }
                    IconButton(
                        onClick = { showStatsSheet = true },
                        modifier = Modifier.testTag("tasbeeh_stats")
                    ) {
                        Icon(Icons.Rounded.BarChart, contentDescription = "الإحصائيات", tint = palette.accentGold)
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("tasbeeh_sound_toggle")
                    ) {
                        Icon(
                            if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "الصوت",
                            tint = if (soundEnabled) palette.accentGold else palette.textSecondary
                        )
                    }
                    IconButton(
                        onClick = { selectedIdx = (safeIdx + 1) % list.size },
                        modifier = Modifier.testTag("tasbeeh_next")
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "التالي", tint = palette.accentGold)
                    }
                }
            }
        }
    }

    if (showStatsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStatsSheet = false },
            containerColor = palette.sheetSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "إحصائيات التسابيح",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "المجموع الكلي: ${ArabicUtils.toArabicDigits(list.sumOf { it.totalLifetime })}",
                    fontFamily = CairoFontFamily,
                    fontSize = 14.sp,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                list.forEach { t ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardFill)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(t.title, fontFamily = AmiriFontFamily, fontSize = 18.sp, color = palette.accentGold)
                        Text(
                            "${ArabicUtils.toArabicDigits(t.totalLifetime)} مرة",
                            fontFamily = CairoFontFamily,
                            fontSize = 13.sp,
                            color = palette.textPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showTargetDialog) {
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            containerColor = palette.dialogSurface,
            title = {
                Text("هدف التسبيح", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = palette.accentGold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 99, 100).forEach { preset ->
                            OutlinedButton(
                                onClick = {
                                    onChangeTarget(active, preset)
                                    showTargetDialog = false
                                },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, palette.accentGold)
                            ) {
                                Text(ArabicUtils.toArabicDigits(preset), fontFamily = CairoFontFamily, color = palette.accentGold)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { s -> targetInput = s.filter { it.isDigit() } },
                        label = { Text("هدف مخصص", fontFamily = CairoFontFamily, color = palette.textSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentGold,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = targetInput.toIntOrNull() ?: active.target
                        onChangeTarget(active, parsed.coerceIn(1, 10000))
                        showTargetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                ) {
                    Text("حفظ", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) {
                    Text("إلغاء", fontFamily = CairoFontFamily, color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteAyahEntity>,
    bookmarks: List<BookmarkEntity>,
    onBackClick: () -> Unit,
    onOpenAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onRemoveFavorite: (Int) -> Unit,
    onRemoveBookmark: (Int) -> Unit
) {
    val palette = LocalAppPalette.current
    var tab by remember { mutableIntStateOf(0) }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "المفضلة والعلامات",
                onBackClick = onBackClick
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "الآيات المفضلة (${ArabicUtils.toArabicDigits(favorites.size)})",
                        "العلامات (${ArabicUtils.toArabicDigits(bookmarks.size)})"
                    ).forEachIndexed { idx, label ->
                        val selected = tab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) palette.accentGold else palette.cardFill,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { tab = idx }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (selected) palette.onAccent else palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (tab == 0) {
                if (favorites.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(60.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("لا توجد آيات مفضلة بعد", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = palette.accentGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("اضغط على أيقونة القلب بجانب أي آية أثناء القراءة لحفظها هنا.", fontFamily = CairoFontFamily, color = palette.textSecondary, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(favorites, key = { it.globalNumber }) { fav ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp))
                                    .clickable { onOpenAyah(fav.surahNumber, fav.numberInSurah) },
                                shape = RoundedCornerShape(18.dp),
                                color = palette.cardFill
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "سورة ${fav.surahName} • آية ${ArabicUtils.toArabicDigits(fav.numberInSurah)}",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = palette.accentGold
                                        )
                                        IconButton(onClick = { onRemoveFavorite(fav.globalNumber) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = BookmarkBurgundy)
                                        }
                                    }
                                    Text(
                                        fav.text,
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = 20.sp,
                                        lineHeight = 36.sp,
                                        color = palette.accentGold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                if (bookmarks.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(60.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("لا توجد علامات محفوظة", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = palette.accentGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("افتح تفسير أي آية واضغط «حفظ علامة» للعودة إليها لاحقًا.", fontFamily = CairoFontFamily, color = palette.textSecondary, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bm ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.dp, palette.accentGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                    .clickable { onOpenAyah(bm.surahNumber, bm.ayahNumber) },
                                shape = RoundedCornerShape(18.dp),
                                color = palette.cardFill
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(26.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.label, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = palette.textPrimary)
                                        Text("سورة ${bm.surahName} • آية ${ArabicUtils.toArabicDigits(bm.ayahNumber)}", fontFamily = CairoFontFamily, fontSize = 12.sp, color = palette.textSecondary)
                                    }
                                    IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف العلامة", tint = BookmarkBurgundy)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
