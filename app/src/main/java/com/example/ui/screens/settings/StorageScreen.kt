package com.example.ui.screens.settings

import android.os.StatFs
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAppPalette
import com.example.util.ArabicUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private data class CachedAudioFile(
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val lastModified: Long
)

@Composable
fun StorageScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val accentFg = if (palette.isDark) palette.accentGold else palette.textPrimary
    var availableBytes by remember { mutableLongStateOf(0L) }
    var cachedFiles by remember { mutableStateOf<List<CachedAudioFile>>(emptyList()) }
    var refreshTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(refreshTick) {
        withContext(Dispatchers.IO) {
            availableBytes = try {
                StatFs(context.filesDir.absolutePath).availableBytes
            } catch (_: Exception) {
                0L
            }
            val dir = File(context.cacheDir, "quran_audio_cache")
            val items = dir.listFiles()
                ?.filter { it.isFile && it.length() > 0L }
                ?.sortedByDescending { it.lastModified() }
                ?.mapIndexed { idx, file ->
                    CachedAudioFile(
                        file = file,
                        name = "تلاوة محفوظة ${ArabicUtils.toArabicDigits(idx + 1)}",
                        sizeBytes = file.length(),
                        lastModified = file.lastModified()
                    )
                }.orEmpty()
            cachedFiles = items
        }
    }

    val freeGbText = remember(availableBytes) {
        val gb = availableBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
        ArabicUtils.toArabicDigits(String.format(Locale.US, "%.1f", gb).replace('.', ','))
    }
    val totalCachedBytes = remember(cachedFiles) { cachedFiles.sumOf { it.sizeBytes } }

    MidnightNavyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            MidnightTopBar(
                title = "إدارة التخزين",
                onBackClick = onBackClick,
                backTestTag = "storage_back_button"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "المساحة المتاحة في الجهاز: $freeGbText جيجا",
                fontFamily = CairoFontFamily,
                fontSize = 16.5.sp,
                color = accentFg.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .testTag("storage_free_space_text")
            )

            if (cachedFiles.isEmpty()) {
                Spacer(modifier = Modifier.height(42.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد ملفات محمّلة",
                        fontFamily = CairoFontFamily,
                        fontSize = 16.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("storage_empty_text")
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إجمالي المحفوظات: ${formatSizeArabic(totalCachedBytes)}",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.5.sp,
                        color = palette.textSecondary
                    )
                    OutlinedButton(
                        onClick = {
                            cachedFiles.forEach { it.file.delete() }
                            refreshTick++
                        },
                        border = BorderStroke(1.dp, palette.accentGoldSoft),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accentFg),
                        modifier = Modifier.testTag("storage_clear_all_button")
                    ) {
                        Text("حذف الكل", fontFamily = CairoFontFamily, fontSize = 12.5.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cachedFiles, key = { it.file.absolutePath }) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = palette.cardFill,
                            border = BorderStroke(1.dp, palette.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AudioFile,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "${formatSizeArabic(item.sizeBytes)} • ${ArabicUtils.formatRelativeTimeArabic(item.lastModified)}",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        color = palette.textSecondary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        item.file.delete()
                                        refreshTick++
                                    },
                                    modifier = Modifier.testTag("storage_delete_item")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف الملف",
                                        tint = palette.errorColor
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

private fun formatSizeArabic(bytes: Long): String {
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        "${ArabicUtils.toArabicDigits(String.format(Locale.US, "%.1f", mb).replace('.', ','))} ميجا"
    } else {
        val kb = (bytes / 1024L).coerceAtLeast(1L)
        "${ArabicUtils.toArabicDigits(kb.toInt())} ك.ب"
    }
}
