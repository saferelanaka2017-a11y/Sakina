package com.example.ui.screens.surahs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SurahInfo
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils

@Composable
fun SurahListScreen(
    surahs: List<SurahInfo>,
    onBackClick: () -> Unit,
    onSurahClick: (Int) -> Unit,
    onPlaySurahClick: (SurahInfo) -> Unit,
    onVoiceSearchClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    var filterQuery by remember { mutableStateOf("") }

    val filteredSurahs by remember(filterQuery, surahs) {
        derivedStateOf {
            val norm = ArabicUtils.normalizeForSearch(filterQuery)
            surahs.filter { s ->
                norm.isEmpty() ||
                    ArabicUtils.normalizeForSearch(s.nameArabic).contains(norm) ||
                    s.nameEnglish.contains(filterQuery, ignoreCase = true) ||
                    s.number.toString() == norm
            }
        }
    }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "فهرس السور",
                onBackClick = onBackClick,
                backTestTag = "surah_list_back"
            )

            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .testTag("surah_filter_input"),
                placeholder = {
                    Text(
                        "ابحث عن سورة...",
                        fontFamily = CairoFontFamily,
                        fontSize = 14.5.sp,
                        color = palette.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accentGold)
                },
                trailingIcon = {
                    if (filterQuery.isNotEmpty()) {
                        IconButton(onClick = { filterQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = palette.accentGold)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.cardFill,
                    unfocusedContainerColor = palette.cardFill,
                    focusedBorderColor = palette.accentGold,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                )
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    SurahPillRow(
                        surah = surah,
                        onClick = { onSurahClick(surah.number) },
                        onPlayClick = { onPlaySurahClick(surah) }
                    )
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun SurahPillRow(
    surah: SurahInfo,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val fg = if (palette.isDark) palette.accentGold else palette.textPrimary
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("surah_item_${surah.number}"),
        shape = RoundedCornerShape(50),
        color = palette.cardFill.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ArabicUtils.toArabicDigits(surah.number),
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = palette.accentGoldSoft,
                modifier = Modifier.width(34.dp),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = surah.nameArabic,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = fg,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onPlayClick,
                modifier = Modifier.testTag("surah_play_${surah.number}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = "استماع لسورة ${surah.nameArabic}",
                    tint = fg.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = null,
                tint = fg.copy(alpha = 0.8f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
