package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.remote.AlAdhanRepository
import com.example.data.remote.CitySearchResult
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.AdhanPreviewPlayer
import com.example.util.ArabicUtils
import kotlinx.coroutines.delay

/**
 * Info dialog matching the user's attached screenshot inside Prayer Times:
 * «تحديد الموقع», «دقة المواقيت», «الإنترنت», «ضبط المواقيت», «تحديث المواقيت», «المصادر», «إغلاق».
 */
@Composable
fun PrayerInfoDialog(
    isRefreshing: Boolean,
    internetStatusText: String,
    onAdjustClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSourcesClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    val gold = palette.accentGold

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = palette.sheetSurface,
            border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("prayer_info_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "تحديد الموقع",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = gold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "يحدد التطبيق موقعك تلقائيًا بعد السماح بإذن الموقع، ويمكنك اختيار المدينة يدويًا. عند السفر، حدّث موقعك للحصول على المواقيت الجديدة.",
                    fontFamily = CairoFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 24.sp,
                    color = palette.textPrimary
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "دقة المواقيت",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = gold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تُحسب المواقيت باستخدام AlAdhan، وقد تختلف عن التقويم الرسمي المحلي. يمكنك تعديل الأوقات بالدقائق من «ضبط المواقيت». يُرجى الرجوع إلى المواقيت الرسمية المعتمدة عند وجود اختلاف.",
                    fontFamily = CairoFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 24.sp,
                    color = palette.textPrimary
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "الإنترنت",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = gold
                    )
                    Text(
                        text = internetStatusText,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.65f))

                // Row 1: ضبط المواقيت
                PrayerInfoActionRow(
                    icon = Icons.Rounded.Tune,
                    label = "ضبط المواقيت",
                    onClick = onAdjustClick,
                    testTag = "prayer_info_adjust_row"
                )
                HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.65f))

                // Row 2: تحديث المواقيت (with live CircularProgressIndicator when fetching)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isRefreshing, onClick = onRefreshClick)
                        .padding(horizontal = 4.dp, vertical = 10.dp)
                        .testTag("prayer_info_refresh_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "تحديث المواقيت",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "تحديث المواقيت",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = palette.textPrimary
                        )
                    }
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            color = palette.textPrimary,
                            strokeWidth = 2.4.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.65f))

                // Row 3: المصادر
                PrayerInfoActionRow(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    label = "المصادر",
                    onClick = onSourcesClick,
                    testTag = "prayer_info_sources_row"
                )

                Spacer(modifier = Modifier.height(18.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, gold.copy(alpha = 0.78f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("prayer_info_close_button")
                    ) {
                        Text(
                            text = "إغلاق",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = gold,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerInfoActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = palette.textPrimary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = palette.textPrimary
        )
    }
}

/**
 * Nested Sources dialog matching the user's attached screenshot:
 * «المصادر», «المواقيت وطرق الحساب: AlAdhan», rounded pill «بحث المدن: Open-Meteo / GeoNames», «إغلاق».
 */
@Composable
fun PrayerSourcesDialog(
    onOpenCitySearch: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    val gold = palette.accentGold

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = palette.sheetSurface,
            border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prayer_sources_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "المصادر",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = gold
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "المواقيت وطرق الحساب: AlAdhan",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardFillElevated,
                    border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenCitySearch)
                        .testTag("prayer_sources_city_search_chip")
                ) {
                    Text(
                        text = "بحث المدن: Open-Meteo /\nGeoNames",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("prayer_sources_close_button")
                    ) {
                        Text(
                            text = "إغلاق",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = gold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Per-prayer minute adjustment dialog («ضبط المواقيت») persisted in AppPreferences.
 */
@Composable
fun PrayerAdjustDialog(
    offsets: Map<String, Int>,
    onChangeOffset: (key: String, newOffset: Int) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    val gold = palette.accentGold

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.sheetSurface,
            border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prayer_adjust_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ضبط المواقيت",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = gold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "عدّل وقت كل صلاة بالدقائق (±٣٠ دقيقة)",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                AlAdhanRepository.PRAYER_ADJUST_LIST.forEach { (key, label) ->
                    val current = (offsets[key] ?: 0).coerceIn(-30, 30)
                    val offsetText = when {
                        current == 0 -> "٠ د"
                        current > 0 -> "+${ArabicUtils.toArabicDigits(current)} د"
                        else -> "-${ArabicUtils.toArabicDigits(-current)} د"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = palette.textPrimary,
                            modifier = Modifier.width(72.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { onChangeOffset(key, (current - 1).coerceAtLeast(-30)) },
                                enabled = current > -30,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, palette.cardBorder, CircleShape)
                                    .testTag("prayer_adj_dec_$key")
                            ) {
                                Icon(
                                    Icons.Rounded.Remove,
                                    contentDescription = "إنقاص دقيقة",
                                    tint = if (current > -30) gold else palette.textSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = offsetText,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = if (current == 0) palette.textSecondary else gold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(56.dp)
                            )
                            IconButton(
                                onClick = { onChangeOffset(key, (current + 1).coerceAtMost(30)) },
                                enabled = current < 30,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, palette.cardBorder, CircleShape)
                                    .testTag("prayer_adj_inc_$key")
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "زيادة دقيقة",
                                    tint = if (current < 30) gold else palette.textSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onResetAll,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("prayer_adj_reset_button")
                    ) {
                        Text(
                            text = "إعادة الضبط",
                            fontFamily = CairoFontFamily,
                            fontSize = 13.sp,
                            color = palette.textSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, gold.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("prayer_adj_close_button")
                    ) {
                        Text(
                            text = "تم",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = gold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * City picker & live Open-Meteo geocoding search sheet with automatic GPS location button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerCitySearchSheet(
    activeCityName: String,
    isLocatingGps: Boolean,
    onRequestGpsLocation: () -> Unit,
    onSelectPresetCity: (Int) -> Unit,
    onSelectSearchCity: (CitySearchResult) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    val gold = palette.accentGold
    var query by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<CitySearchResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        val q = query.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(350)
        searchResults = AlAdhanRepository.searchCities(q)
        isSearching = false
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "اختر المدينة",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = gold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Automatic GPS location button
            Surface(
                shape = RoundedCornerShape(50),
                color = gold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, gold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = !isLocatingGps, onClick = onRequestGpsLocation)
                    .testTag("prayer_gps_locate_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLocatingGps) {
                        CircularProgressIndicator(
                            color = gold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            Icons.Rounded.MyLocation,
                            contentDescription = "تحديد موقعي تلقائيًا",
                            tint = gold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLocatingGps) "جاري تحديد موقعك..." else "تحديد موقعي تلقائيًا (GPS)",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = gold
                    )
                }
            }

            // Live Open-Meteo / GeoNames search box
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "ابحث عن أي مدينة (Open-Meteo)...",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = gold)
                },
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(
                            color = gold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = gold,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    cursorColor = gold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_city_search_input")
            )

            if (query.trim().length >= 2) {
                if (searchResults.isEmpty() && !isSearching) {
                    Text(
                        text = "لم يتم العثور على نتائج. جرّب كتابة اسم مدينة أخرى أو اختر من القائمة بالأسفل.",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.5.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                } else {
                    searchResults.forEachIndexed { idx, city ->
                        val label = listOfNotNull(city.name, city.admin1).joinToString("، ")
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.cardFill,
                            border = BorderStroke(1.dp, palette.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectSearchCity(city) }
                                .testTag("prayer_search_city_$idx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = city.country,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                IslamicCityPresets.forEachIndexed { idx, city ->
                    val selected = city.name == activeCityName
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) palette.cardFillElevated else palette.cardFill,
                        border = BorderStroke(1.dp, if (selected) gold else palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectPresetCity(idx) }
                            .testTag("prayer_city_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = city.name,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) gold else palette.textPrimary
                            )
                            Text(
                                text = city.country,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

/**
 * Compact muezzin selector with bundled audio previews:
 * - Default Muezzin (always active for Dhuhr/Asr/Maghrib/Isha, or all prayers)
 * - Fajr Adhan toggle (plays «الصلاة خير من النوم» specifically at Fajr time)
 */
@Composable
fun AdhanSoundSelectorSection(
    useFajrAdhanAtFajr: Boolean,
    onToggleUseFajrAdhan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val previewPlayer = remember { AdhanPreviewPlayer() }
    val playingKey by previewPlayer.playingKey.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { previewPlayer.release() }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(
            color = palette.cardBorder.copy(alpha = 0.7f),
            thickness = 1.dp,
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = null,
                tint = palette.accentGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "صوت المؤذن",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = palette.accentGold
            )
        }

        // Row 1: Default Muezzin
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.bgMid.copy(alpha = 0.75f),
            border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مفعّل",
                        tint = palette.accentGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "المؤذن الافتراضي",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (useFajrAdhanAtFajr) {
                                "للظهر والعصر والمغرب والعشاء"
                            } else {
                                "لجميع الصلوات الخمس"
                            },
                            fontFamily = CairoFontFamily,
                            fontSize = 10.5.sp,
                            color = palette.textSecondary
                        )
                    }
                }
                val isPlayingDefault = playingKey == "default"
                IconButton(
                    onClick = { previewPlayer.toggle(context, "default", R.raw.adhan_default) },
                    modifier = Modifier.testTag("adhan_preview_default")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isPlayingDefault) palette.accentGold else palette.accentGold.copy(alpha = 0.18f))
                            .border(1.dp, palette.accentGold.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlayingDefault) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlayingDefault) "إيقاف المعاينة" else "تشغيل المؤذن الافتراضي",
                            tint = if (isPlayingDefault) palette.onAccent else palette.accentGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Row 2: Fajr Adhan at Fajr time
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.bgMid.copy(alpha = 0.75f),
            border = BorderStroke(
                1.dp,
                if (useFajrAdhanAtFajr) palette.accentGold.copy(alpha = 0.55f) else palette.cardBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "أذان الفجر في ميعاد الفجر",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "يتضمن «الصلاة خير من النوم»",
                        fontFamily = CairoFontFamily,
                        fontSize = 10.5.sp,
                        color = palette.textSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isPlayingFajr = playingKey == "fajr"
                    IconButton(
                        onClick = { previewPlayer.toggle(context, "fajr", R.raw.adhan_fajr) },
                        modifier = Modifier.testTag("adhan_preview_fajr")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (isPlayingFajr) palette.accentGold else palette.accentGold.copy(alpha = 0.18f))
                                .border(1.dp, palette.accentGold.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingFajr) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlayingFajr) "إيقاف المعاينة" else "تشغيل أذان الفجر",
                                tint = if (isPlayingFajr) palette.onAccent else palette.accentGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Switch(
                        checked = useFajrAdhanAtFajr,
                        onCheckedChange = { onToggleUseFajrAdhan() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onAccent,
                            checkedTrackColor = palette.accentGold,
                            uncheckedThumbColor = palette.textSecondary,
                            uncheckedTrackColor = palette.bgBottom
                        ),
                        modifier = Modifier.testTag("adhan_fajr_switch")
                    )
                }
            }
        }
    }
}

