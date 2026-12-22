package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isTafsirSpeech: Boolean = false,
    val currentTitle: String = "",
    val currentSubtitle: String = "",
    val currentSurahNumber: Int = 1,
    val currentAyahNumber: Int? = null,
    val currentRepeatIndex: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val progressMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
    val sleepTimerRemainingSec: Int = 0,
    val isDownloading: Boolean = false,
    val isCurrentCached: Boolean = false,
    val repeatCount: Int = 1
)

/**
 * Pure MediaPlayer + OkHttp audio engine for real human male Quran recitations and
 * MP3Quran audio tafsir ("الخلاصة من تفسير الطبري").
 * All on-device TextToSpeech and female voices have been completely removed.
 */
class AudioPlayerManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val releaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var loadJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var remainingRepeats: Int = 0
    private var currentRepeatIdx: Int = 1
    private var repeatSetting: Int = 1
    private var playbackSpeedSetting: Float = 1.0f
    private var playbackSessionId: Long = 0L
    private var activeSequenceComplete: (() -> Unit)? = null
    private var lastRequest: PlaybackRequest? = null

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val audioCacheDir: File by lazy {
        File(appContext.cacheDir, "quran_audio_cache").apply { mkdirs() }
    }

    private data class PlaybackRequest(
        val urls: List<String>,
        val title: String,
        val subtitle: String,
        val surahNumber: Int,
        val ayahNumber: Int? = null,
        val isTafsirAudio: Boolean = false,
        val onSequenceComplete: (() -> Unit)? = null
    )

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playStream(url: String, title: String, subtitle: String, surahNumber: Int) {
        playStream(listOf(url), title, subtitle, surahNumber)
    }

    fun playStream(
        urls: List<String>,
        title: String,
        subtitle: String,
        surahNumber: Int,
        ayahNumber: Int? = null,
        isTafsirAudio: Boolean = false,
        onSequenceComplete: (() -> Unit)? = null
    ) {
        val cleanUrls = urls.filter { it.isNotBlank() }.distinct()
        stopAll()
        if (cleanUrls.isEmpty()) {
            _state.value = AudioPlaybackState(
                currentTitle = title,
                currentSubtitle = subtitle,
                currentSurahNumber = surahNumber,
                currentAyahNumber = ayahNumber,
                isTafsirSpeech = isTafsirAudio,
                repeatCount = repeatSetting,
                playbackSpeed = playbackSpeedSetting,
                errorMessage = if (isTafsirAudio) {
                    "لا يوجد رابط تفسير صوتي متاح لهذه السورة حاليًا."
                } else {
                    "لا يوجد رابط تلاوة متاح حاليًا."
                }
            )
            return
        }
        lastRequest = PlaybackRequest(
            urls = cleanUrls,
            title = title,
            subtitle = subtitle,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            isTafsirAudio = isTafsirAudio,
            onSequenceComplete = onSequenceComplete
        )
        activeSequenceComplete = onSequenceComplete
        currentRepeatIdx = 1
        remainingRepeats = if (isTafsirAudio) 0 else (repeatSetting - 1).coerceAtLeast(0)
        val sessionId = playbackSessionId
        _state.value = _state.value.copy(
            isPlaying = false,
            isLoading = true,
            isTafsirSpeech = isTafsirAudio,
            currentTitle = title,
            currentSubtitle = subtitle,
            currentSurahNumber = surahNumber,
            currentAyahNumber = ayahNumber,
            currentRepeatIndex = 1,
            playbackSpeed = playbackSpeedSetting,
            progressMs = 0,
            durationMs = 0,
            errorMessage = null,
            isCurrentCached = false,
            repeatCount = repeatSetting
        )
        scope.launch {
            val cached = withContext(Dispatchers.IO) { isAnyCached(cleanUrls) }
            if (sessionId == playbackSessionId) {
                _state.value = _state.value.copy(isCurrentCached = cached)
            }
        }
        attemptStreamUrls(sessionId, cleanUrls, index = 0, allowCacheFallback = true)
    }

    fun showAudioNotice(title: String, subtitle: String, message: String, isTafsirAudio: Boolean = true) {
        stopAll()
        _state.value = AudioPlaybackState(
            currentTitle = title,
            currentSubtitle = subtitle,
            isTafsirSpeech = isTafsirAudio,
            errorMessage = message,
            repeatCount = repeatSetting,
            playbackSpeed = playbackSpeedSetting
        )
    }

    private fun attemptStreamUrls(
        sessionId: Long,
        urls: List<String>,
        index: Int,
        allowCacheFallback: Boolean
    ) {
        if (sessionId != playbackSessionId) return
        if (index >= urls.size) {
            if (allowCacheFallback) {
                attemptCacheDownloadFallback(sessionId, urls, index = 0)
            } else {
                releaseMediaPlayer()
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isLoading = false,
                    errorMessage = "تعذر الاتصال بمصدر الصوت. تأكد من الاتصال بالإنترنت."
                )
            }
            return
        }

        val url = urls[index]
        releaseMediaPlayer()

        val player = MediaPlayer()
        mediaPlayer = player
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setOnPreparedListener { mp ->
                if (sessionId != playbackSessionId || mp !== mediaPlayer) return@setOnPreparedListener
                try {
                    applyPlaybackSpeed(mp, playbackSpeedSetting)
                    mp.start()
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isLoading = false,
                        durationMs = mp.duration.coerceAtLeast(0),
                        errorMessage = null
                    )
                    startProgressPolling()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to start prepared MediaPlayer for $url", e)
                    attemptStreamUrls(sessionId, urls, index + 1, allowCacheFallback)
                }
            }
            player.setOnCompletionListener { mp ->
                if (sessionId != playbackSessionId || mp !== mediaPlayer) return@setOnCompletionListener
                handlePlaybackCompletion(mp)
            }
            player.setOnErrorListener { mp, what, extra ->
                if (sessionId != playbackSessionId || mp !== mediaPlayer) return@setOnErrorListener true
                Log.w(TAG, "MediaPlayer error ($what, $extra) for $url; trying next source")
                stopProgressPolling()
                scope.launch {
                    attemptStreamUrls(sessionId, urls, index + 1, allowCacheFallback)
                }
                true
            }
            player.setDataSource(appContext, Uri.parse(url), STREAM_HEADERS)
            player.prepareAsync()
        } catch (e: Exception) {
            Log.w(TAG, "Exception preparing stream $url; trying next source", e)
            attemptStreamUrls(sessionId, urls, index + 1, allowCacheFallback)
        }
    }

    private fun attemptCacheDownloadFallback(
        sessionId: Long,
        urls: List<String>,
        index: Int
    ) {
        if (sessionId != playbackSessionId) return
        if (index >= urls.size) {
            releaseMediaPlayer()
            _state.value = _state.value.copy(
                isPlaying = false,
                isLoading = false,
                errorMessage = "تعذر الاتصال بمصدر الصوت. تأكد من الاتصال بالإنترنت."
            )
            return
        }

        val url = urls[index]
        loadJob?.cancel()
        loadJob = scope.launch {
            val cachedFile = withContext(Dispatchers.IO) {
                downloadToCache(url)
            }
            if (!isActive || sessionId != playbackSessionId) return@launch
            if (cachedFile == null || !cachedFile.exists() || cachedFile.length() == 0L) {
                attemptCacheDownloadFallback(sessionId, urls, index + 1)
                return@launch
            }
            playFromLocalFile(sessionId, cachedFile, urls, index)
        }
    }

    private fun playFromLocalFile(
        sessionId: Long,
        file: File,
        urls: List<String>,
        index: Int
    ) {
        if (sessionId != playbackSessionId) return
        releaseMediaPlayer()
        val player = MediaPlayer()
        mediaPlayer = player
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setOnPreparedListener { mp ->
                if (sessionId != playbackSessionId || mp !== mediaPlayer) return@setOnPreparedListener
                try {
                    applyPlaybackSpeed(mp, playbackSpeedSetting)
                    mp.start()
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isLoading = false,
                        durationMs = mp.duration.coerceAtLeast(0),
                        isCurrentCached = true,
                        errorMessage = null
                    )
                    startProgressPolling()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to start cached file playback", e)
                    attemptCacheDownloadFallback(sessionId, urls, index + 1)
                }
            }
            player.setOnCompletionListener { mp ->
                if (sessionId != playbackSessionId || mp !== mediaPlayer) return@setOnCompletionListener
                handlePlaybackCompletion(mp)
            }
            player.setOnErrorListener { mp, what, extra ->
                if (sessionId != playbackSessionId || mp !== mediaPlayer) return@setOnErrorListener true
                Log.w(TAG, "Cached MediaPlayer error ($what, $extra) for ${file.name}")
                stopProgressPolling()
                file.delete()
                scope.launch {
                    attemptCacheDownloadFallback(sessionId, urls, index + 1)
                }
                true
            }
            FileInputStream(file).use { fis ->
                player.setDataSource(fis.fd)
            }
            player.prepareAsync()
        } catch (e: Exception) {
            Log.w(TAG, "Exception preparing local file ${file.name}", e)
            file.delete()
            attemptCacheDownloadFallback(sessionId, urls, index + 1)
        }
    }

    private fun downloadToCache(url: String): File? {
        val target = File(audioCacheDir, "${sha256Short(url)}.mp3")
        if (target.exists() && target.length() > 1024L) {
            return target
        }
        val tmp = File(audioCacheDir, "${target.name}.part")
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", STREAM_USER_AGENT)
                .header("Accept", STREAM_ACCEPT)
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "OkHttp fallback HTTP ${response.code} for $url")
                    return null
                }
                val contentType = response.header("Content-Type").orEmpty()
                if (contentType.startsWith("text/") || contentType.contains("xml") || contentType.contains("html")) {
                    Log.w(TAG, "OkHttp fallback unexpected Content-Type '$contentType' for $url")
                    return null
                }
                val body = response.body ?: return null
                val contentLength = body.contentLength()
                if (contentLength > MAX_CACHE_BYTES) {
                    Log.w(TAG, "OkHttp fallback skipped large file ($contentLength bytes) for $url")
                    return null
                }
                var totalRead = 0L
                body.byteStream().use { input ->
                    tmp.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            totalRead += read
                            if (totalRead > MAX_CACHE_BYTES) {
                                tmp.delete()
                                return null
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }
                if (totalRead <= 1024L) {
                    tmp.delete()
                    return null
                }
                if (target.exists()) target.delete()
                if (tmp.renameTo(target)) {
                    trimCacheIfNeeded()
                    target
                } else {
                    tmp.delete()
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "OkHttp fallback failed for $url", e)
            tmp.delete()
            null
        }
    }

    private fun trimCacheIfNeeded() {
        val files = audioCacheDir.listFiles()?.filter { it.isFile && it.extension == "mp3" } ?: return
        var totalSize = files.sumOf { it.length() }
        if (totalSize <= MAX_TOTAL_CACHE_BYTES) return
        files.sortedBy { it.lastModified() }.forEach { f ->
            if (totalSize <= MAX_TOTAL_CACHE_BYTES) return
            totalSize -= f.length()
            f.delete()
        }
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        if (player == null) {
            val req = lastRequest ?: return
            playStream(
                urls = req.urls,
                title = req.title,
                subtitle = req.subtitle,
                surahNumber = req.surahNumber,
                ayahNumber = req.ayahNumber,
                isTafsirAudio = req.isTafsirAudio,
                onSequenceComplete = req.onSequenceComplete
            )
            return
        }
        try {
            if (player.isPlaying) {
                player.pause()
                stopProgressPolling()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                applyPlaybackSpeed(player, playbackSpeedSetting)
                player.start()
                _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
                startProgressPolling()
            }
        } catch (_: IllegalStateException) {
            val req = lastRequest ?: return
            playStream(
                urls = req.urls,
                title = req.title,
                subtitle = req.subtitle,
                surahNumber = req.surahNumber,
                ayahNumber = req.ayahNumber,
                isTafsirAudio = req.isTafsirAudio,
                onSequenceComplete = req.onSequenceComplete
            )
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        try {
            val clamped = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
            player.seekTo(clamped)
            _state.value = _state.value.copy(progressMs = clamped)
        } catch (_: IllegalStateException) {
            // Ignore
        }
    }

    fun seekRelative(deltaMs: Int) {
        seekTo(_state.value.progressMs + deltaMs)
    }

    fun setRepeatCount(count: Int) {
        repeatSetting = count.coerceIn(1, 3)
        remainingRepeats = (repeatSetting - currentRepeatIdx).coerceAtLeast(0)
        _state.value = _state.value.copy(
            repeatCount = repeatSetting,
            currentRepeatIndex = currentRepeatIdx.coerceIn(1, repeatSetting)
        )
    }

    fun setPlaybackSpeed(speed: Float) {
        playbackSpeedSetting = speed.coerceIn(0.5f, 2.0f)
        mediaPlayer?.let { applyPlaybackSpeed(it, playbackSpeedSetting) }
        _state.value = _state.value.copy(playbackSpeed = playbackSpeedSetting)
    }

    private fun applyPlaybackSpeed(mp: MediaPlayer, speed: Float) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            try {
                val params = mp.playbackParams
                params.speed = speed.coerceIn(0.5f, 2.0f)
                mp.playbackParams = params
            } catch (_: Exception) {
                // Device codec may not support speed adjustment
            }
        }
    }

    private fun handlePlaybackCompletion(mp: MediaPlayer) {
        if (remainingRepeats > 0) {
            remainingRepeats--
            currentRepeatIdx++
            try {
                mp.seekTo(0)
                applyPlaybackSpeed(mp, playbackSpeedSetting)
                mp.start()
                _state.value = _state.value.copy(
                    currentRepeatIndex = currentRepeatIdx.coerceIn(1, repeatSetting),
                    progressMs = 0,
                    isPlaying = true,
                    errorMessage = null
                )
                return
            } catch (_: Exception) {
            }
        }
        stopProgressPolling()
        val callback = activeSequenceComplete
        currentRepeatIdx = 1
        _state.value = _state.value.copy(
            isPlaying = false,
            progressMs = _state.value.durationMs,
            currentRepeatIndex = 1,
            errorMessage = null
        )
        if (callback != null) {
            scope.launch { callback.invoke() }
        }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes <= 0) {
            _state.value = _state.value.copy(sleepTimerRemainingSec = 0)
            return
        }
        val totalSec = minutes * 60
        _state.value = _state.value.copy(sleepTimerRemainingSec = totalSec)
        sleepTimerJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0 && isActive) {
                delay(1000)
                remaining--
                _state.value = _state.value.copy(sleepTimerRemainingSec = remaining)
            }
            if (isActive && remaining == 0) {
                stopAll()
            }
        }
    }

    fun isAnyCached(urls: List<String>): Boolean =
        urls.any { url ->
            val f = File(audioCacheDir, "${sha256Short(url)}.mp3")
            f.exists() && f.length() > 1024L
        }

    fun downloadForOffline(urls: List<String>, onDone: (Boolean) -> Unit) {
        if (urls.isEmpty()) {
            onDone(false)
            return
        }
        _state.value = _state.value.copy(isDownloading = true)
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                var saved: File? = null
                for (u in urls) {
                    val result = downloadToCache(u)
                    if (result != null) {
                        saved = result
                        break
                    }
                }
                saved
            }
            val success = file != null && file.exists()
            _state.value = _state.value.copy(
                isDownloading = false,
                isCurrentCached = success || _state.value.isCurrentCached
            )
            onDone(success)
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun stopAll() {
        playbackSessionId++
        activeSequenceComplete = null
        currentRepeatIdx = 1
        remainingRepeats = 0
        loadJob?.cancel()
        loadJob = null
        stopProgressPolling()
        releaseMediaPlayer()
        val timerSec = _state.value.sleepTimerRemainingSec
        _state.value = AudioPlaybackState(
            sleepTimerRemainingSec = timerSec,
            repeatCount = repeatSetting,
            playbackSpeed = playbackSpeedSetting
        )
    }

    private fun releaseMediaPlayer() {
        val player = mediaPlayer ?: return
        mediaPlayer = null
        try {
            player.setOnPreparedListener(null)
            player.setOnCompletionListener(null)
            player.setOnErrorListener(null)
        } catch (_: Exception) {
        }
        releaseScope.launch {
            try {
                try {
                    if (player.isPlaying) player.stop()
                } catch (_: Exception) {
                }
                player.reset()
            } catch (_: Exception) {
            } finally {
                try {
                    player.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun startProgressPolling() {
        stopProgressPolling()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && try { player.isPlaying } catch (_: Exception) { false }) {
                    val pos = (try { player.currentPosition } catch (_: Exception) { 0 }).coerceAtLeast(0)
                    val dur = (try { player.duration } catch (_: Exception) { 0 }).coerceAtLeast(0)
                    val current = _state.value
                    if (pos != current.progressMs || dur != current.durationMs) {
                        _state.value = current.copy(
                            progressMs = pos,
                            durationMs = dur
                        )
                    }
                }
                delay(400)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopAll()
    }

    companion object {
        private const val TAG = "AudioPlayerManager"
        private const val MAX_CACHE_BYTES = 25L * 1024L * 1024L
        private const val MAX_TOTAL_CACHE_BYTES = 50L * 1024L * 1024L
        private const val STREAM_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        private const val STREAM_ACCEPT = "audio/mpeg, audio/*;q=0.9, */*;q=0.5"
        private val STREAM_HEADERS = mapOf(
            "User-Agent" to STREAM_USER_AGENT,
            "Accept" to STREAM_ACCEPT
        )
    }
}
