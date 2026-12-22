package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Generates offline MP3 speech files for custom reminders using the exact same
 * male Arabic neural voice (ar-SA-HamedNeural) used by the app's bundled
 * notification reminders. Files are stored in app-private internal storage so
 * scheduled reminders and previews play completely offline.
 */
object CustomReminderVoiceSynthesizer {
    private const val VOICE_NAME = "ar-SA-HamedNeural"
    private const val VOICE_LOCALE = "ar-SA"
    private const val OUTPUT_FORMAT = "audio-24khz-48kbitrate-mono-mp3"
    private const val TRUSTED_CLIENT_TOKEN = "6A5AA1D4EAFF4E9FB37E23D68491D6F4"
    private const val WSS_URL = "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/edge/v1"
    private const val SEC_MS_GEC_VERSION = "2-143.0.3650.96"
    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36 Edg/143.0.0.0"
    private const val ORIGIN = "chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold"
    private const val EDGE_COPYRIGHT = "Copyright (C) Microsoft Corporation. All rights reserved."
    private const val WIN_EPOCH_SECONDS = 11644473600L

    private val SWAP1_WORD = 0xEF0569FBu.toInt()
    private val SWAP1_SUM = 0x76F50F34u.toInt()
    private val SWAP1_PROD = 0xC3EFEA97u.toInt()
    private val SWAP2_WORD = 0xC31713DBu.toInt()
    private val SWAP2_SUM = 0x1881CE3Cu.toInt()
    private val SWAP2_PROD = 0x35BD1EC9u.toInt()
    private val MIX_FIRST = intArrayOf(
        0xCF98B111u.toInt(),
        0x87085B9Fu.toInt(),
        0x12CEB96Du.toInt(),
        0x257E1D83u.toInt()
    )
    private val MIX_SECOND = intArrayOf(
        0xA27416F5u.toInt(),
        0xD38396FFu.toInt(),
        0x7C932B89u.toInt(),
        0xBFA49F69u.toInt()
    )

    @Volatile
    private var clockOffsetMs: Long = 0L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    fun audioDir(context: Context): File =
        File(context.applicationContext.filesDir, "custom_reminders").apply {
            if (!exists()) mkdirs()
        }

    fun audioFile(context: Context, reminderId: String): File {
        val safeId = reminderId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(audioDir(context), "$safeId.mp3")
    }

    fun hasOfflineAudio(context: Context, reminderId: String): Boolean {
        val file = audioFile(context, reminderId)
        return file.exists() && file.length() > 1024L
    }

    fun deleteOfflineAudio(context: Context, reminderId: String) {
        try {
            audioFile(context, reminderId).delete()
        } catch (_: Exception) {
        }
    }

    suspend fun synthesizeToOfflineFile(
        context: Context,
        reminderId: String,
        rawText: String
    ): Result<File> = withContext(Dispatchers.IO) {
        val cleanText = rawText
            .replace("\r", " ")
            .replace("\n", " ")
            .trim()
        if (cleanText.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("النص فارغ"))
        }

        val target = audioFile(context, reminderId)
        val temp = File(target.parentFile, "${target.name}.tmp")

        var lastError: Throwable? = null
        for (attempt in 0..1) {
            try {
                val mp3Bytes = synthesizeBytes(cleanText)
                if (mp3Bytes.size < 512) {
                    throw IllegalStateException("ملف الصوت المستلم غير مكتمل")
                }
                temp.writeBytes(mp3Bytes)
                if (target.exists()) target.delete()
                if (!temp.renameTo(target)) {
                    temp.copyTo(target, overwrite = true)
                    temp.delete()
                }
                return@withContext Result.success(target)
            } catch (e: ClockSkewRetryException) {
                lastError = e
                if (attempt == 1) break
            } catch (e: Throwable) {
                lastError = e
                try {
                    if (temp.exists()) temp.delete()
                } catch (_: Exception) {
                }
                if (attempt == 1) break
            }
        }
        Result.failure(lastError ?: IllegalStateException("تعذر توليد الصوت"))
    }

    fun playOfflineFileOnce(
        context: Context,
        file: File,
        onComplete: () -> Unit = {}
    ) {
        if (!file.exists() || file.length() <= 0L) {
            onComplete()
            return
        }
        val mainHandler = Handler(Looper.getMainLooper())
        val finished = AtomicBoolean(false)
        var mp: MediaPlayer? = null

        fun finish() {
            if (!finished.compareAndSet(false, true)) return
            try {
                mp?.let { player ->
                    if (player.isPlaying) player.stop()
                    player.release()
                }
            } catch (_: Exception) {
            }
            mp = null
            onComplete()
        }

        mainHandler.post {
            try {
                val player = MediaPlayer()
                mp = player
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                player.setDataSource(file.absolutePath)
                player.setOnCompletionListener { finish() }
                player.setOnErrorListener { _, _, _ ->
                    finish()
                    true
                }
                player.setOnPreparedListener { ready ->
                    ready.start()
                    mainHandler.postDelayed({ finish() }, 18_000L)
                }
                player.prepareAsync()
            } catch (_: Exception) {
                finish()
            }
        }
    }

    private suspend fun synthesizeBytes(text: String): ByteArray =
        suspendCancellableCoroutine { cont ->
            val finished = AtomicBoolean(false)
            val audioStream = ByteArrayOutputStream()
            val connId = UUID.randomUUID().toString().replace("-", "")
            val reqId = randomHex(16)
            val secMsGec = generateSecMsGec(TRUSTED_CLIENT_TOKEN)
            val wsUrl = "$WSS_URL?TrustedClientToken=$TRUSTED_CLIENT_TOKEN&Sec-MS-GEC=$secMsGec&Sec-MS-GEC-Version=$SEC_MS_GEC_VERSION&ConnectionId=$connId"

            val request = Request.Builder()
                .url(wsUrl)
                .header("Pragma", "no-cache")
                .header("Cache-Control", "no-cache")
                .header("Origin", ORIGIN)
                .header("User-Agent", USER_AGENT)
                .header("Cookie", "muid=${randomHex(16).uppercase(Locale.US)};")
                .build()

            val socketRef = arrayOfNulls<WebSocket>(1)

            fun succeed(bytes: ByteArray) {
                if (finished.compareAndSet(false, true)) {
                    try {
                        socketRef[0]?.close(1000, "done")
                    } catch (_: Exception) {
                    }
                    if (cont.isActive) cont.resume(bytes)
                }
            }

            fun fail(err: Throwable) {
                if (finished.compareAndSet(false, true)) {
                    try {
                        socketRef[0]?.cancel()
                    } catch (_: Exception) {
                    }
                    if (cont.isActive) cont.resumeWith(Result.failure(err))
                }
            }

            val ws = client.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    val configMsg = "Content-Type:application/json; charset=utf-8\r\n" +
                        "Path:speech.config\r\n\r\n" +
                        """{"context":{"synthesis":{"audio":{"metadataoptions":{"sentenceBoundaryEnabled":"false","wordBoundaryEnabled":"false"},"outputFormat":"$OUTPUT_FORMAT"}}}}"""
                    webSocket.send(configMsg)

                    val ssml = """<speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" xmlns:mstts="https://www.w3.org/2001/mstts" xml:lang="$VOICE_LOCALE"><voice name="$VOICE_NAME"><prosody pitch="+0Hz" rate="-8%" volume="+0%">${escapeXml(text)}</prosody></voice></speak>"""
                    val ssmlMsg = "X-RequestId:$reqId\r\n" +
                        "Content-Type:application/ssml+xml\r\n" +
                        "Path:ssml\r\n\r\n" +
                        ssml
                    webSocket.send(ssmlMsg)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    if (text.contains("Path:turn.end")) {
                        val bytes = audioStream.toByteArray()
                        if (bytes.isNotEmpty()) {
                            succeed(bytes)
                        } else {
                            fail(IllegalStateException("لم يصل صوت من الخدمة"))
                        }
                    }
                }

                override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                    val raw = bytes.toByteArray()
                    if (raw.size <= 2) return
                    val headerLen = ((raw[0].toInt() and 0xFF) shl 8) or (raw[1].toInt() and 0xFF)
                    val audioStart = 2 + headerLen
                    if (audioStart < raw.size) {
                        val header = String(raw, 2, headerLen.coerceAtMost(raw.size - 2), Charsets.UTF_8)
                        if (header.contains("Path:audio")) {
                            audioStream.write(raw, audioStart, raw.size - audioStart)
                        }
                    }
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    val collected = audioStream.toByteArray()
                    if (collected.isNotEmpty()) {
                        succeed(collected)
                    } else if (!finished.get()) {
                        fail(IllegalStateException("انقطع الاتصال قبل اكتمال الصوت"))
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    if (response?.code == 403) {
                        val dateHeader = response.header("Date")
                        if (!dateHeader.isNullOrBlank()) {
                            val serverMs = parseHttpDateMs(dateHeader)
                            if (serverMs != null) {
                                clockOffsetMs = serverMs - System.currentTimeMillis()
                                fail(ClockSkewRetryException())
                                return
                            }
                        }
                    }
                    fail(t)
                }
            })
            socketRef[0] = ws

            cont.invokeOnCancellation {
                if (finished.compareAndSet(false, true)) {
                    ws.cancel()
                }
            }
        }

    private class ClockSkewRetryException : Exception("clock skew retry")

    private fun generateSecMsGec(trustedClientToken: String): String {
        val ticksSeconds = ((System.currentTimeMillis() + clockOffsetMs) / 1000L) + WIN_EPOCH_SECONDS
        val rounded = ticksSeconds - (ticksSeconds % 300L)
        val windowsTicks = rounded * 10_000_000L
        val message = (EDGE_COPYRIGHT + windowsTicks.toString() + trustedClientToken).toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(message)
        val checksum = cs64(message, digest)
        return "${toUpperHex(checksum)}-${toUpperHex(digest)}"
    }

    private fun cs64(message: ByteArray, digest: ByteArray): ByteArray {
        val firstKey = readIntLE(digest, 0) or 1
        val secondKey = readIntLE(digest, 4) or 1
        val paddedLen = ((message.size + 7) / 8) * 8
        val padded = ByteArray(paddedLen)
        System.arraycopy(message, 0, padded, 0, message.size)

        var swapSum = 0
        var lastSwap = 0
        var mix = 0
        var mixSum = 0
        var offset = 0
        while (offset < padded.size) {
            val firstWord = readIntLE(padded, offset)
            val secondWord = readIntLE(padded, offset + 4)
            val firstSwap = swapTerm(firstWord, firstKey, SWAP1_WORD, SWAP1_SUM, SWAP1_PROD)
            lastSwap = swapTerm(secondWord, secondKey, SWAP2_WORD, SWAP2_SUM, SWAP2_PROD)
            swapSum += firstSwap + lastSwap
            mix = swapAndMultiply((mix + firstWord) * firstKey, MIX_FIRST)
            mixSum += mix
            mix = swapAndMultiply((mix + secondWord) * secondKey, MIX_SECOND)
            mixSum += mix
            offset += 8
        }
        val checksum = ByteArray(8)
        writeIntLE(checksum, 0, lastSwap xor mix)
        writeIntLE(checksum, 4, swapSum xor mixSum)
        return checksum
    }

    private fun swapTerm(word: Int, key: Int, swappedWord: Int, swappedSum: Int, swappedProduct: Int): Int {
        val sum = word * key + swapHalves(word) * swappedWord
        val product = swapHalves(sum) * swappedSum
        return swapHalves(product) * swappedProduct + product
    }

    private fun swapAndMultiply(initial: Int, multipliers: IntArray): Int {
        var value = initial
        for (multiplier in multipliers) {
            value = swapHalves(value) * multiplier
        }
        return value
    }

    private fun swapHalves(value: Int): Int = (value shl 16) or (value ushr 16)

    private fun readIntLE(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)

    private fun writeIntLE(bytes: ByteArray, offset: Int, value: Int) {
        bytes[offset] = (value and 0xFF).toByte()
        bytes[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        bytes[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        bytes[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    private fun toUpperHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format(Locale.US, "%02X", b.toInt() and 0xFF))
        }
        return sb.toString()
    }

    private fun randomHex(byteCount: Int): String {
        val bytes = ByteArray(byteCount)
        SecureRandom().nextBytes(bytes)
        val sb = StringBuilder(byteCount * 2)
        for (b in bytes) {
            sb.append(String.format(Locale.US, "%02x", b.toInt() and 0xFF))
        }
        return sb.toString()
    }

    private fun escapeXml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    private fun parseHttpDateMs(dateHeader: String): Long? {
        return try {
            val fmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("GMT")
            }
            fmt.parse(dateHeader)?.time
        } catch (_: Exception) {
            null
        }
    }
}
