package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.ReadingStateEntity
import com.example.data.model.AvailableReciters
import com.example.data.model.AvailableTafsirEditions
import com.example.ui.components.ThemedAppIconBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.paletteForTheme
import com.example.util.AppThemeMode
import com.example.util.ArabicUtils

private val SupportedLanguages = listOf(
    "ar" to "العربية",
    "en" to "English",
    "fr" to "Français",
    "tr" to "Türkçe",
    "ur" to "اردو",
    "id" to "Bahasa Indonesia",
    "ms" to "Bahasa Melayu",
    "fa" to "فارسی",
    "bn" to "বাংলা"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    readingState: ReadingStateEntity,
    hijriDayOffset: Int,
    selectedCountryName: String? = null,
    appThemeMode: AppThemeMode,
    selectedLanguageCode: String = "ar",
    onBackClick: () -> Unit,
    onSelectTafsir: (String) -> Unit,
    onSelectReciter: (String) -> Unit,
    onSelectLanguage: (String) -> Unit = {},
    onFontSizeChange: (Float) -> Unit,
    onToggleNightReader: () -> Unit,
    onAdjustHijriOffset: (Int) -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenIconPicker: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSources: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenContact: () -> Unit = {},
    onOpenStorage: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    var showHijriSheet by remember { mutableStateOf(false) }
    var showReadingSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = if (selectedLanguageCode == "en") "Settings" else "الإعدادات",
                onBackClick = onBackClick,
                backTestTag = "settings_back_button"
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SettingsPillRow(
                        icon = Icons.Rounded.Verified,
                        label = "المصادر والحقوق",
                        onClick = onOpenSources,
                        testTag = "settings_sources_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Outlined.Notifications,
                        label = "الصوت والإشعارات",
                        onClick = onOpenNotifications,
                        testTag = "settings_notifications_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Rounded.FormatSize,
                        label = "إعدادات القراءة والتفسير",
                        trailingText = ArabicUtils.toArabicDigits(readingState.fontSizeSp.toInt()),
                        onClick = { showReadingSheet = true },
                        testTag = "settings_reading_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Rounded.Language,
                        label = "اللغة",
                        trailingText = SupportedLanguages.firstOrNull { it.first == selectedLanguageCode }?.second ?: "العربية",
                        onClick = { showLanguageSheet = true },
                        testTag = "settings_language_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Outlined.Palette,
                        label = "تغيير المظهر",
                        onClick = onOpenThemePicker,
                        testTag = "settings_theme_button",
                        trailingBadge = {
                            ThemePreviewSwatch(mode = appThemeMode)
                        }
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Rounded.Apps,
                        label = "تغيير أيقونة التطبيق",
                        onClick = onOpenIconPicker,
                        testTag = "settings_icon_button",
                        trailingBadge = {
                            ThemedAppIconBadge(
                                presetIndex = readingState.selectedIconIndex,
                                size = 40.dp,
                                showLabel = false,
                                cornerRadius = 11.dp
                            )
                        }
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Outlined.Info,
                        label = "عن التطبيق",
                        onClick = onOpenAbout,
                        testTag = "settings_about_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Outlined.SdStorage,
                        label = "إدارة التخزين",
                        onClick = onOpenStorage,
                        testTag = "settings_storage_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Outlined.CalendarMonth,
                        label = "تعديل التاريخ الهجري",
                        trailingText = if (hijriDayOffset == 0) null else ArabicUtils.formatHijriOffsetLabel(hijriDayOffset),
                        onClick = { showHijriSheet = true },
                        testTag = "settings_hijri_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Outlined.MailOutline,
                        label = "تواصل معنا",
                        onClick = onOpenContact,
                        testTag = "settings_contact_button"
                    )
                }
                item {
                    SettingsPillRow(
                        icon = Icons.Rounded.Share,
                        label = "شارك التطبيق",
                        onClick = { shareElMushafApp(context) },
                        testTag = "settings_share_button"
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الإصدار ${BuildConfig.VERSION_NAME}",
                        fontFamily = CairoFontFamily,
                        fontSize = 14.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }
        }
    }

    if (showHijriSheet) {
        HijriDateAdjustSheet(
            dayOffset = hijriDayOffset,
            selectedCountryName = selectedCountryName,
            onOffsetChange = onAdjustHijriOffset,
            onDismiss = { showHijriSheet = false }
        )
    }

    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.sheetSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 14.dp, bottom = 6.dp)
                        .size(width = 48.dp, height = 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.accentGold)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 12.dp)
                    .padding(bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "اختر اللغة",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                )
                SupportedLanguages.forEach { (code, name) ->
                    val selected = selectedLanguageCode == code
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onSelectLanguage(code)
                                showLanguageSheet = false
                            }
                            .testTag("lang_option_$code"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) palette.accentGold else palette.cardFill,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) palette.accentGold else palette.cardBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                fontFamily = CairoFontFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = if (selected) palette.onAccent else palette.accentGoldBright,
                                textAlign = TextAlign.Center
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "مختار",
                                    tint = palette.onAccent,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReadingSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReadingSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.sheetSurface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 14.dp, bottom = 6.dp)
                        .size(width = 48.dp, height = 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.accentGold)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "إعدادات القراءة والتفسير",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "حجم خط الآيات: ${ArabicUtils.toArabicDigits(readingState.fontSizeSp.toInt())}",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentGold
                        )
                        Slider(
                            value = readingState.fontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 18f..36f,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accentGold,
                                activeTrackColor = palette.accentGoldSoft,
                                inactiveTrackColor = palette.cardBorder
                            )
                        )
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = readingState.fontSizeSp.sp,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الوضع الليلي في المصحف",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentGold
                            )
                            Text(
                                text = "خلفية داكنة مريحة للعين ليلًا",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                        Switch(
                            checked = readingState.nightModeReader,
                            onCheckedChange = { onToggleNightReader() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.onAccent,
                                checkedTrackColor = palette.accentGold
                            )
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "التفسير الافتراضي",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentGold
                        )
                        AvailableTafsirEditions.forEach { edition ->
                            val selected = readingState.preferredTafsirId == edition.id
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTafsir(edition.id) },
                                label = {
                                    Text(
                                        "${edition.labelArabic} — ${edition.author}",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.5.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentGold,
                                    selectedLabelColor = palette.onAccent,
                                    labelColor = palette.textPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "القارئ الافتراضي",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentGold
                        )
                        AvailableReciters.forEach { reciter ->
                            val selected = readingState.preferredReciterId == reciter.id
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectReciter(reciter.id) },
                                label = {
                                    Text(
                                        reciter.nameArabic,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 13.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accentGold,
                                    selectedLabelColor = palette.onAccent,
                                    labelColor = palette.textPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPillRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    trailingText: String? = null,
    trailingBadge: (@Composable () -> Unit)? = null
) {
    val palette = LocalAppPalette.current
    val fg = if (palette.isDark) palette.accentGold else palette.textPrimary
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(50),
        color = palette.cardFill.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.5.sp,
                color = fg,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            if (trailingBadge != null) {
                trailingBadge()
            } else {
                if (!trailingText.isNullOrBlank()) {
                    Text(
                        text = trailingText,
                        fontFamily = CairoFontFamily,
                        fontSize = 13.5.sp,
                        color = fg.copy(alpha = 0.85f),
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = fg.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ThemePreviewSwatch(mode: AppThemeMode) {
    val p = paletteForTheme(mode)
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(p.bgTop, p.hexTop, p.bgBottom)))
            .border(1.2.dp, p.accentGoldSoft.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
    )
}
