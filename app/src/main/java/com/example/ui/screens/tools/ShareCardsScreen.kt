package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ShareCardEntry
import com.example.data.model.ShareCardsData
import com.example.data.seed.IslamicContentSeed
import com.example.ui.screens.reader.FourQuadrantSwatch
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.BookmarkBurgundy
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.ShareCardPalettes
import com.example.util.ShareCardRenderer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardsScreen(
    signature: String,
    favoriteCardIds: Set<String> = emptySet(),
    onToggleFavoriteCard: (String) -> Unit = {},
    onSignatureChange: (String) -> Unit,
    onBackClick: () -> Unit,
    shareCardsData: ShareCardsData? = null
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedBg by remember { mutableIntStateOf(0) }
    var selectedSection by remember { mutableStateOf("all") }
    var selectedTopic by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isSquare by remember { mutableStateOf(false) }
    var isSavingOrSharing by remember { mutableStateOf(false) }

    var showBgSheet by remember { mutableStateOf(false) }
    var showSectionSheet by remember { mutableStateOf(false) }
    var showTopicSheet by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }

    val allEntries = remember(shareCardsData) {
        if (shareCardsData != null && shareCardsData.items.isNotEmpty()) {
            shareCardsData.items
        } else {
            IslamicContentSeed.shareCards.map { item ->
                ShareCardEntry(
                    id = "seed_${item.id}",
                    section = "ayah",
                    kind = "ayah",
                    topics = emptyList(),
                    text = item.verseText,
                    source = item.surahRef,
                    grade = null,
                    header = null
                )
            }
        }
    }

    val fridayIds = shareCardsData?.fridayIds.orEmpty()
    val topics = shareCardsData?.topics.orEmpty()

    val sections = remember {
        listOf(
            "all" to "الكل",
            "fav" to "المفضلة",
            "friday" to "الجمعة",
            "ayah" to "آيات",
            "dua" to "أدعية",
            "hadith" to "أحاديث",
            "ramadan" to "رمضان",
            "eid" to "العيد"
        )
    }

    val filteredEntries = remember(allEntries, fridayIds, favoriteCardIds, selectedSection, selectedTopic, searchQuery) {
        val bySection = when (selectedSection) {
            "fav" -> allEntries.filter { it.id in favoriteCardIds }
            "friday" -> allEntries.filter { it.id in fridayIds }
            "all" -> allEntries
            else -> allEntries.filter { it.section == selectedSection }
        }
        val byTopic = if (selectedTopic.isNullOrBlank()) bySection else bySection.filter { selectedTopic in it.topics }
        if (searchQuery.isBlank()) byTopic
        else {
            val q = searchQuery.trim()
            byTopic.filter { it.text.contains(q) || it.source.contains(q) }
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (filteredEntries.size - 1).coerceAtLeast(0))
    val currentCard = filteredEntries.getOrNull(safeIndex)
    val cardPalette = ShareCardPalettes[selectedBg.coerceIn(0, ShareCardPalettes.lastIndex)]
    val isFav = currentCard != null && currentCard.id in favoriteCardIds

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MidnightTopBar(
                title = "بطاقات للمشاركة",
                onBackClick = onBackClick
            )

            // Framed Single-Card Preview
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (currentCard == null) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth().aspectRatio(if (isSquare) 1f else 0.8f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(24.dp)) {
                            Text(
                                text = "لا توجد بطاقات مطابقة للبحث أو التصنيف.",
                                fontFamily = CairoFontFamily,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    val isQuranic = currentCard.kind == "ayah" || currentCard.kind == "dua_quran"
                    val accentColor = Color(cardPalette.accentColor)
                    val mainTextColor = Color(cardPalette.textColor)
                    val signatureColor = Color(cardPalette.signatureColor)
                    val bookRes = if (cardPalette.isDark) R.drawable.ic_share_book_light else R.drawable.ic_share_book_dark
                    val sourceLine = buildString {
                        if (currentCard.source.isNotBlank()) append(currentCard.source)
                        if (!currentCard.grade.isNullOrBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(currentCard.grade)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, palette.accentGold.copy(alpha = 0.7f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (isSquare) 1f else 0.8f)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (cardPalette.backgroundResId != null) {
                                Image(
                                    painter = painterResource(id = cardPalette.backgroundResId),
                                    contentDescription = cardPalette.nameArabic,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(if (cardPalette.isDark) Color.Black.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(Color(cardPalette.startColor), Color(cardPalette.endColor))))
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Image(
                                    painter = painterResource(id = bookRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(width = 48.dp, height = 28.dp)
                                )

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (!currentCard.header.isNullOrBlank()) {
                                        Text(
                                            text = currentCard.header,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = accentColor,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Text(
                                        text = currentCard.text,
                                        fontFamily = if (isQuranic) AmiriQuranFontFamily else AmiriFontFamily,
                                        fontWeight = if (isQuranic) FontWeight.Normal else FontWeight.Bold,
                                        fontSize = when {
                                            currentCard.text.length <= 90 -> 22.sp
                                            currentCard.text.length <= 180 -> 18.sp
                                            else -> 15.sp
                                        },
                                        lineHeight = when {
                                            currentCard.text.length <= 90 -> 38.sp
                                            currentCard.text.length <= 180 -> 31.sp
                                            else -> 26.sp
                                        },
                                        color = mainTextColor,
                                        textAlign = TextAlign.Center,
                                        maxLines = 8,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (sourceLine.isNotEmpty()) {
                                        Text(
                                            text = sourceLine,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = accentColor,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (signature.isNotBlank()) {
                                        Text(
                                            text = "— $signature",
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 15.sp,
                                            color = signatureColor
                                        )
                                    }
                                }

                                // Official signature artwork — untouched colors
                                Image(
                                    painter = painterResource(id = R.drawable.img_share_signature),
                                    contentDescription = "توقيع تطبيق سكينة",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth(0.56f)
                                        .height(30.dp)
                                )
                            }
                        }
                    }
                }
            }

            // < 1 / 196 > pager
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { if (safeIndex > 0) currentIndex = safeIndex - 1 },
                    enabled = safeIndex > 0,
                    modifier = Modifier.testTag("card_prev")
                ) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "البطاقة السابقة", tint = palette.accentGold)
                }
                Text(
                    text = if (filteredEntries.isEmpty()) "0 / 0" else "${safeIndex + 1} / ${filteredEntries.size}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = palette.accentGold
                )
                IconButton(
                    onClick = { if (safeIndex < filteredEntries.lastIndex) currentIndex = safeIndex + 1 },
                    enabled = safeIndex < filteredEntries.lastIndex,
                    modifier = Modifier.testTag("card_next")
                ) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "البطاقة التالية", tint = palette.accentGold)
                }
            }

            // Two dropdown pills: Topics / Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { showTopicSheet = true }
                        .testTag("card_topics_dropdown")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedTopic ?: "كل المواضيع",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.5.sp,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { showSectionSheet = true }
                        .testTag("card_section_dropdown")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sections.firstOrNull { it.first == selectedSection }?.second ?: "الكل",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.5.sp,
                            color = palette.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Bottom icon bar: Search, Favorite, 4-quadrant Wallpaper Picker, Share PNG, Save PNG, Square/Portrait
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.cardFill,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showSearchDialog = true },
                        modifier = Modifier.testTag("card_search_button")
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = palette.accentGold)
                    }
                    IconButton(
                        onClick = { currentCard?.let { onToggleFavoriteCard(it.id) } },
                        enabled = currentCard != null,
                        modifier = Modifier.testTag("card_favorite_button")
                    ) {
                        Icon(
                            if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "مفضلة",
                            tint = if (isFav) BookmarkBurgundy else palette.accentGold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showBgSheet = true }
                            .testTag("card_wallpaper_picker"),
                        contentAlignment = Alignment.Center
                    ) {
                        FourQuadrantSwatch(modifier = Modifier.size(22.dp))
                    }
                    IconButton(
                        onClick = {
                            if (currentCard == null || isSavingOrSharing) return@IconButton
                            isSavingOrSharing = true
                            scope.launch {
                                val isQuranic = currentCard.kind == "ayah" || currentCard.kind == "dua_quran"
                                ShareCardRenderer.shareCardAsPng(
                                    context = context,
                                    verseText = currentCard.text,
                                    surahRef = currentCard.source,
                                    signature = signature,
                                    palette = cardPalette,
                                    headerText = currentCard.header,
                                    gradeText = currentCard.grade,
                                    isQuranic = isQuranic,
                                    isSquare = isSquare
                                )
                                isSavingOrSharing = false
                            }
                        },
                        modifier = Modifier.testTag("card_share_png")
                    ) {
                        if (isSavingOrSharing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = palette.accentGold, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Share, contentDescription = "مشاركة كصورة", tint = palette.accentGold)
                        }
                    }
                    IconButton(
                        onClick = {
                            if (currentCard == null || isSavingOrSharing) return@IconButton
                            isSavingOrSharing = true
                            scope.launch {
                                val isQuranic = currentCard.kind == "ayah" || currentCard.kind == "dua_quran"
                                ShareCardRenderer.saveCardToGallery(
                                    context = context,
                                    verseText = currentCard.text,
                                    surahRef = currentCard.source,
                                    signature = signature,
                                    palette = cardPalette,
                                    headerText = currentCard.header,
                                    gradeText = currentCard.grade,
                                    isQuranic = isQuranic,
                                    isSquare = isSquare
                                )
                                isSavingOrSharing = false
                            }
                        },
                        modifier = Modifier.testTag("card_save_gallery")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = "حفظ بالمعرض", tint = palette.accentGold)
                    }
                    IconButton(
                        onClick = { isSquare = !isSquare },
                        modifier = Modifier.testTag("card_aspect_toggle")
                    ) {
                        Icon(
                            Icons.Rounded.AspectRatio,
                            contentDescription = "تغيير الأبعاد",
                            tint = if (isSquare) palette.accentGold else palette.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (showBgSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBgSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.sheetSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "خلفيات البطاقات (${ArabicUtils.toArabicDigits(ShareCardPalettes.size)})",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(380.dp)
                ) {
                    itemsIndexed(ShareCardPalettes) { idx, pal ->
                        val selected = idx == selectedBg
                        Box(
                            modifier = Modifier
                                .aspectRatio(0.8f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) palette.accentGold else palette.cardBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedBg = idx
                                    showBgSheet = false
                                }
                                .testTag("share_bg_$idx")
                        ) {
                            if (pal.backgroundResId != null) {
                                Image(
                                    painter = painterResource(id = pal.backgroundResId),
                                    contentDescription = pal.nameArabic,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(Color(pal.startColor), Color(pal.endColor))))
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSectionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSectionSheet = false },
            containerColor = palette.sheetSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sections.forEach { (key, label) ->
                    val selected = selectedSection == key
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) palette.cardFillElevated else palette.cardFill,
                        border = BorderStroke(1.dp, if (selected) palette.accentGold else palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedSection = key
                                currentIndex = 0
                                showSectionSheet = false
                            }
                    ) {
                        Text(
                            text = label,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) palette.accentGold else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showTopicSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTopicSheet = false },
            containerColor = palette.sheetSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selectedTopic == null) palette.cardFillElevated else palette.cardFill,
                    border = BorderStroke(1.dp, if (selectedTopic == null) palette.accentGold else palette.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            selectedTopic = null
                            currentIndex = 0
                            showTopicSheet = false
                        }
                ) {
                    Text(
                        text = "كل المواضيع",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTopic == null) palette.accentGold else palette.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
                topics.forEach { t ->
                    val selected = selectedTopic == t
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) palette.cardFillElevated else palette.cardFill,
                        border = BorderStroke(1.dp, if (selected) palette.accentGold else palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedTopic = t
                                currentIndex = 0
                                showTopicSheet = false
                            }
                    ) {
                        Text(
                            text = t,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) palette.accentGold else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showSearchDialog) {
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            containerColor = palette.dialogSurface,
            title = {
                Text("بحث وتوقيع البطاقة", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = palette.accentGold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            currentIndex = 0
                        },
                        label = { Text("ابحث في البطاقات", fontFamily = CairoFontFamily, color = palette.textSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentGold,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        )
                    )
                    OutlinedTextField(
                        value = signature,
                        onValueChange = onSignatureChange,
                        label = { Text("توقيعك الشخصي", fontFamily = CairoFontFamily, color = palette.textSecondary) },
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
                    onClick = { showSearchDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold)
                ) {
                    Text("تم", fontFamily = CairoFontFamily, color = palette.onAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    searchQuery = ""
                    showSearchDialog = false
                }) {
                    Text("مسح البحث", fontFamily = CairoFontFamily, color = palette.textSecondary)
                }
            }
        )
    }
}
