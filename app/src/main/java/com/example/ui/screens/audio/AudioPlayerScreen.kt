package com.example.ui.screens.audio

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvailableReciters
import com.example.data.model.ReciterInfo
import com.example.data.model.SurahInfo
import com.example.data.remote.Mp3QuranTafsirItem
import com.example.data.remote.Mp3QuranTafsirRepository
import com.example.data.remote.TafsirAudioCatalogState
import com.example.data.seed.OfflineQuranSeed
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import com.example.util.AudioPlaybackState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(
    modeIsTafsir: Boolean,
    surahs: List<SurahInfo>,
    selectedReciterId: String,
    audioState: AudioPlaybackState,
    tafsirAudioState: TafsirAudioCatalogState = TafsirAudioCatalogState.Idle,
    onLoadTafsirAudio: (Boolean) -> Unit = {},
    onPlayTafsirEpisode: (Mp3QuranTafsirItem) -> Unit = {},
    onDownloadTafsirEpisode: (Mp3QuranTafsirItem, (Boolean) -> Unit) -> Unit = { _, cb -> cb(false) },
    onIsTafsirEpisodeCached: (String) -> Boolean = { false },
    onBackClick: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onPlaySurah: (SurahInfo, ReciterInfo) -> Unit,
    onSpeakTafsir: (String, Int, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSeekRelative: (Int) -> Unit = { delta -> onSeek((audioState.progressMs + delta).coerceAtLeast(0)) },
    onStop: () -> Unit,
    onOpenStorage: () -> Unit = {},
    onOpenMuallim: (Int) -> Unit = {},
    onDownloadSurah: (SurahInfo, ReciterInfo, (Boolean) -> Unit) -> Unit = { _, _, cb -> cb(false) },
    onSetSleepTimer: (Int) -> Unit = {}
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val activeReciter = AvailableReciters.firstOrNull { it.id == selectedReciterId } ?: AvailableReciters.first()
    val currentSurah = remember(audioState.currentSurahNumber, surahs) {
        surahs.firstOrNull { it.number == audioState.currentSurahNumber } ?: surahs.first()
    }

    var showSurahSheet by remember { mutableStateOf(false) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }
    var tafsirSearchQuery by remember { mutableStateOf("") }
    var expandedTafsirSurah by remember { mutableIntStateOf(-1) }
    var tafsirTabIndex by remember { mutableIntStateOf(0) }
    var cachedVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(modeIsTafsir) {
        if (modeIsTafsir) {
            onLoadTafsirAudio(false)
        }
    }

    val sleepText = remember(audioState.sleepTimerRemainingSec) {
        if (audioState.sleepTimerRemainingSec <= 0) null
        else {
            val min = audioState.sleepTimerRemainingSec / 60
            val sec = audioState.sleepTimerRemainingSec % 60
            String.format("%02d:%02d", min, sec)
        }
    }

    MidnightNavyBackground {
        if (!modeIsTafsir) {
            // === QURAN AUDIO VINYL DISC PLAYER ===
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MidnightTopBar(
                    title = "الاستماع للقرآن",
                    onBackClick = onBackClick
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Rotating Gold Vinyl Disc
                VinylSurahDisc(
                    surahName = currentSurah.nameArabic,
                    isPlaying = audioState.isPlaying && !audioState.isTafsirSpeech,
                    modifier = Modifier.size(216.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = audioState.currentTitle.ifBlank { "سورة ${currentSurah.nameArabic}" },
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = palette.accentGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = audioState.errorMessage ?: activeReciter.nameArabic,
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = if (audioState.errorMessage != null) palette.errorColor else palette.textSecondary
                    )
                    if (audioState.isCurrentCached) {
                        Icon(
                            Icons.Rounded.CloudDone,
                            contentDescription = "محفوظة",
                            tint = palette.accentGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (sleepText != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.accentGold.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "نوم $sleepText",
                                fontFamily = CairoFontFamily,
                                fontSize = 10.5.sp,
                                color = palette.accentGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Animated Waveform Visualizer
                AudioWaveformBar(
                    isPlaying = audioState.isPlaying && !audioState.isTafsirSpeech,
                    progressFraction = if (audioState.durationMs > 0) {
                        (audioState.progressMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
                    } else 0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .height(44.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Slider(
                    value = audioState.progressMs.toFloat().coerceIn(0f, audioState.durationMs.coerceAtLeast(1).toFloat()),
                    onValueChange = { onSeek(it.toInt()) },
                    valueRange = 0f..audioState.durationMs.coerceAtLeast(1).toFloat(),
                    modifier = Modifier.padding(horizontal = 24.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accentGold,
                        activeTrackColor = palette.accentGold,
                        inactiveTrackColor = palette.cardBorder
                    )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        ArabicUtils.formatDurationMs(audioState.progressMs),
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        color = palette.accentGold
                    )
                    Text(
                        ArabicUtils.formatDurationMs(audioState.durationMs),
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary transport controls: Prev / Big Gold Play-Pause / Next
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    IconButton(
                        onClick = {
                            val prevNum = (currentSurah.number - 1).coerceAtLeast(1)
                            surahs.firstOrNull { it.number == prevNum }?.let { onPlaySurah(it, activeReciter) }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("audio_prev_button")
                    ) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            contentDescription = "السورة السابقة",
                            tint = palette.accentGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (audioState.currentTitle.isBlank() || audioState.isTafsirSpeech) {
                                    onPlaySurah(currentSurah, activeReciter)
                                } else {
                                    onTogglePlayPause()
                                }
                            }
                            .testTag("audio_main_play_button"),
                        shape = CircleShape,
                        color = palette.accentGold,
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (audioState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    color = palette.onAccent,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (audioState.isPlaying && !audioState.isTafsirSpeech) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            val nextNum = (currentSurah.number + 1).coerceAtMost(114)
                            surahs.firstOrNull { it.number == nextNum }?.let { onPlaySurah(it, activeReciter) }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("audio_next_button")
                    ) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = "السورة التالية",
                            tint = palette.accentGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Middle Utility Capsule: Folder -> Storage, Download MP3, Stop, Sleep Timer
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.cardFill,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenStorage,
                            modifier = Modifier.testTag("audio_storage_button")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = "إدارة التخزين", tint = palette.accentGold)
                        }
                        IconButton(
                            onClick = {
                                onDownloadSurah(currentSurah, activeReciter) { ok ->
                                    Toast.makeText(
                                        context,
                                        if (ok) "تم تحميل سورة ${currentSurah.nameArabic} للاستماع دون إنترنت"
                                        else "تعذر تحميل السورة الآن، تحقق من الاتصال",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            enabled = !audioState.isDownloading,
                            modifier = Modifier.testTag("audio_download_button")
                        ) {
                            if (audioState.isDownloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = palette.accentGold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (audioState.isCurrentCached) Icons.Rounded.CloudDone else Icons.Rounded.Download,
                                    contentDescription = "تحميل السورة",
                                    tint = palette.accentGold
                                )
                            }
                        }
                        IconButton(
                            onClick = onStop,
                            modifier = Modifier.testTag("audio_stop_button")
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إيقاف", tint = palette.textSecondary)
                        }
                        IconButton(
                            onClick = { showSleepSheet = true },
                            modifier = Modifier.testTag("audio_sleep_timer_button")
                        ) {
                            Icon(
                                Icons.Rounded.Bedtime,
                                contentDescription = "مؤقت النوم",
                                tint = if (audioState.sleepTimerRemainingSec > 0) palette.accentGold else palette.textSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.cardFillElevated,
                    border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenMuallim(currentSurah.number) }
                        .testTag("audio_open_muallim_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "فتح في المصحف المعلم",
                            tint = palette.accentGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "فتح في المصحف المعلم",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = palette.accentGold
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Bottom Picker Pills: Surah / Reciter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { showSurahSheet = true }
                            .testTag("audio_pick_surah_pill")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "السورة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = palette.textPrimary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { showReciterSheet = true }
                            .testTag("audio_pick_reciter_pill")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.FormatListBulleted, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "القارئ",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        } else {
            TafsirAudioScreenContent(
                surahs = surahs,
                audioState = audioState,
                tafsirAudioState = tafsirAudioState,
                onLoadTafsirAudio = onLoadTafsirAudio,
                onPlayTafsirEpisode = onPlayTafsirEpisode,
                onDownloadTafsirEpisode = onDownloadTafsirEpisode,
                onIsTafsirEpisodeCached = onIsTafsirEpisodeCached,
                onTogglePlayPause = onTogglePlayPause,
                onSeek = onSeek,
                onSeekRelative = onSeekRelative,
                onStop = onStop,
                onOpenStorage = onOpenStorage,
                onBackClick = onBackClick
            )
        }
    }

    if (showSurahSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSurahSheet = false },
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
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                )
                LazyColumn(
                    modifier = Modifier.height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(surahs, key = { it.number }) { surah ->
                        val isCurrent = surah.number == currentSurah.number
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isCurrent) palette.cardFillElevated else palette.cardFill,
                            border = BorderStroke(1.dp, if (isCurrent) palette.accentGold else palette.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    onPlaySurah(surah, activeReciter)
                                    showSurahSheet = false
                                }
                                .testTag("audio_surah_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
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
                                    text = "${ArabicUtils.toArabicDigits(surah.ayahCount)} آية",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReciterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReciterSheet = false },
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
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                )
                AvailableReciters.forEach { reciter ->
                    val selected = reciter.id == activeReciter.id
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) palette.cardFillElevated else palette.cardFill,
                        border = BorderStroke(1.dp, if (selected) palette.accentGold else palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onSelectReciter(reciter.id)
                                showReciterSheet = false
                            }
                            .testTag("audio_reciter_${reciter.id}")
                    ) {
                        Text(
                            text = reciter.nameArabic,
                            fontFamily = CairoFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp,
                            color = if (selected) palette.accentGold else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showSleepSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSleepSheet = false },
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
                    text = "مؤقت النوم",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                )
                listOf(10, 15, 30, 45, 60, 0).forEach { mins ->
                    val label = if (mins == 0) "إيقاف المؤقت" else "${ArabicUtils.toArabicDigits(mins)} دقيقة"
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onSetSleepTimer(mins)
                                showSleepSheet = false
                            }
                            .testTag("sleep_timer_$mins")
                    ) {
                        Text(
                            text = label,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (mins == 0) palette.textSecondary else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun VinylSurahDisc(
    surahName: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    val angle = if (isPlaying) {
        val infinite = rememberInfiniteTransition(label = "vinyl_spin")
        val animatedAngle by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vinyl_angle"
        )
        animatedAngle
    } else 0f
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .rotate(angle)
        ) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.cardFillElevated, palette.bgBottom),
                    center = center,
                    radius = radius
                ),
                radius = radius
            )
            // Outer gold ring
            drawCircle(
                color = palette.accentGold,
                radius = radius - 3.dp.toPx(),
                style = Stroke(width = 2.dp.toPx())
            )
            // Concentric vinyl grooves
            listOf(0.86f, 0.76f, 0.66f, 0.56f).forEach { factor ->
                drawCircle(
                    color = palette.accentGold.copy(alpha = 0.22f),
                    radius = radius * factor,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            // Inner gold medallion
            drawCircle(
                color = palette.cardFill,
                radius = radius * 0.44f
            )
            drawCircle(
                color = palette.accentGold.copy(alpha = 0.85f),
                radius = radius * 0.44f,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "سورة",
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                color = palette.textSecondary
            )
            Text(
                text = surahName,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = palette.accentGold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AudioWaveformBar(
    isPlaying: Boolean,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    val phase = if (isPlaying) {
        val infinite = rememberInfiniteTransition(label = "wave")
        val animatedPhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 6.283f,
            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
            label = "wave_phase"
        )
        animatedPhase
    } else 0f
    Canvas(modifier = modifier) {
        val barCount = 34
        val step = size.width / barCount
        val midY = size.height / 2f
        val barWidth = (step * 0.48f).coerceAtLeast(2.dp.toPx())
        for (i in 0 until barCount) {
            val x = i * step + step / 2f
            val baseHeight = 0.25f + 0.65f * abs(sin(i * 0.55f + phase))
            val h = size.height * baseHeight
            val isActive = i.toFloat() / barCount <= progressFraction || (isPlaying && progressFraction == 0f)
            drawLine(
                color = if (isActive) palette.accentGold else palette.cardBorder,
                start = Offset(x, midY - h / 2f),
                end = Offset(x, midY + h / 2f),
                strokeWidth = barWidth
            )
        }
    }
}
