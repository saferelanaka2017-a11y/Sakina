package com.example.ui.screens.search

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.SearchMatchType
import com.example.ui.SearchUiState
import com.example.ui.components.VerseNumberMedallion
import com.example.ui.screens.settings.MidnightNavyBackground
import com.example.ui.screens.settings.MidnightTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils

@Composable
fun VoiceSearchScreen(
    state: SearchUiState,
    autoStartVoice: Boolean,
    onBackClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: (query: String, fromVoice: Boolean) -> Unit,
    onToggleAutoNavigate: () -> Unit,
    onConsumeDirectMatch: () -> Unit,
    onVoiceListeningChanged: (Boolean, String?) -> Unit,
    onResultClick: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(state.directMatchTarget) {
        val target = state.directMatchTarget
        if (target != null) {
            onConsumeDirectMatch()
            onResultClick(target.first, target.second)
        }
    }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    val fallbackVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull().orEmpty()
        onVoiceListeningChanged(false, null)
        if (spoken.isNotBlank()) {
            onQueryChange(spoken)
            onSearch(spoken, true)
        }
    }

    fun startSpeechRecognition() {
        keyboard?.hide()
        if (speechRecognizer != null) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "تكلّم بالآية أو اسم السورة")
            }
            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    onVoiceListeningChanged(true, "جاري الاستماع...")
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { onVoiceListeningChanged(false, "جاري البحث...") }
                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "لم يتم التعرف على الصوت. حاول مجددًا."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "يلزم منح صلاحية الميكروفون."
                        else -> "تعذر تشغيل البحث الصوتي حاليًا."
                    }
                    onVoiceListeningChanged(false, msg)
                }
                override fun onResults(results: Bundle?) {
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    onVoiceListeningChanged(false, null)
                    if (spoken.isNotBlank()) {
                        onQueryChange(spoken)
                        onSearch(spoken, true)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (partial.isNotBlank()) onQueryChange(partial)
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            try { speechRecognizer.startListening(intent) } catch (_: Exception) {
                onVoiceListeningChanged(false, "تعذر بدء الميكروفون.")
            }
        } else {
            try {
                fallbackVoiceLauncher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
                })
            } catch (_: Exception) {
                onVoiceListeningChanged(false, "خدمة البحث الصوتي غير متاحة على الجهاز.")
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startSpeechRecognition()
        else onVoiceListeningChanged(false, "يلزم السماح بالميكروفون للبحث الصوتي.")
    }

    fun requestOrStartVoice() {
        if (state.isVoiceListening) {
            try { speechRecognizer?.stopListening() } catch (_: Exception) {}
            onVoiceListeningChanged(false, null)
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) startSpeechRecognition()
        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(autoStartVoice) {
        if (autoStartVoice) requestOrStartVoice()
    }

    DisposableEffect(speechRecognizer) {
        onDispose { try { speechRecognizer?.destroy() } catch (_: Exception) {} }
    }

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "البحث في القرآن",
                onBackClick = onBackClick,
                backTestTag = "search_back_button"
            )

            OutlinedTextField(
                value = state.query,
                onValueChange = {
                    onQueryChange(it)
                    if (it.length >= 2) onSearch(it, false)
                    else if (it.isEmpty()) onSearch("", false)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("search_query_input"),
                placeholder = {
                    Text(
                        "ابحث بكلمة أو جزء من آية",
                        fontFamily = CairoFontFamily,
                        fontSize = 14.5.sp,
                        color = palette.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accentGold)
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = {
                                onQueryChange("")
                                onSearch("", false)
                            }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = palette.textSecondary)
                            }
                        }
                        IconButton(
                            onClick = { requestOrStartVoice() },
                            modifier = Modifier
                                .scale(if (state.isVoiceListening) pulseScale else 1f)
                                .testTag("voice_mic_trigger")
                        ) {
                            Icon(
                                imageVector = if (state.isVoiceListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = "البحث الصوتي",
                                tint = if (state.isVoiceListening) Color(0xFFE57373) else palette.accentGold
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboard?.hide()
                    onSearch(state.query, false)
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.cardFill,
                    unfocusedContainerColor = palette.cardFill,
                    focusedBorderColor = palette.accentGold,
                    unfocusedBorderColor = palette.accentGoldSoft.copy(alpha = 0.65f),
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                )
            )

            if (!state.voiceStatusMessage.isNullOrBlank()) {
                Text(
                    text = state.voiceStatusMessage,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.5.sp,
                    color = palette.accentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            if (state.hasSearched && state.results.isNotEmpty()) {
                Text(
                    text = "عدد النتائج: ${ArabicUtils.toArabicDigits(state.results.size)}",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.5.sp,
                    color = palette.accentGold,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp)
                )
            }

            if (state.isSearching) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = palette.accentGold)
                }
            } else if (!state.hasSearched) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "اكتب للبحث في آيات القرآن",
                        fontFamily = CairoFontFamily,
                        fontSize = 15.5.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (state.results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد نتائج مطابقة لـ «${state.query}»",
                        fontFamily = CairoFontFamily,
                        fontSize = 15.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.results, key = { "${it.matchType}_${it.surahNumber}_${it.numberInSurah}_${it.globalNumber}" }) { result ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onResultClick(result.surahNumber, result.numberInSurah) }
                                .testTag("search_result_${result.surahNumber}_${result.numberInSurah}"),
                            shape = RoundedCornerShape(18.dp),
                            color = palette.cardFill,
                            border = BorderStroke(1.dp, palette.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (result.matchType == SearchMatchType.SURAH) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = palette.accentGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else {
                                    VerseNumberMedallion(number = result.numberInSurah, size = 34.dp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (result.matchType == SearchMatchType.SURAH) {
                                            "سورة ${result.surahName}"
                                        } else {
                                            "سورة ${result.surahName} — آية ${ArabicUtils.toArabicDigits(result.numberInSurah)}"
                                        },
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = palette.accentGold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val highlighted = remember(result.text, state.query) {
                                        highlightQuery(result.text, state.query, palette.accentGoldBright, palette.textPrimary)
                                    }
                                    Text(
                                        text = highlighted,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        lineHeight = 34.sp
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }
}

private fun highlightQuery(
    text: String,
    query: String,
    highlightColor: Color,
    defaultColor: Color
) = buildAnnotatedString {
    val cleanQuery = query.trim()
    val startIdx = if (cleanQuery.isNotEmpty()) text.indexOf(cleanQuery, ignoreCase = true) else -1
    if (startIdx >= 0) {
        withStyle(SpanStyle(color = defaultColor)) { append(text.substring(0, startIdx)) }
        withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold)) {
            append(text.substring(startIdx, startIdx + cleanQuery.length))
        }
        withStyle(SpanStyle(color = defaultColor)) { append(text.substring(startIdx + cleanQuery.length)) }
    } else {
        withStyle(SpanStyle(color = defaultColor)) { append(text) }
    }
}
