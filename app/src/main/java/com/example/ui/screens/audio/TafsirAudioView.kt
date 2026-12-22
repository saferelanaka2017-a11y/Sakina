package com.example.ui.screens.audio

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SurahInfo
import com.example.data.remote.Mp3QuranTafsirItem
import com.example.data.remote.Mp3QuranTafsirRepository
import com.example.data.remote.TafsirAudioCatalogState
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.AudioPlaybackState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private data class TafsirSurahGroup(
    val surahNumber: Int,
    val surahName: String,
    val episodes: List<Mp3QuranTafsirItem>
)

/**
 * Formats raw MP3Quran titles like:
 * - "سورة البقرة الايات من 1 الى 25" -> "الآيات ١ – ٢٥"
 * - "سورة الفاتحة كاملة" -> "كاملة"
 */
private fun formatEpisodeShortLabel(item: Mp3QuranTafsirItem, surahName: String): String {
    val raw = item.title.trim()
    val rangeMatch = Regex("""(\d+)\s*(?:إلى|الى|–|-)\s*(\d+)""").find(raw)
    if (rangeMatch != null) {
        val from = ArabicUtils.toArabicDigits(rangeMatch.groupValues[1])
        val to = ArabicUtils.toArabicDigits(rangeMatch.groupValues[2])
        return "الآيات $from – $to"
    }
    if (raw.contains("كاملة")) return "كاملة"
    val stripped = raw
        .replace("سورة $surahName", "")
        .replace("تفسير سورة $surahName", "")
        .replace("سورة", "")
        .trim()
    return stripped.ifBlank { "الحلقة" }
}

private fun formatEpisodeDockTitle(item: Mp3QuranTafsirItem, surahName: String): String {
    val shortLabel = formatEpisodeShortLabel(item, surahName)
    return if (shortLabel == "كاملة") {
        "$surahName — كاملة"
    } else {
        "$surahName — $shortLabel"
    }
}

private fun formatClockEn(ms: Int): String {
    val safeSec = (ms.coerceAtLeast(0)) / 1000
    val m = safeSec / 60
    val s = safeSec % 60
    return String.format(Locale.US, "%d:%02d", m, s)
}

/**
 * Audio Tafsir screen ("الاستماع للتفسير") matching the attached design screenshot:
 * - Centered subtitle: «الخلاصة من تفسير الطبري»
 * - Pill search bar: «ابحث عن سورة...»
 * - Grouped Surah accordion cards (with Surah 2 expanded by default)
 * - Floating bottom player dock with folder, download, progress slider, and 5 transport controls
 */
@Composable
fun TafsirAudioScreenContent(
    surahs: List<SurahInfo>,
    audioState: AudioPlaybackState,
    tafsirAudioState: TafsirAudioCatalogState,
    onLoadTafsirAudio: (Boolean) -> Unit,
    onPlayTafsirEpisode: (Mp3QuranTafsirItem) -> Unit,
    onDownloadTafsirEpisode: (Mp3QuranTafsirItem, (Boolean) -> Unit) -> Unit,
    onIsTafsirEpisodeCached: (String) -> Boolean,
    onTogglePlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSeekRelative: (Int) -> Unit,
    onStop: () -> Unit,
    onOpenStorage: () -> Unit,
    onBackClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    // Default expanded to Surah 2 (البقرة) to match the screenshot layout
    var expandedSurahNumber by remember { mutableIntStateOf(2) }
    var cachedVersion by remember { mutableIntStateOf(0) }

    val loadedCatalog = tafsirAudioState as? TafsirAudioCatalogState.Loaded
    val allEpisodes = loadedCatalog?.items.orEmpty()

    var cachedEpisodeUrls by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(loadedCatalog, cachedVersion) {
        cachedEpisodeUrls = if (allEpisodes.isEmpty()) {
            emptySet()
        } else {
            withContext(Dispatchers.IO) {
                allEpisodes.filter { onIsTafsirEpisodeCached(it.audioUrl) }
                    .map { it.audioUrl }
                    .toSet()
            }
        }
    }

    val groupedSurahs = remember(allEpisodes, surahs, searchQuery) {
        val q = ArabicUtils.normalizeForSearch(searchQuery.trim())
        val map = linkedMapOf<Int, MutableList<Mp3QuranTafsirItem>>()
        allEpisodes.forEach { ep ->
            map.getOrPut(ep.surahNumber) { mutableListOf() }.add(ep)
        }
        map.entries.map { (surahNum, eps) ->
            val sName = surahs.firstOrNull { it.number == surahNum }?.nameArabic ?: "سورة $surahNum"
            TafsirSurahGroup(surahNum, sName, eps)
        }.filter { group ->
            if (q.isEmpty()) true
            else ArabicUtils.normalizeForSearch(group.surahName).contains(q) ||
                group.surahNumber.toString() == searchQuery.trim()
        }
    }

    val activeEpisode = remember(audioState.isTafsirSpeech, audioState.currentTitle, allEpisodes) {
        if (audioState.isTafsirSpeech && audioState.currentTitle.isNotBlank()) {
            allEpisodes.firstOrNull { it.title == audioState.currentTitle }
        } else null
    }
    val dockEpisode = activeEpisode
        ?: allEpisodes.firstOrNull { it.surahNumber == 2 }
        ?: allEpisodes.firstOrNull()
    val dockSurahName = dockEpisode?.let { ep ->
        surahs.firstOrNull { it.number == ep.surahNumber }?.nameArabic ?: "سورة ${ep.surahNumber}"
    }
    val dockTitle = if (dockEpisode != null && dockSurahName != null) {
        formatEpisodeDockTitle(dockEpisode, dockSurahName)
    } else {
        "الخلاصة من تفسير الطبري"
    }
    val isDockCached = dockEpisode != null && dockEpisode.audioUrl in cachedEpisodeUrls

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "الاستماع للتفسير",
                onBackClick = onBackClick
            )

            Text(
                text = loadedCatalog?.tafsirName ?: Mp3QuranTafsirRepository.DEFAULT_TAFSIR_NAME,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = palette.accentGold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp)
            )

            // Pill Search Bar: ابحث عن سورة...
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "ابحث عن سورة...",
                        fontFamily = CairoFontFamily,
                        fontSize = 15.sp,
                        color = palette.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.accentGold,
                        modifier = Modifier.size(22.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accentGold,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedContainerColor = palette.bgBottom.copy(alpha = 0.55f),
                    unfocusedContainerColor = palette.bgBottom.copy(alpha = 0.55f),
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp)
                    .testTag("tafsir_audio_search")
            )

            when (val state = tafsirAudioState) {
                is TafsirAudioCatalogState.Idle,
                is TafsirAudioCatalogState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = palette.accentGold)
                            Text(
                                text = "جاري تحميل حلقات التفسير من MP3Quran...",
                                fontFamily = CairoFontFamily,
                                fontSize = 13.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                is TafsirAudioCatalogState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = state.message,
                                fontFamily = CairoFontFamily,
                                fontSize = 13.5.sp,
                                color = palette.errorColor,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { onLoadTafsirAudio(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("tafsir_retry_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "إعادة المحاولة",
                                    fontFamily = CairoFontFamily,
                                    color = palette.onAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                is TafsirAudioCatalogState.Loaded -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 2.dp,
                            bottom = 192.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(groupedSurahs, key = { it.surahNumber }) { group ->
                            val isSingleEpisode = group.episodes.size == 1
                            val isExpanded = if (searchQuery.isNotBlank()) true else expandedSurahNumber == group.surahNumber
                            val hasPlayingEpisode = group.episodes.any {
                                audioState.isTafsirSpeech && audioState.currentTitle == it.title
                            }

                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = palette.cardFill,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (hasPlayingEpisode || isExpanded) {
                                        palette.cardBorder.copy(alpha = 0.9f)
                                    } else {
                                        palette.cardBorder.copy(alpha = 0.5f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .testTag("tafsir_surah_card_${group.surahNumber}")
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Header Row
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (isSingleEpisode) {
                                                    val ep = group.episodes.first()
                                                    if (audioState.isTafsirSpeech && audioState.currentTitle == ep.title) {
                                                        onTogglePlayPause()
                                                    } else {
                                                        onPlayTafsirEpisode(ep)
                                                    }
                                                } else {
                                                    expandedSurahNumber = if (isExpanded) -1 else group.surahNumber
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = ArabicUtils.toArabicDigits(group.surahNumber),
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = palette.accentGold
                                            )
                                            Text(
                                                text = group.surahName,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = palette.accentGold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (isSingleEpisode) {
                                            val ep = group.episodes.first()
                                            val isCurrent = audioState.isTafsirSpeech && audioState.currentTitle == ep.title
                                            TafsirOutlinedPlayButton(
                                                isPlaying = isCurrent && audioState.isPlaying,
                                                isLoading = isCurrent && audioState.isLoading,
                                                contentDescription = "تشغيل تفسير سورة ${group.surahName}",
                                                testTag = "tafsir_episode_${ep.id}",
                                                onClick = {
                                                    if (isCurrent) onTogglePlayPause() else onPlayTafsirEpisode(ep)
                                                }
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.size(48.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                    contentDescription = if (isExpanded) "طي السورة" else "توسيع السورة",
                                                    tint = palette.accentGold,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Expanded Episodes List
                                    if (!isSingleEpisode) {
                                        AnimatedVisibility(
                                            visible = isExpanded,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                group.episodes.forEach { ep ->
                                                    val isCurrent = audioState.isTafsirSpeech && audioState.currentTitle == ep.title
                                                    val shortLabel = formatEpisodeShortLabel(ep, group.surahName)
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .clickable {
                                                                if (isCurrent) onTogglePlayPause() else onPlayTafsirEpisode(ep)
                                                            }
                                                            .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                                                            .testTag("tafsir_episode_${ep.id}"),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = shortLabel,
                                                            fontFamily = CairoFontFamily,
                                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                                            fontSize = 16.sp,
                                                            color = if (isCurrent) palette.accentGoldBright else palette.accentGold.copy(alpha = 0.92f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        TafsirOutlinedPlayButton(
                                                            isPlaying = isCurrent && audioState.isPlaying,
                                                            isLoading = isCurrent && audioState.isLoading,
                                                            contentDescription = "تشغيل $shortLabel",
                                                            testTag = "tafsir_play_${ep.id}",
                                                            onClick = {
                                                                if (isCurrent) onTogglePlayPause() else onPlayTafsirEpisode(ep)
                                                            }
                                                        )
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
            }
        }

        // Bottom Floating Player Dock matching the screenshot
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.cardFill.copy(alpha = 0.98f),
            border = BorderStroke(1.dp, palette.cardBorder),
            shadowElevation = 10.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Row 1: Folder (right in RTL) | Episode Title (center) | Download (left in RTL)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onOpenStorage,
                        modifier = Modifier.testTag("tafsir_storage_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = "التحميلات والتخزين",
                            tint = palette.accentGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = dockTitle,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = palette.accentGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    )

                    IconButton(
                        onClick = {
                            if (dockEpisode != null) {
                                onDownloadTafsirEpisode(dockEpisode) { ok ->
                                    if (ok) cachedVersion++
                                    Toast.makeText(
                                        context,
                                        if (ok) "تم تنزيل الحلقة للاستماع دون إنترنت" else "تعذر تنزيل الحلقة",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = dockEpisode != null && !audioState.isDownloading,
                        modifier = Modifier.testTag("tafsir_download_current")
                    ) {
                        if (audioState.isDownloading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = palette.accentGold,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isDockCached) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                                contentDescription = if (isDockCached) "تم التحميل" else "تحميل الحلقة",
                                tint = if (isDockCached) palette.accentGold else palette.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                if (audioState.errorMessage != null && audioState.isTafsirSpeech) {
                    Text(
                        text = audioState.errorMessage,
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = palette.errorColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp)
                    )
                }

                // Row 2: Always-visible LTR progress bar: 0:00  [----o----]  0:00
                val displayProgress = if (audioState.isTafsirSpeech) audioState.progressMs else 0
                val displayDuration = if (audioState.isTafsirSpeech) audioState.durationMs else 0
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatClockEn(displayProgress),
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                        Slider(
                            value = displayProgress.toFloat().coerceIn(0f, displayDuration.coerceAtLeast(1).toFloat()),
                            onValueChange = { if (audioState.isTafsirSpeech && displayDuration > 0) onSeek(it.toInt()) },
                            valueRange = 0f..displayDuration.coerceAtLeast(1).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = if (displayDuration > 0) palette.accentGold else palette.textSecondary,
                                activeTrackColor = palette.accentGold,
                                inactiveTrackColor = palette.cardBorder.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                        )
                        Text(
                            text = formatClockEn(displayDuration),
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Row 3: 5 Transport Buttons (LTR: Next | -10s | Play | +10s | Stop)
                val hasActiveTafsir = audioState.isTafsirSpeech && activeEpisode != null
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = {
                                if (allEpisodes.isNotEmpty()) {
                                    val idx = allEpisodes.indexOfFirst { it.id == dockEpisode?.id }
                                    val next = allEpisodes[(idx + 1) % allEpisodes.size]
                                    onPlayTafsirEpisode(next)
                                }
                            },
                            enabled = allEpisodes.isNotEmpty(),
                            modifier = Modifier.testTag("tafsir_next_episode")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "الحلقة التالية",
                                tint = if (hasActiveTafsir) palette.accentGold else palette.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = { onSeekRelative(-10_000) },
                            modifier = Modifier.testTag("tafsir_rewind_10")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "رجوع ١٠ ثوان",
                                tint = if (hasActiveTafsir) palette.accentGold else palette.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = palette.accentGold,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (hasActiveTafsir) {
                                        onTogglePlayPause()
                                    } else if (dockEpisode != null) {
                                        onPlayTafsirEpisode(dockEpisode)
                                    } else {
                                        onLoadTafsirAudio(true)
                                    }
                                }
                                .testTag("tafsir_floating_play")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (audioState.isTafsirSpeech && audioState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = palette.onAccent,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (hasActiveTafsir && audioState.isPlaying) {
                                            Icons.Rounded.Pause
                                        } else {
                                            Icons.Rounded.PlayArrow
                                        },
                                        contentDescription = "تشغيل أو إيقاف",
                                        tint = palette.onAccent,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { onSeekRelative(10_000) },
                            modifier = Modifier.testTag("tafsir_forward_10")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "تقديم ١٠ ثوان",
                                tint = if (hasActiveTafsir) palette.accentGold else palette.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = onStop,
                            modifier = Modifier.testTag("tafsir_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "إيقاف",
                                tint = if (hasActiveTafsir) palette.accentGold else palette.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TafsirOutlinedPlayButton(
    isPlaying: Boolean,
    isLoading: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (isPlaying) palette.accentGold else palette.bgBottom.copy(alpha = 0.25f)
                )
                .border(
                    width = 1.6.dp,
                    color = palette.accentGold,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = if (isPlaying) palette.onAccent else palette.accentGold,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = contentDescription,
                    tint = if (isPlaying) palette.onAccent else palette.accentGold,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
