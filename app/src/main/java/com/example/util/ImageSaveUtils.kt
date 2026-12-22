package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ImageSaveUtils {

    /**
     * Saves a Bitmap to the device gallery via MediaStore (zero storage permission on API 29+).
     */
    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        fileNamePrefix: String = "elmushaf"
    ): Boolean = withContext(Dispatchers.IO) {
        val fileName = "${fileNamePrefix}_${System.currentTimeMillis()}.png"
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ElMushaf")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: return@withContext false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "تم حفظ الصورة في المعرض ✓", Toast.LENGTH_SHORT).show()
                }
                true
            } else {
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "ElMushaf"
                ).apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "تم حفظ الصورة في الصور/ElMushaf ✓", Toast.LENGTH_SHORT).show()
                }
                true
            }
        } catch (_: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "تعذر حفظ الصورة حاليًا", Toast.LENGTH_SHORT).show()
            }
            false
        }
    }

    suspend fun shareBitmapAsPng(
        context: Context,
        bitmap: Bitmap,
        chooserTitle: String = "مشاركة الصورة"
    ) = withContext(Dispatchers.IO) {
        try {
            val cacheDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val file = File(cacheDir, "elmushaf_share_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, chooserTitle))
            }
        } catch (_: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "تعذر مشاركة الصورة", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Renders a crisp midnight-navy & gold text poster PNG for Adhkar, Ruqyah, or Names of Allah.
     */
    fun renderTextPosterBitmap(
        context: Context,
        title: String,
        bodyLines: List<Pair<String, String>>,
        footer: String = "تطبيق سكينة — Sakina",
        width: Int = 1080,
        height: Int = 1350
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(AndroidColor.parseColor("#0A1322"), AndroidColor.parseColor("#0F1C31"), AndroidColor.parseColor("#08101E")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Gold border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = AndroidColor.parseColor("#CFA958")
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 36f, 36f, borderPaint)

        val cairoTypeface = try {
            ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }
        val amiriTypeface = try {
            ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
        } catch (_: Exception) {
            Typeface.SERIF
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E7CA7D")
            textSize = 54f
            typeface = cairoTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, width / 2f, 145f, titlePaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#2B3B52")
            strokeWidth = 2f
        }
        canvas.drawLine(140f, 185f, width - 140f, 185f, linePaint)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#F2F4F8")
            textSize = if (bodyLines.size > 6) 30f else 42f
            typeface = amiriTypeface
        }
        val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#DFBE70")
            textSize = if (bodyLines.size > 6) 24f else 28f
            typeface = cairoTypeface
        }

        val contentWidth = width - 160
        var y = 230f
        bodyLines.forEach { (main, sub) ->
            if (y > height - 180f) return@forEach
            val layout = StaticLayout.Builder.obtain(main, 0, main.length, textPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(10f, 1.15f)
                .build()
            canvas.save()
            canvas.translate(80f, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 14f
            if (sub.isNotBlank() && y < height - 140f) {
                val subLayout = StaticLayout.Builder.obtain(sub, 0, sub.length, sourcePaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .build()
                canvas.save()
                canvas.translate(80f, y)
                subLayout.draw(canvas)
                canvas.restore()
                y += subLayout.height + 28f
            } else {
                y += 18f
            }
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#DFBE70")
            textSize = 30f
            typeface = cairoTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(footer, width / 2f, height - 88f, footerPaint)
        return bmp
    }

    /**
     * Renders a compact 6-column poster of all 99 Names of Allah.
     */
    fun renderNamesPosterBitmap(
        context: Context,
        names: List<String>,
        width: Int = 1080,
        height: Int = 1920
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(AndroidColor.parseColor("#0A1322"), AndroidColor.parseColor("#0F1C31"), AndroidColor.parseColor("#08101E")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val cairoBold = try {
            ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }
        val amiri = try {
            ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
        } catch (_: Exception) {
            Typeface.SERIF
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#DFBE70")
            textSize = 52f
            typeface = cairoBold
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("أسماء الله الحسنى", width / 2f, 110f, titlePaint)

        val versePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E7CA7D")
            textSize = 36f
            typeface = amiri
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("﴿ وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا ﴾", width / 2f, 185f, versePaint)

        val cols = 6
        val padX = 48f
        val gap = 14f
        val cellW = (width - padX * 2 - gap * (cols - 1)) / cols
        val cellH = 74f
        val startY = 240f
        val cellFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#132033") }
        val cellStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = AndroidColor.parseColor("#2B3B52")
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E7CA7D")
            textSize = 27f
            typeface = amiri
            textAlign = Paint.Align.CENTER
        }

        names.take(99).forEachIndexed { idx, name ->
            val row = idx / cols
            val col = (cols - 1) - (idx % cols) // RTL right-to-left
            val x = padX + col * (cellW + gap)
            val y = startY + row * (cellH + gap)
            val rect = RectF(x, y, x + cellW, y + cellH)
            canvas.drawRoundRect(rect, 18f, 18f, cellFill)
            canvas.drawRoundRect(rect, 18f, 18f, cellStroke)
            canvas.drawText(name, rect.centerX(), rect.centerY() + 9f, namePaint)
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#B5BCC9")
            textSize = 26f
            typeface = cairoBold
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطبيق سكينة — Sakina", width / 2f, height - 70f, footerPaint)
        return bmp
    }
}
