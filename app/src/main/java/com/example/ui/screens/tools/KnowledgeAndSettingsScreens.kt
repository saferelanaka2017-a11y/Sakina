package com.example.ui.screens.tools

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ReadingStateEntity
import com.example.data.model.GuideStep
import com.example.data.model.NameOfAllah
import com.example.data.model.UmrahPrayersData
import com.example.data.seed.IslamicContentSeed
import com.example.ui.components.VerseNumberMedallion
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.BookmarkBurgundy
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.CustomReminder
import com.example.util.ImageSaveUtils
import kotlinx.coroutines.launch

@Composable
fun NamesOfAllahScreen(onBackClick: () -> Unit) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedName by remember { mutableStateOf<NameOfAllah?>(null) }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(
                title = "أسماء الله الحسنى",
                onBackClick = onBackClick
            )

            Text(
                text = "﴿ وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا ﴾",
                fontFamily = AmiriQuranFontFamily,
                fontSize = 20.sp,
                color = palette.accentGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Text(
                text = "سورة الأعراف — الآية ١٨٠",
                fontFamily = CairoFontFamily,
                fontSize = 11.5.sp,
                color = palette.textSecondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(IslamicContentSeed.namesOfAllah, key = { it.number }) { item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.cardFill,
                        border = BorderStroke(0.75.dp, palette.cardBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedName = item }
                            .testTag("name_allah_${item.number}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Text(
                                text = item.name,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = palette.accentGold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text(
                text = "«إِنَّ لِلَّهِ تِسْعَةً وَتِسْعِينَ اسْمًا، مَنْ أَحْصَاهَا دَخَلَ الْجَنَّةَ»",
                fontFamily = AmiriFontFamily,
                fontSize = 14.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            val bmp = ImageSaveUtils.renderNamesPosterBitmap(
                                context,
                                IslamicContentSeed.namesOfAllah.map { it.name }
                            )
                            ImageSaveUtils.saveBitmapToGallery(context, bmp, "names_of_allah")
                            bmp.recycle()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("names_save_image")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ الصورة", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val bmp = ImageSaveUtils.renderNamesPosterBitmap(
                                context,
                                IslamicContentSeed.namesOfAllah.map { it.name }
                            )
                            ImageSaveUtils.shareBitmapAsPng(context, bmp, "مشاركة أسماء الله الحسنى")
                            bmp.recycle()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.accentGold),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("names_share_image")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة", fontFamily = CairoFontFamily, color = palette.accentGold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    selectedName?.let { item ->
        AlertDialog(
            onDismissRequest = { selectedName = null },
            containerColor = palette.dialogSurface,
            title = {
                Text(
                    text = item.name,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = item.meaning,
                    fontFamily = CairoFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedName = null }) {
                    Text("إغلاق", fontFamily = CairoFontFamily, color = palette.accentGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun RuqyahScreen(onBackClick: () -> Unit) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "الرقية الشرعية",
                onBackClick = onBackClick
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(IslamicContentSeed.ruqyahItems, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardFill
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = palette.accentGold
                                )
                                Text(
                                    text = item.repeatHint,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                            HorizontalDivider(
                                color = palette.cardBorder,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            Text(
                                text = item.text,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 36.sp,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            val pairs = IslamicContentSeed.ruqyahItems.take(5).map { it.text to "${it.title} • ${it.repeatHint}" }
                            val bmp = ImageSaveUtils.renderTextPosterBitmap(context, "الرقية الشرعية", pairs)
                            ImageSaveUtils.saveBitmapToGallery(context, bmp, "ruqyah")
                            bmp.recycle()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ الصورة", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val pairs = IslamicContentSeed.ruqyahItems.take(5).map { it.text to "${it.title} • ${it.repeatHint}" }
                            val bmp = ImageSaveUtils.renderTextPosterBitmap(context, "الرقية الشرعية", pairs)
                            ImageSaveUtils.shareBitmapAsPng(context, bmp, "مشاركة الرقية الشرعية")
                            bmp.recycle()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.accentGold),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة", fontFamily = CairoFontFamily, color = palette.accentGold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Prayer Hub matching attached screenshot: 3 large pill cards
 * (الصلوات الخمس، صلاة الاستخارة، التشهد)
 */
@Composable
fun PrayerGuideHubScreen(onBackClick: () -> Unit) {
    val palette = LocalAppPalette.current
    var activeSection by remember { mutableIntStateOf(-1) }

    when (activeSection) {
        0 -> GuideStepsScreen(
            title = "الصلوات الخمس",
            subtitle = "تعليم صفة الصلاة والوضوء خطوة بخطوة",
            steps = IslamicContentSeed.prayerGuide,
            onBackClick = { activeSection = -1 }
        )
        1 -> DetailTextGuideScreen(
            title = "صلاة الاستخارة",
            bodyTitle = "دعاء صلاة الاستخارة",
            bodyText = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ، وَتَعْلَمُ وَلَا أَعْلَمُ، وَأَنْتَ عَلَّامُ الْغُيُوبِ، اللَّهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ خَيْرٌ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاقْدُرْهُ لِي وَيَسِّرْهُ لِي ثُمَّ بَارِكْ لِي فِيهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هَذَا الْأَمْرَ شَرٌّ لِي فِي دِينِي وَمَعَاشِي وَعَاقِبَةِ أَمْرِي فَاصْرِفْهُ عَنِّي وَاصْرِفْنِي عَنْهُ، وَاقْدُرْ لِي الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِي بِهِ.",
            source = "رواه البخاري • تُصلّى ركعتين من غير الفريضة ثم يُدعى بهذا الدعاء",
            onBackClick = { activeSection = -1 }
        )
        2 -> DetailTextGuideScreen(
            title = "التشهد",
            bodyTitle = "التشهد والصلاة الإبراهيمية",
            bodyText = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ.\n\nاللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ.",
            source = "متفق عليه",
            onBackClick = { activeSection = -1 }
        )
        else -> MidnightNavyBackground {
            Column(
                modifier = Modifier.fillMaxSize().navigationBarsPadding()
            ) {
                MidnightTopBar(title = "الصلاة", onBackClick = onBackClick)
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HubPillCard(
                        title = "الصلوات الخمس",
                        icon = Icons.Rounded.FormatListNumbered,
                        onClick = { activeSection = 0 },
                        testTag = "prayer_hub_five"
                    )
                    HubPillCard(
                        title = "صلاة الاستخارة",
                        icon = Icons.Rounded.NightsStay,
                        onClick = { activeSection = 1 },
                        testTag = "prayer_hub_istikharah"
                    )
                    HubPillCard(
                        title = "التشهد",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        onClick = { activeSection = 2 },
                        testTag = "prayer_hub_tashahhud"
                    )
                }
            }
        }
    }
}

/**
 * Hajj & Umrah Hub: 3 large cards (مناسك العمرة، الطواف والسعي، مناسك الحج)
 * Includes interactive persisted 7-round Tawaf & Sa'i tracker!
 */
@Composable
fun HajjUmrahHubScreen(
    umrahPrayers: UmrahPrayersData? = null,
    tawafRoundsDone: Set<Int> = emptySet(),
    saiRoundsDone: Set<Int> = emptySet(),
    onToggleRound: (isSai: Boolean, round: Int) -> Unit = { _, _ -> },
    onResetRounds: (isSai: Boolean) -> Unit = {},
    onBackClick: () -> Unit
) {
    var activeSection by remember { mutableIntStateOf(-1) }
    var trackerIsSai by remember { mutableStateOf(false) }

    when (activeSection) {
        0 -> GuideStepsScreen(
            title = "مناسك العمرة",
            subtitle = "خطوات العمرة بالترتيب",
            steps = IslamicContentSeed.hajjGuide.filter { it.category.contains("عمرة") || it.number <= 4 }
                .ifEmpty { IslamicContentSeed.hajjGuide },
            onBackClick = { activeSection = -1 }
        )
        1 -> TawafSaiTrackerScreen(
            isSai = trackerIsSai,
            onSwitchMode = { trackerIsSai = it },
            umrahPrayers = umrahPrayers,
            tawafRoundsDone = tawafRoundsDone,
            saiRoundsDone = saiRoundsDone,
            onToggleRound = onToggleRound,
            onResetRounds = onResetRounds,
            onBackClick = { activeSection = -1 }
        )
        2 -> GuideStepsScreen(
            title = "مناسك الحج",
            subtitle = "دليل المناسك خطوة بخطوة",
            steps = IslamicContentSeed.hajjGuide,
            onBackClick = { activeSection = -1 }
        )
        else -> MidnightNavyBackground {
            Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
                MidnightTopBar(title = "الحج والعمرة", onBackClick = onBackClick)
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HubPillCard(
                        title = "مناسك العمرة",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        onClick = { activeSection = 0 },
                        testTag = "hajj_hub_umrah"
                    )
                    HubPillCard(
                        title = "الطواف والسعي",
                        icon = Icons.Rounded.Refresh,
                        onClick = { activeSection = 1 },
                        testTag = "hajj_hub_tawaf_sai"
                    )
                    HubPillCard(
                        title = "مناسك الحج",
                        icon = Icons.Rounded.Mosque,
                        onClick = { activeSection = 2 },
                        testTag = "hajj_hub_hajj"
                    )
                }
            }
        }
    }
}

@Composable
private fun HubPillCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.cardFill,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(icon, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(26.dp))
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = palette.accentGold
                )
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = null,
                tint = palette.accentGold,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun TawafSaiTrackerScreen(
    isSai: Boolean,
    onSwitchMode: (Boolean) -> Unit,
    umrahPrayers: UmrahPrayersData?,
    tawafRoundsDone: Set<Int>,
    saiRoundsDone: Set<Int>,
    onToggleRound: (isSai: Boolean, round: Int) -> Unit,
    onResetRounds: (isSai: Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val activeSet = if (isSai) saiRoundsDone else tawafRoundsDone
    val roundsPrayers = if (isSai) umrahPrayers?.saiRounds else umrahPrayers?.tawafRounds
    val roundHeaders = if (isSai) IslamicContentSeed.saiRounds else IslamicContentSeed.tawafRounds

    MidnightNavyBackground {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            MidnightTopBar(
                title = "الطواف والسعي",
                onBackClick = onBackClick,
                trailingContent = {
                    IconButton(onClick = { onResetRounds(isSai) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة ضبط الأشواط", tint = palette.accentGold)
                    }
                }
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(false to "الطواف (${ArabicUtils.toArabicDigits(tawafRoundsDone.size)}/٧)", true to "السعي (${ArabicUtils.toArabicDigits(saiRoundsDone.size)}/٧)").forEach { (mode, label) ->
                        val selected = isSai == mode
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) palette.accentGold else palette.cardFill,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSwitchMode(mode) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = if (selected) palette.onAccent else palette.textSecondary)
                            }
                        }
                    }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items((1..7).toList()) { round ->
                    val done = round in activeSet
                    val prayerText = roundsPrayers?.getOrNull(round - 1)?.firstOrNull()?.text
                        ?: roundHeaders.getOrNull(round - 1)?.dua.orEmpty()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardFill,
                        border = BorderStroke(if (done) 1.5.dp else 1.dp, if (done) palette.accentGold else palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onToggleRound(isSai, round) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الشوط ${ArabicUtils.toArabicDigits(round)}",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = palette.accentGold
                                )
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = if (done) "مكتمل" else "غير مكتمل",
                                    tint = if (done) palette.accentGold else palette.cardBorder
                                )
                            }
                            if (prayerText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = prayerText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 30.sp,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailTextGuideScreen(
    title: String,
    bodyTitle: String,
    bodyText: String,
    source: String,
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    MidnightNavyBackground {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            MidnightTopBar(title = title, onBackClick = onBackClick)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(bodyTitle, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.accentGold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(bodyText, fontFamily = AmiriFontFamily, fontSize = 21.sp, lineHeight = 38.sp, color = palette.textPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(source, fontFamily = CairoFontFamily, fontSize = 12.sp, color = palette.textSecondary)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(bodyText))
                        Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.accentGold),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("نسخ", fontFamily = CairoFontFamily, color = palette.accentGold)
                }
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "$bodyTitle\n\n$bodyText\n\n$source")
                        }
                        context.startActivity(Intent.createChooser(intent, "مشاركة"))
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GuideStepsScreen(
    title: String,
    subtitle: String,
    steps: List<GuideStep>,
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    MidnightNavyBackground {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            MidnightTopBar(title = title, onBackClick = onBackClick)
            Text(
                text = subtitle,
                fontFamily = CairoFontFamily,
                fontSize = 12.5.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(steps, key = { it.number }) { step ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardFill
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            VerseNumberMedallion(number = step.number, size = 34.dp, textColor = palette.accentGold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(step.category, fontFamily = CairoFontFamily, fontSize = 11.sp, color = palette.accentGold, fontWeight = FontWeight.Bold)
                                Text(step.title, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = palette.textPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(step.description, fontFamily = CairoFontFamily, fontSize = 13.5.sp, lineHeight = 22.sp, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NearbyMosquesScreen(onBackClick: () -> Unit) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    MidnightNavyBackground {
        Column(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(title = "المساجد القريبة", onBackClick = onBackClick)
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(104.dp).border(2.dp, palette.accentGold, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = palette.cardFill
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Mosque, contentDescription = "مسجد", tint = palette.accentGold, modifier = Modifier.size(52.dp))
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "الوصول السريع إلى أقرب مسجد",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "اضغط الزر أدناه لفتح الخرائط وعرض المساجد القريبة من موقعك الحالي مع اتجاهات الوصول.",
                    fontFamily = CairoFontFamily,
                    fontSize = 14.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val uri = Uri.parse("geo:0,0?q=mosque")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=mosque")))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                ) {
                    Icon(Icons.Rounded.Mosque, contentDescription = null, tint = palette.onAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("فتح الخرائط والبحث عن المساجد", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

