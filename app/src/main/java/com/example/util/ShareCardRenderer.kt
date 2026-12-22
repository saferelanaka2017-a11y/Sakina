package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ShareCardPalette(
    val nameArabic: String,
    val startColor: Int,
    val endColor: Int,
    val accentColor: Int = Color.parseColor("#E7CA83"),
    val textColor: Int = Color.parseColor("#F7E5B8"),
    val signatureColor: Int = Color.parseColor("#F5E6C4"),
    val backgroundResId: Int? = null,
    val isDark: Boolean = true
)

val ShareCardPalettes = listOf(
    ShareCardPalette(
        nameArabic = "زليج",
        startColor = Color.parseColor("#0D3B2E"),
        endColor = Color.parseColor("#082820"),
        accentColor = Color.parseColor("#E7CA83"),
        textColor = Color.parseColor("#F7E9C4"),
        signatureColor = Color.parseColor("#EAD9A9"),
        backgroundResId = R.drawable.bg_card_a01_zellige,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "مشربية",
        startColor = Color.parseColor("#DECBA6"),
        endColor = Color.parseColor("#CBB187"),
        accentColor = Color.parseColor("#5C4014"),
        textColor = Color.parseColor("#0E2D24"),
        signatureColor = Color.parseColor("#2B463B"),
        backgroundResId = R.drawable.bg_card_a02_mashrabiya,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "محراب",
        startColor = Color.parseColor("#134B4E"),
        endColor = Color.parseColor("#08252B"),
        accentColor = Color.parseColor("#E7CA83"),
        textColor = Color.parseColor("#F9EED1"),
        signatureColor = Color.parseColor("#E7D6AA"),
        backgroundResId = R.drawable.bg_card_a03_mihrab,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "مائي",
        startColor = Color.parseColor("#F6F3EB"),
        endColor = Color.parseColor("#E8ECE8"),
        accentColor = Color.parseColor("#2B5C4E"),
        textColor = Color.parseColor("#0E3026"),
        signatureColor = Color.parseColor("#355B4F"),
        backgroundResId = R.drawable.bg_card_a04_watercolor,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "فوانيس",
        startColor = Color.parseColor("#28193B"),
        endColor = Color.parseColor("#140B21"),
        accentColor = Color.parseColor("#F0C975"),
        textColor = Color.parseColor("#FAF0D7"),
        signatureColor = Color.parseColor("#E8D39E"),
        backgroundResId = R.drawable.bg_card_a05_lanterns,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "زيتون",
        startColor = Color.parseColor("#E2E6D5"),
        endColor = Color.parseColor("#CDD3BC"),
        accentColor = Color.parseColor("#395031"),
        textColor = Color.parseColor("#183020"),
        signatureColor = Color.parseColor("#3B5136"),
        backgroundResId = R.drawable.bg_card_a06_olive,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "أفق المسجد",
        startColor = Color.parseColor("#3A2B4C"),
        endColor = Color.parseColor("#9C706B"),
        accentColor = Color.parseColor("#F3D999"),
        textColor = Color.parseColor("#FFF5DE"),
        signatureColor = Color.parseColor("#F1DFB5"),
        backgroundResId = R.drawable.bg_card_a07_skyline,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "مخمل",
        startColor = Color.parseColor("#541925"),
        endColor = Color.parseColor("#2D0B12"),
        accentColor = Color.parseColor("#E7CA83"),
        textColor = Color.parseColor("#F9EBD0"),
        signatureColor = Color.parseColor("#E8D3A4"),
        backgroundResId = R.drawable.bg_card_a08_velvet,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "إطار",
        startColor = Color.parseColor("#EFE9D8"),
        endColor = Color.parseColor("#DFD4BA"),
        accentColor = Color.parseColor("#7A5B21"),
        textColor = Color.parseColor("#0D2F25"),
        signatureColor = Color.parseColor("#4B5B4A"),
        backgroundResId = R.drawable.bg_card_a09_frame,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "تلال",
        startColor = Color.parseColor("#184534"),
        endColor = Color.parseColor("#0C281E"),
        accentColor = Color.parseColor("#E7CA83"),
        textColor = Color.parseColor("#F7EBD0"),
        signatureColor = Color.parseColor("#E6D4A7"),
        backgroundResId = R.drawable.bg_card_a10_papercut,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "أروقة",
        startColor = Color.parseColor("#3B4063"),
        endColor = Color.parseColor("#262238"),
        accentColor = Color.parseColor("#F1D7A4"),
        textColor = Color.parseColor("#FBF1DC"),
        signatureColor = Color.parseColor("#E9D7B2"),
        backgroundResId = R.drawable.bg_card_a11_arcade,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "نجوم",
        startColor = Color.parseColor("#14233C"),
        endColor = Color.parseColor("#0B1424"),
        accentColor = Color.parseColor("#F0CE7D"),
        textColor = Color.parseColor("#FAF0D6"),
        signatureColor = Color.parseColor("#E8D3A0"),
        backgroundResId = R.drawable.bg_card_a12_stars,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "كسوة",
        startColor = Color.parseColor("#141414"),
        endColor = Color.parseColor("#0A0A0A"),
        accentColor = Color.parseColor("#E8C46D"),
        textColor = Color.parseColor("#FAF0D3"),
        signatureColor = Color.parseColor("#E8C97A"),
        backgroundResId = R.drawable.bg_card_a13_kiswa,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "تدرج",
        startColor = Color.parseColor("#2E6D61"),
        endColor = Color.parseColor("#1C525A"),
        accentColor = Color.parseColor("#F2D89B"),
        textColor = Color.parseColor("#FBF3DF"),
        signatureColor = Color.parseColor("#E9DFC0"),
        backgroundResId = R.drawable.bg_card_a14_gradient,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "كتان",
        startColor = Color.parseColor("#D8DCCB"),
        endColor = Color.parseColor("#C7CCB8"),
        accentColor = Color.parseColor("#6B5326"),
        textColor = Color.parseColor("#142F25"),
        signatureColor = Color.parseColor("#3E4E3D"),
        backgroundResId = R.drawable.bg_card_a15_linen,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "أشرطة",
        startColor = Color.parseColor("#F5F0DF"),
        endColor = Color.parseColor("#EAE2CC"),
        accentColor = Color.parseColor("#174433"),
        textColor = Color.parseColor("#0E3226"),
        signatureColor = Color.parseColor("#305344"),
        backgroundResId = R.drawable.bg_card_a16_strips,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "زيتوني هادئ",
        startColor = Color.parseColor("#B8BE9C"),
        endColor = Color.parseColor("#E6E7D6"),
        accentColor = Color.parseColor("#3A4728"),
        textColor = Color.parseColor("#1D2B19"),
        signatureColor = Color.parseColor("#3E4D31"),
        backgroundResId = R.drawable.bg_card_c01_muted_olive,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "فخاري هادئ",
        startColor = Color.parseColor("#B67F68"),
        endColor = Color.parseColor("#EADAD0"),
        accentColor = Color.parseColor("#5B2E1E"),
        textColor = Color.parseColor("#2E1912"),
        signatureColor = Color.parseColor("#5C3728"),
        backgroundResId = R.drawable.bg_card_c02_muted_terracotta,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "رمادي أزرق",
        startColor = Color.parseColor("#AAB5C0"),
        endColor = Color.parseColor("#E4E8EC"),
        accentColor = Color.parseColor("#243E52"),
        textColor = Color.parseColor("#112534"),
        signatureColor = Color.parseColor("#334E61"),
        backgroundResId = R.drawable.bg_card_c03_muted_slate,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "مرمية هادئة",
        startColor = Color.parseColor("#A5B8A8"),
        endColor = Color.parseColor("#E2EAE1"),
        accentColor = Color.parseColor("#244834"),
        textColor = Color.parseColor("#122B1E"),
        signatureColor = Color.parseColor("#304F3C"),
        backgroundResId = R.drawable.bg_card_c04_muted_sage,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "كثبان النهار",
        startColor = Color.parseColor("#7EB4D9"),
        endColor = Color.parseColor("#E0C397"),
        accentColor = Color.parseColor("#4D3618"),
        textColor = Color.parseColor("#102D24"),
        signatureColor = Color.parseColor("#3C3A26"),
        backgroundResId = R.drawable.bg_card_d01_dunes_day,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "غروب الكثبان",
        startColor = Color.parseColor("#4A345C"),
        endColor = Color.parseColor("#A66052"),
        accentColor = Color.parseColor("#F4D594"),
        textColor = Color.parseColor("#FFF4DE"),
        signatureColor = Color.parseColor("#F0DCB3"),
        backgroundResId = R.drawable.bg_card_d02_dunes_sunset,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "ضوء النافذة",
        startColor = Color.parseColor("#EFE6D5"),
        endColor = Color.parseColor("#D8C9AE"),
        accentColor = Color.parseColor("#664A21"),
        textColor = Color.parseColor("#1E2820"),
        signatureColor = Color.parseColor("#4C4633"),
        backgroundResId = R.drawable.bg_card_g01_window_light,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "نافذة مسائية",
        startColor = Color.parseColor("#243447"),
        endColor = Color.parseColor("#131E2B"),
        accentColor = Color.parseColor("#EED291"),
        textColor = Color.parseColor("#F9F0DC"),
        signatureColor = Color.parseColor("#E5D5B2"),
        backgroundResId = R.drawable.bg_card_g02_window_blue,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "رخام أبيض",
        startColor = Color.parseColor("#F7F7F5"),
        endColor = Color.parseColor("#E2E3E1"),
        accentColor = Color.parseColor("#244E40"),
        textColor = Color.parseColor("#132621"),
        signatureColor = Color.parseColor("#3E504B"),
        backgroundResId = R.drawable.bg_card_k01_marble_white,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "رخام بيج",
        startColor = Color.parseColor("#F2EAE0"),
        endColor = Color.parseColor("#DECDBB"),
        accentColor = Color.parseColor("#644922"),
        textColor = Color.parseColor("#242019"),
        signatureColor = Color.parseColor("#544634"),
        backgroundResId = R.drawable.bg_card_k02_marble_beige,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "رخام داكن",
        startColor = Color.parseColor("#252729"),
        endColor = Color.parseColor("#121314"),
        accentColor = Color.parseColor("#E8C87A"),
        textColor = Color.parseColor("#F7EED8"),
        signatureColor = Color.parseColor("#DFCFA8"),
        backgroundResId = R.drawable.bg_card_k03_marble_dark,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "جبال الضباب",
        startColor = Color.parseColor("#E3EBEF"),
        endColor = Color.parseColor("#B5C4CE"),
        accentColor = Color.parseColor("#244354"),
        textColor = Color.parseColor("#122A38"),
        signatureColor = Color.parseColor("#314E5E"),
        backgroundResId = R.drawable.bg_card_m01_mountains_fog,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "جبال الفجر",
        startColor = Color.parseColor("#F2D9DC"),
        endColor = Color.parseColor("#8B5F7A"),
        accentColor = Color.parseColor("#522843"),
        textColor = Color.parseColor("#2B1B29"),
        signatureColor = Color.parseColor("#4E3249"),
        backgroundResId = R.drawable.bg_card_m02_mountains_dawn,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "جبال خضراء",
        startColor = Color.parseColor("#D5E7DA"),
        endColor = Color.parseColor("#426A56"),
        accentColor = Color.parseColor("#19422E"),
        textColor = Color.parseColor("#112F23"),
        signatureColor = Color.parseColor("#244B3A"),
        backgroundResId = R.drawable.bg_card_m03_mountains_green,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "نخيل الغروب",
        startColor = Color.parseColor("#3D2542"),
        endColor = Color.parseColor("#C76B3E"),
        accentColor = Color.parseColor("#F7DC99"),
        textColor = Color.parseColor("#FFF6E3"),
        signatureColor = Color.parseColor("#F2DFB6"),
        backgroundResId = R.drawable.bg_card_n01_palms_sunset,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "نخيل الفجر",
        startColor = Color.parseColor("#253057"),
        endColor = Color.parseColor("#C4948B"),
        accentColor = Color.parseColor("#F5DFAD"),
        textColor = Color.parseColor("#FFF5E6"),
        signatureColor = Color.parseColor("#F0DFC2"),
        backgroundResId = R.drawable.bg_card_n02_palms_fajr,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "ورق كريمي",
        startColor = Color.parseColor("#F5EDD9"),
        endColor = Color.parseColor("#E6D9BB"),
        accentColor = Color.parseColor("#664B1F"),
        textColor = Color.parseColor("#192E24"),
        signatureColor = Color.parseColor("#4B4734"),
        backgroundResId = R.drawable.bg_card_p01_paper_cream,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "ورق قديم",
        startColor = Color.parseColor("#E2CEAC"),
        endColor = Color.parseColor("#C9B087"),
        accentColor = Color.parseColor("#543A16"),
        textColor = Color.parseColor("#241B10"),
        signatureColor = Color.parseColor("#4A3A24"),
        backgroundResId = R.drawable.bg_card_p02_paper_old,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "ورق أبيض",
        startColor = Color.parseColor("#F8F6F2"),
        endColor = Color.parseColor("#EBE8E1"),
        accentColor = Color.parseColor("#1F4C3D"),
        textColor = Color.parseColor("#102820"),
        signatureColor = Color.parseColor("#3B524A"),
        backgroundResId = R.drawable.bg_card_p03_paper_white,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "هلال فيروزي",
        startColor = Color.parseColor("#0D323A"),
        endColor = Color.parseColor("#061C22"),
        accentColor = Color.parseColor("#F0D38E"),
        textColor = Color.parseColor("#FBF3DF"),
        signatureColor = Color.parseColor("#E5D8B5"),
        backgroundResId = R.drawable.bg_card_q01_night_crescent,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "نجوم السماء",
        startColor = Color.parseColor("#162140"),
        endColor = Color.parseColor("#0B1124"),
        accentColor = Color.parseColor("#F2D287"),
        textColor = Color.parseColor("#FBF2DC"),
        signatureColor = Color.parseColor("#E8D6AC"),
        backgroundResId = R.drawable.bg_card_q02_night_stars,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "هلال الليل",
        startColor = Color.parseColor("#102447"),
        endColor = Color.parseColor("#07142B"),
        accentColor = Color.parseColor("#F2D48E"),
        textColor = Color.parseColor("#FCF4DF"),
        signatureColor = Color.parseColor("#E6D7B0"),
        backgroundResId = R.drawable.bg_card_q03_night_teal,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "مطر أزرق",
        startColor = Color.parseColor("#1A3045"),
        endColor = Color.parseColor("#0D1B29"),
        accentColor = Color.parseColor("#EED394"),
        textColor = Color.parseColor("#F8F1E1"),
        signatureColor = Color.parseColor("#DCE0E3"),
        backgroundResId = R.drawable.bg_card_w01_rain_blue,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "مطر دافئ",
        startColor = Color.parseColor("#3B281E"),
        endColor = Color.parseColor("#1C120D"),
        accentColor = Color.parseColor("#F2C97D"),
        textColor = Color.parseColor("#FCF1DB"),
        signatureColor = Color.parseColor("#E8D3AD"),
        backgroundResId = R.drawable.bg_card_w02_rain_warm,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "بدر الليل",
        startColor = Color.parseColor("#0F1D3A"),
        endColor = Color.parseColor("#142852"),
        accentColor = Color.parseColor("#F2D99B"),
        textColor = Color.parseColor("#FCF5E3"),
        signatureColor = Color.parseColor("#E6D9B5"),
        backgroundResId = R.drawable.bg_card_h01_moon_navy,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "زمرد مذهب",
        startColor = Color.parseColor("#1B2D24"),
        endColor = Color.parseColor("#0E3B33"),
        accentColor = Color.parseColor("#F0CF7F"),
        textColor = Color.parseColor("#FBF2DC"),
        signatureColor = Color.parseColor("#E8D4A2"),
        backgroundResId = R.drawable.bg_card_h02_emerald_gold,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "فجر خوخي",
        startColor = Color.parseColor("#F8D4C2"),
        endColor = Color.parseColor("#B597AF"),
        accentColor = Color.parseColor("#593246"),
        textColor = Color.parseColor("#301A28"),
        signatureColor = Color.parseColor("#57354A"),
        backgroundResId = R.drawable.bg_card_h03_dawn_peach,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "أضواء الخزامى",
        startColor = Color.parseColor("#392F61"),
        endColor = Color.parseColor("#7E6B9E"),
        accentColor = Color.parseColor("#F5DFB0"),
        textColor = Color.parseColor("#FFF8EB"),
        signatureColor = Color.parseColor("#EFE3F5"),
        backgroundResId = R.drawable.bg_card_h04_lavender_bokeh,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "شفق فيروزي",
        startColor = Color.parseColor("#0B262B"),
        endColor = Color.parseColor("#0F363B"),
        accentColor = Color.parseColor("#F0D99B"),
        textColor = Color.parseColor("#F5FCF9"),
        signatureColor = Color.parseColor("#CBE8DF"),
        backgroundResId = R.drawable.bg_card_h05_aurora_teal,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "شفق بنفسجي",
        startColor = Color.parseColor("#3B1C38"),
        endColor = Color.parseColor("#24193E"),
        accentColor = Color.parseColor("#F4D9A0"),
        textColor = Color.parseColor("#FCF3F8"),
        signatureColor = Color.parseColor("#E6D0E8"),
        backgroundResId = R.drawable.bg_card_h06_aurora_violet,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "أشعة ذهبية",
        startColor = Color.parseColor("#F6DFAD"),
        endColor = Color.parseColor("#C28A5B"),
        accentColor = Color.parseColor("#522E12"),
        textColor = Color.parseColor("#2B180A"),
        signatureColor = Color.parseColor("#59371B"),
        backgroundResId = R.drawable.bg_card_h07_golden_rays,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "وهج عاجي",
        startColor = Color.parseColor("#FAF8F0"),
        endColor = Color.parseColor("#ECE4D1"),
        accentColor = Color.parseColor("#6B5125"),
        textColor = Color.parseColor("#1D2E25"),
        signatureColor = Color.parseColor("#4C4A36"),
        backgroundResId = R.drawable.bg_card_h08_ivory_glow,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "نور السماء",
        startColor = Color.parseColor("#E1F2FC"),
        endColor = Color.parseColor("#EDF4F9"),
        accentColor = Color.parseColor("#1E4761"),
        textColor = Color.parseColor("#0F2A3B"),
        signatureColor = Color.parseColor("#2F556D"),
        backgroundResId = R.drawable.bg_card_h09_sky_light,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "أضواء الورد",
        startColor = Color.parseColor("#4A2135"),
        endColor = Color.parseColor("#8A4E61"),
        accentColor = Color.parseColor("#F5DFB0"),
        textColor = Color.parseColor("#FFF4F0"),
        signatureColor = Color.parseColor("#F0D7DC"),
        backgroundResId = R.drawable.bg_card_h10_rose_bokeh,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "رمل دافئ",
        startColor = Color.parseColor("#F5ECD8"),
        endColor = Color.parseColor("#DCC9AE"),
        accentColor = Color.parseColor("#614521"),
        textColor = Color.parseColor("#261D12"),
        signatureColor = Color.parseColor("#54432D"),
        backgroundResId = R.drawable.bg_card_h11_sand_warm,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "نجوم زرقاء",
        startColor = Color.parseColor("#0C1830"),
        endColor = Color.parseColor("#1F3866"),
        accentColor = Color.parseColor("#F2D794"),
        textColor = Color.parseColor("#FAF4E3"),
        signatureColor = Color.parseColor("#D8E2F2"),
        backgroundResId = R.drawable.bg_card_h12_blue_stars,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "وهج عنابي",
        startColor = Color.parseColor("#3B1B24"),
        endColor = Color.parseColor("#571B30"),
        accentColor = Color.parseColor("#F2D38E"),
        textColor = Color.parseColor("#FCF2E3"),
        signatureColor = Color.parseColor("#EBD4B7"),
        backgroundResId = R.drawable.bg_card_h13_burgundy_glow,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "ضباب المرمية",
        startColor = Color.parseColor("#F1F5EE"),
        endColor = Color.parseColor("#C9D6C9"),
        accentColor = Color.parseColor("#274C38"),
        textColor = Color.parseColor("#142C20"),
        signatureColor = Color.parseColor("#365443"),
        backgroundResId = R.drawable.bg_card_h14_sage_mist,
        isDark = false
    ),
    ShareCardPalette(
        nameArabic = "أشعة البحر",
        startColor = Color.parseColor("#4E8CB8"),
        endColor = Color.parseColor("#133D5E"),
        accentColor = Color.parseColor("#F6E3AF"),
        textColor = Color.parseColor("#FFFFFF"),
        signatureColor = Color.parseColor("#DCEBF5"),
        backgroundResId = R.drawable.bg_card_h15_ocean_rays,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "فحم مذهب",
        startColor = Color.parseColor("#1F1B15"),
        endColor = Color.parseColor("#171410"),
        accentColor = Color.parseColor("#EDCA74"),
        textColor = Color.parseColor("#FAF0D6"),
        signatureColor = Color.parseColor("#E6CF95"),
        backgroundResId = R.drawable.bg_card_h16_charcoal_gold,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "وهج الفجر",
        startColor = Color.parseColor("#2B3459"),
        endColor = Color.parseColor("#D4A899"),
        accentColor = Color.parseColor("#F7E0AC"),
        textColor = Color.parseColor("#FFF8EE"),
        signatureColor = Color.parseColor("#F2E2CE"),
        backgroundResId = R.drawable.bg_card_h17_fajr_glow,
        isDark = true
    ),
    ShareCardPalette(
        nameArabic = "أضواء الفيروز",
        startColor = Color.parseColor("#183E45"),
        endColor = Color.parseColor("#1D5E63"),
        accentColor = Color.parseColor("#F2DFA8"),
        textColor = Color.parseColor("#F5FCFA"),
        signatureColor = Color.parseColor("#D0E8E6"),
        backgroundResId = R.drawable.bg_card_h18_teal_bokeh,
        isDark = true
    )
) + ShareCardFramePalettes

object ShareCardRenderer {

    suspend fun shareCardAsPng(
        context: Context,
        verseText: String,
        surahRef: String,
        signature: String,
        palette: ShareCardPalette,
        headerText: String? = null,
        gradeText: String? = null,
        isQuranic: Boolean = false,
        isSquare: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val width = 1080
            val height = if (isSquare) 1080 else 1350
            val bitmap = renderCardBitmap(context, verseText, surahRef, signature, palette, headerText, gradeText, isQuranic, width, height)

            val dir = File(context.cacheDir, "cards").apply { mkdirs() }
            val outFile = File(dir, "mushaf_card_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val cleanHeader = headerText?.trim().orEmpty()
            val sourceLine = buildString {
                if (surahRef.isNotBlank()) append(surahRef)
                if (!gradeText.isNullOrBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(gradeText)
                }
            }

            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_TEXT,
                        buildString {
                            if (cleanHeader.isNotEmpty()) append("$cleanHeader\n")
                            append(verseText)
                            if (sourceLine.isNotEmpty()) append("\n$sourceLine")
                            if (signature.isNotBlank()) append("\n$signature")
                        }
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "مشاركة البطاقة كصورة"))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun saveCardToGallery(
        context: Context,
        verseText: String,
        surahRef: String,
        signature: String,
        palette: ShareCardPalette,
        headerText: String? = null,
        gradeText: String? = null,
        isQuranic: Boolean = false,
        isSquare: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val width = 1080
            val height = if (isSquare) 1080 else 1350
            val bitmap = renderCardBitmap(context, verseText, surahRef, signature, palette, headerText, gradeText, isQuranic, width, height)
            val ok = ImageSaveUtils.saveBitmapToGallery(context, bitmap, "mushaf_card")
            bitmap.recycle()
            ok
        } catch (_: Exception) {
            false
        }
    }

    private fun renderCardBitmap(
        context: Context,
        verseText: String,
        surahRef: String,
        signature: String,
        palette: ShareCardPalette,
        headerText: String?,
        gradeText: String?,
        isQuranic: Boolean,
        width: Int,
        height: Int
    ): Bitmap {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Draw real artwork wallpaper (center-cropped) or gradient fallback
            val bgRes = palette.backgroundResId
            val bgBitmap = bgRes?.let { BitmapFactory.decodeResource(context.resources, it) }
            if (bgBitmap != null) {
                drawCenterCrop(canvas, bgBitmap, width, height)
                bgBitmap.recycle()
                // Subtle scrim to guarantee high contrast for Arabic typography
                val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (palette.isDark) Color.argb(48, 0, 0, 0) else Color.argb(26, 255, 255, 255)
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)
            } else {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, width.toFloat(), height.toFloat(),
                        palette.startColor, palette.endColor,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    color = palette.accentColor
                }
                canvas.drawRoundRect(RectF(52f, 52f, width - 52f, height - 52f), 42f, 42f, framePaint)
            }

            val amiri = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
            val amiriQuran = if (isQuranic) {
                ResourcesCompat.getFont(context, R.font.amiri_quran) ?: amiri
            } else {
                amiri
            }
            val cairo = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.SANS_SERIF

            // Top Brand Header with matching light/dark open-book mark
            val bookRes = if (palette.isDark) R.drawable.ic_share_book_light else R.drawable.ic_share_book_dark
            val bookBitmap = BitmapFactory.decodeResource(context.resources, bookRes)
            if (bookBitmap != null) {
                val targetW = 128
                val targetH = (targetW * bookBitmap.height.toFloat() / bookBitmap.width.toFloat()).toInt()
                val left = (width - targetW) / 2
                val top = 112
                canvas.drawBitmap(
                    bookBitmap,
                    null,
                    Rect(left, top, left + targetW, top + targetH),
                    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                )
                bookBitmap.recycle()
            }

            val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accentColor
                textSize = 42f
                typeface = amiri
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("سكينة", width / 2f, 232f, brandPaint)

            val subBrandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(
                    210,
                    Color.red(palette.accentColor),
                    Color.green(palette.accentColor),
                    Color.blue(palette.accentColor)
                )
                textSize = 19f
                typeface = cairo
                letterSpacing = 0.25f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Sakina", width / 2f, 264f, subBrandPaint)

            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(
                    135,
                    Color.red(palette.accentColor),
                    Color.green(palette.accentColor),
                    Color.blue(palette.accentColor)
                )
                strokeWidth = 2.5f
            }
            canvas.drawLine(width * 0.36f, 294f, width * 0.64f, 294f, dividerPaint)

            // Reserve generous safe space for top/bottom artwork elements (lanterns, stars, strips, skyline)
            val signatureBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.img_share_signature)
            val sigH = if (signatureBitmap != null) {
                (480 * signatureBitmap.height.toFloat() / signatureBitmap.width.toFloat()).toInt()
            } else 76
            val contentTop = 326f
            val contentBottom = height - 150f - sigH
            val availableHeight = contentBottom - contentTop
            val textWidth = width - 216

            val cleanHeader = headerText?.trim().orEmpty()
            val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accentColor
                textSize = 31f
                typeface = cairo
            }
            val headerLayout = if (cleanHeader.isNotEmpty()) {
                StaticLayout.Builder
                    .obtain(cleanHeader, 0, cleanHeader.length, headerPaint, textWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(8f, 1.15f)
                    .build()
            } else null

            val mainText = if (isQuranic && !verseText.contains("﴿") && !verseText.contains("۝")) {
                "﴿ $verseText ﴾"
            } else {
                verseText
            }
            val sourceLine = buildString {
                if (surahRef.isNotBlank()) append(surahRef)
                if (!gradeText.isNullOrBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(gradeText)
                }
            }
            val reservedExtraHeight = (headerLayout?.height ?: 0) +
                (if (headerLayout != null) 28 else 0) +
                (if (sourceLine.isNotEmpty()) 96 else 0) +
                (if (signature.isNotBlank()) 76 else 0)

            var chosenSize = when {
                mainText.length <= 60 -> 68f
                mainText.length <= 120 -> 56f
                mainText.length <= 200 -> 46f
                mainText.length <= 320 -> 38f
                else -> 32f
            }
            var verseLayout: StaticLayout
            while (true) {
                val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.textColor
                    textSize = chosenSize
                    typeface = amiriQuran
                    isFakeBoldText = !isQuranic
                }
                verseLayout = StaticLayout.Builder
                    .obtain(mainText, 0, mainText.length, versePaint, textWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(if (chosenSize >= 50f) 20f else 14f, 1.25f)
                    .build()
                if (verseLayout.height + reservedExtraHeight <= availableHeight || chosenSize <= 24f) {
                    break
                }
                chosenSize -= 4f
            }

            val totalBlockHeight = verseLayout.height + reservedExtraHeight
            var cursorY = contentTop + ((availableHeight - totalBlockHeight) / 2f).coerceAtLeast(0f)

            if (headerLayout != null) {
                canvas.save()
                canvas.translate(108f, cursorY)
                headerLayout.draw(canvas)
                canvas.restore()
                cursorY += headerLayout.height + 28f
            }

            canvas.save()
            canvas.translate(108f, cursorY)
            verseLayout.draw(canvas)
            canvas.restore()
            cursorY += verseLayout.height

            if (sourceLine.isNotEmpty()) {
                cursorY += 68f
                val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.accentColor
                    textSize = 31f
                    typeface = cairo
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(sourceLine, width / 2f, cursorY, refPaint)
            }

            if (signature.isNotBlank()) {
                cursorY += 64f
                val sigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.signatureColor
                    textSize = 36f
                    typeface = amiri
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("— $signature —", width / 2f, cursorY, sigPaint)
            }

            // Bottom official signature artwork
            if (signatureBitmap != null) {
                val maxSigW = 480
                val sigLeft = (width - maxSigW) / 2
                val sigTop = height - 108 - sigH
                canvas.drawLine(width * 0.36f, sigTop - 18f, width * 0.64f, sigTop - 18f, dividerPaint)
                canvas.drawBitmap(
                    signatureBitmap,
                    null,
                    Rect(sigLeft, sigTop, sigLeft + maxSigW, sigTop + sigH),
                    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                )
                signatureBitmap.recycle()
            } else {
                val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.accentColor
                    textSize = 26f
                    typeface = cairo
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawLine(width * 0.36f, height - 165f, width * 0.64f, height - 165f, dividerPaint)
                canvas.drawText("تطبيق سكينة • صدقة جارية", width / 2f, height - 115f, footerPaint)
            }

            return bitmap
    }

    private fun drawCenterCrop(canvas: Canvas, src: Bitmap, dstWidth: Int, dstHeight: Int) {
        val srcAspect = src.width.toFloat() / src.height.toFloat()
        val dstAspect = dstWidth.toFloat() / dstHeight.toFloat()
        val srcRect = if (srcAspect > dstAspect) {
            val cropWidth = (src.height * dstAspect).toInt()
            val left = (src.width - cropWidth) / 2
            Rect(left, 0, left + cropWidth, src.height)
        } else {
            val cropHeight = (src.width / dstAspect).toInt()
            val top = (src.height - cropHeight) / 2
            Rect(0, top, src.width, top + cropHeight)
        }
        canvas.drawBitmap(
            src,
            srcRect,
            Rect(0, 0, dstWidth, dstHeight),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )
    }
}
