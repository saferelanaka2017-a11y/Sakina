package com.example.ui.screens.reader

import android.content.Intent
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteAyahEntity
import com.example.data.model.AvailableReciters
import com.example.data.model.AvailableTafsirEditions
import com.example.data.model.AyahItem
import com.example.data.model.ReciterInfo
import com.example.data.seed.SurahCatalog
import com.example.ui.components.VerseNumberMedallion
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.BookmarkBurgundy
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderBackgroundSheet(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.sheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "خلفيات المصحف (${ArabicUtils.toArabicDigits(ReaderBgPresets.size)} لونًا)",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.accentGold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "اضغط على زر الألوان للتنقل بينها، أو اضغط مطولًا لاختيار مباشر",
                fontFamily = CairoFontFamily,
                fontSize = 11.5.sp,
                color = palette.textSecondary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 340.dp, max = 420.dp)
            ) {
                itemsIndexed(ReaderBgPresets) { idx, preset ->
                    val selected = idx == selectedIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelect(idx)
                                onDismiss()
                            }
                            .padding(4.dp)
                            .testTag("reader_bg_preset_$idx")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(preset.bg)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) palette.accentGold else palette.cardBorder,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "محدد",
                                    tint = if (preset.isDark) palette.accentGold else preset.text,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.nameArabic,
                            fontFamily = CairoFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp,
                            color = if (selected) palette.accentGold else palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSurahPickerSheet(
    currentSurahNumber: Int,
    onSelectSurah: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val normQ = ArabicUtils.normalizeForSearch(query)
        if (normQ.isBlank()) SurahCatalog.all
        else SurahCatalog.all.filter {
            ArabicUtils.normalizeForSearch(it.nameArabic).contains(normQ) ||
                it.number.toString() == normQ ||
                it.nameEnglish.contains(query.trim(), ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.sheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "اختر السورة",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.accentGold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                textAlign = TextAlign.Center
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        "ابحث باسم السورة أو رقمها...",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accentGold)
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accentGold,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedContainerColor = palette.cardFill,
                    unfocusedContainerColor = palette.cardFill,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filtered, key = { it.number }) { surah ->
                    val isCurrent = surah.number == currentSurahNumber
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onSelectSurah(surah.number)
                                onDismiss()
                            }
                            .testTag("reader_sheet_surah_${surah.number}"),
                        shape = RoundedCornerShape(50),
                        color = if (isCurrent) palette.cardFillElevated else palette.cardFill,
                        border = BorderStroke(1.dp, if (isCurrent) palette.accentGold else palette.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${ArabicUtils.toArabicDigits(surah.number)}. سورة ${surah.nameArabic}",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = if (isCurrent) palette.accentGold else palette.textPrimary
                            )
                            Text(
                                text = "ص ${ArabicUtils.toArabicDigits(surah.startPage)} • ${ArabicUtils.toArabicDigits(surah.ayahCount)} آية",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.5.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderReciterPickerSheet(
    activeReciter: ReciterInfo,
    onSelectReciter: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.sheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "اختر القارئ",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.accentGold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            AvailableReciters.forEach { reciter ->
                val selected = reciter.id == activeReciter.id
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onSelectReciter(reciter.id)
                            onDismiss()
                        }
                        .testTag("reader_reciter_${reciter.id}"),
                    shape = RoundedCornerShape(50),
                    color = if (selected) palette.cardFillElevated else palette.cardFill,
                    border = BorderStroke(1.dp, if (selected) palette.accentGold else palette.cardBorder)
                ) {
                    Text(
                        text = reciter.nameArabic,
                        fontFamily = CairoFontFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                        color = if (selected) palette.accentGold else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderPageJumpSheet(
    currentPage: Int,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    var input by remember { mutableStateOf(currentPage.toString()) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.sheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "الانتقال إلى صفحة",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.accentGold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.length <= 3) input = it.filter(Char::isDigit) },
                    label = { Text("رقم الصفحة (١ - ٦٠٤)", fontFamily = CairoFontFamily) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accentGold,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val p = (input.toIntOrNull() ?: currentPage).coerceIn(1, 604)
                        onJumpToPage(p)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("انتقال", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "الانتقال السريع للأجزاء",
                fontFamily = CairoFontFamily,
                fontSize = 12.5.sp,
                color = palette.textSecondary,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(220.dp)
            ) {
                itemsIndexed(QuranPageMeta.JUZ_START_PAGES.toList()) { idx, startPage ->
                    val juzNum = idx + 1
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onJumpToPage(startPage)
                                onDismiss()
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = ArabicUtils.toArabicDigits(juzNum),
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = palette.accentGold
                            )
                            Text(
                                text = "ص ${ArabicUtils.toArabicDigits(startPage)}",
                                fontFamily = CairoFontFamily,
                                fontSize = 9.5.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderTafsirSheet(
    ayah: AyahItem,
    surahName: String,
    selectedTafsirEditionId: String,
    isFavorite: Boolean,
    isBookmarked: Boolean,
    onDismiss: () -> Unit,
    onSwitchTafsirEdition: (String) -> Unit,
    onPlayAyahInMuallim: (AyahItem) -> Unit,
    onSpeakTafsir: (String, Int, String) -> Unit,
    onToggleFavorite: (AyahItem, String) -> Unit,
    onToggleBookmark: (AyahItem) -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.sheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "سورة $surahName - آية ${ArabicUtils.toArabicDigits(ayah.numberInSurah)}",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = palette.accentGold
                )
                VerseNumberMedallion(number = ayah.numberInSurah, size = 32.dp, textColor = palette.textPrimary)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = ayah.text,
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 40.sp,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "اختر التفسير:",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AvailableTafsirEditions.forEach { edition ->
                    val selected = selectedTafsirEditionId == edition.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSwitchTafsirEdition(edition.id) },
                        label = {
                            Text(
                                edition.labelArabic,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accentGold,
                            selectedLabelColor = palette.onAccent,
                            containerColor = palette.cardFill,
                            labelColor = palette.textPrimary
                        ),
                        modifier = Modifier.testTag("tafsir_edition_${edition.id}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.cardFillElevated,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Text(
                    text = ayah.tafsir.ifBlank { "جاري جلب التفسير..." },
                    fontFamily = CairoFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 25.sp,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onPlayAyahInMuallim(ayah)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tafsir_listen_ayah"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.cardFillElevated),
                    border = BorderStroke(1.dp, palette.accentGold),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("المصحف المعلم", fontFamily = CairoFontFamily, color = palette.accentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onSpeakTafsir(surahName, ayah.numberInSurah, ayah.tafsir) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tafsir_listen_explanation"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("سماع التفسير", fontFamily = CairoFontFamily, color = palette.onAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = { onToggleFavorite(ayah, surahName) }) {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = if (isFavorite) BookmarkBurgundy else palette.accentGold
                    )
                }
                IconButton(
                    onClick = { onToggleBookmark(ayah) },
                    modifier = Modifier.testTag("tafsir_save_bookmark")
                ) {
                    Icon(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "حفظ علامة",
                        tint = palette.accentGold
                    )
                }
                IconButton(onClick = {
                    val content = "${ayah.text}\n[سورة $surahName - آية ${ayah.numberInSurah}]\n\nالتفسير: ${ayah.tafsir}"
                    clipboard.setText(AnnotatedString(content))
                }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الآية", tint = palette.accentGold)
                }
                IconButton(onClick = {
                    val shareText = "﴿ ${ayah.text} ﴾\n[سورة $surahName - آية ${ayah.numberInSurah}]\n\nالتفسير:\n${ayah.tafsir}"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة الآية والتفسير"))
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة الآية", tint = palette.accentGold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuallimAudioOptionsSheet(
    playbackSpeed: Float,
    repeatCount: Int,
    onSelectSpeed: (Float) -> Unit,
    onSelectRepeat: (Int) -> Unit,
    onOpenTafsir: () -> Unit,
    onSwitchToReadingMode: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.sheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "خيارات التلاوة",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.accentGold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Text("سرعة التلاوة", fontFamily = CairoFontFamily, fontSize = 13.sp, color = palette.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0.75f to "٠.٧٥×", 1.0f to "١×", 1.25f to "١.٢٥×", 1.5f to "١.٥×").forEach { (speed, label) ->
                    val active = kotlin.math.abs(playbackSpeed - speed) < 0.05f
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) palette.accentGold else palette.cardFill,
                        border = BorderStroke(1.dp, if (active) palette.accentGold else palette.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectSpeed(speed) }
                    ) {
                        Text(
                            text = label,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (active) palette.onAccent else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Text("تكرار كل آية", fontFamily = CairoFontFamily, fontSize = 13.sp, color = palette.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (1..3).forEach { count ->
                    val active = repeatCount == count
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) palette.accentGold else palette.cardFill,
                        border = BorderStroke(1.dp, if (active) palette.accentGold else palette.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectRepeat(count) }
                    ) {
                        Text(
                            text = "${ArabicUtils.toArabicDigits(count)}×",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (active) palette.onAccent else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenTafsir()
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تفسير الآية الحالية", fontFamily = CairoFontFamily, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    onDismiss()
                    onSwitchToReadingMode()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.cardFillElevated),
                border = BorderStroke(1.dp, palette.cardBorder),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("العودة لوضع القراءة فقط", fontFamily = CairoFontFamily, color = palette.accentGold, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuallimSettingsSheet(
    fontSizeSp: Float,
    readerBold: Boolean,
    dimOthers: Boolean,
    autoAdvance: Boolean,
    isDarkPage: Boolean,
    onFontSizeChange: (Float) -> Unit,
    onToggleBold: () -> Unit,
    onToggleDimOthers: () -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onToggleNightPage: () -> Unit,
    onOpenBgSheet: () -> Unit,
    onSwitchToReadingMode: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.sheetSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إعدادات المصحف المعلم",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.accentGold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("حجم الخط", fontFamily = CairoFontFamily, fontSize = 14.sp, color = palette.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { onFontSizeChange((fontSizeSp - 2f).coerceAtLeast(MIN_MUSHAF_FONT_SP)) }) {
                        Text("a-", fontFamily = CairoFontFamily, color = palette.accentGold)
                    }
                    Text(ArabicUtils.toArabicDigits(fontSizeSp.toInt()), fontFamily = CairoFontFamily, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { onFontSizeChange((fontSizeSp + 2f).coerceAtMost(MAX_MUSHAF_FONT_SP)) }) {
                        Text("A+", fontFamily = CairoFontFamily, color = palette.accentGold)
                    }
                }
            }

            SettingSwitchRow("خط عريض", readerBold, onToggleBold)
            SettingSwitchRow("تعتيم باقي الآيات", dimOthers, onToggleDimOthers)
            SettingSwitchRow("الانتقال التلقائي للآية التالية", autoAdvance, onToggleAutoAdvance)
            SettingSwitchRow("صفحة داكنة (ليلي)", isDarkPage, onToggleNightPage)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenBgSheet()
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.7f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("لون الصفحة", fontFamily = CairoFontFamily, color = palette.textPrimary)
                }
                Button(
                    onClick = {
                        onDismiss()
                        onSwitchToReadingMode()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("وضع القراءة", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = CairoFontFamily, fontSize = 14.sp, color = palette.textPrimary)
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accentGold
            )
        )
    }
}
