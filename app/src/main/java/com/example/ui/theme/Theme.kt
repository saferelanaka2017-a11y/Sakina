package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.util.AppThemeMode

data class AppPalette(
    val mode: AppThemeMode,
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardFill: Color,
    val cardFillElevated: Color,
    val cardBorder: Color,
    val sheetSurface: Color,
    val dialogSurface: Color,
    val hexTop: Color,
    val hexBottom: Color,
    val hexContent: Color,
    val accentGold: Color,
    val accentGoldBright: Color,
    val accentGoldSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val onAccent: Color,
    val pageSurface: Color,
    val pageSurfaceAlt: Color,
    val pageEdge: Color,
    val pageInk: Color,
    val ribbonTop: Color,
    val ribbonBottom: Color,
    val errorColor: Color
)

fun paletteForTheme(mode: AppThemeMode): AppPalette = when (mode) {
    AppThemeMode.NAVY -> AppPalette(
        mode = mode,
        isDark = true,
        bgTop = Color(0xFF0A1322),
        bgMid = Color(0xFF0F1C31),
        bgBottom = Color(0xFF08101E),
        cardFill = Color(0xFF132033),
        cardFillElevated = Color(0xFF182840),
        cardBorder = Color(0xFF2B3B52),
        sheetSurface = Color(0xFF0E1A2B),
        dialogSurface = Color(0xFF16253A),
        hexTop = Color(0xFF1C2D46),
        hexBottom = Color(0xFF0E1828),
        hexContent = Color(0xFFE7CA7D),
        accentGold = Color(0xFFDFBE70),
        accentGoldBright = Color(0xFFE7CA7D),
        accentGoldSoft = Color(0xFFCFA958),
        textPrimary = Color(0xFFF2F4F8),
        textSecondary = Color(0xFFB5BCC9),
        onAccent = Color(0xFF0E1A2B),
        pageSurface = Color(0xFFFFFFFF),
        pageSurfaceAlt = Color(0xFFF6F1E3),
        pageEdge = Color(0xFFEAE3D1),
        pageInk = Color(0xFF0E1E33),
        ribbonTop = Color(0xFF9E2B2B),
        ribbonBottom = Color(0xFF6B1818),
        errorColor = Color(0xFFFFB4A2)
    )
    AppThemeMode.IVORY -> AppPalette(
        mode = mode,
        isDark = false,
        bgTop = Color(0xFFFBF8F0),
        bgMid = Color(0xFFF3ECDC),
        bgBottom = Color(0xFFE9DFC6),
        cardFill = Color(0xFFFFFDF7),
        cardFillElevated = Color(0xFFF7F2E6),
        cardBorder = Color(0xFFDDD1B3),
        sheetSurface = Color(0xFFFBF7EE),
        dialogSurface = Color(0xFFFFFDF8),
        hexTop = Color(0xFF0E4032),
        hexBottom = Color(0xFF08271E),
        hexContent = Color(0xFFEBD28F),
        accentGold = Color(0xFFC9A24E),
        accentGoldBright = Color(0xFFE3C477),
        accentGoldSoft = Color(0xFFB89242),
        textPrimary = Color(0xFF16362B),
        textSecondary = Color(0xFF5D5646),
        onAccent = Color(0xFF102A21),
        pageSurface = Color(0xFFFFFFFF),
        pageSurfaceAlt = Color(0xFFF6F1E3),
        pageEdge = Color(0xFFE4DAC2),
        pageInk = Color(0xFF0A3227),
        ribbonTop = Color(0xFF942626),
        ribbonBottom = Color(0xFF681717),
        errorColor = Color(0xFFB33939)
    )
    AppThemeMode.BURGUNDY -> AppPalette(
        mode = mode,
        isDark = true,
        bgTop = Color(0xFF260E15),
        bgMid = Color(0xFF33121B),
        bgBottom = Color(0xFF1A090E),
        cardFill = Color(0xFF3B1721),
        cardFillElevated = Color(0xFF471E2A),
        cardBorder = Color(0xFF63323F),
        sheetSurface = Color(0xFF2B1017),
        dialogSurface = Color(0xFF3B1721),
        hexTop = Color(0xFF4C1F2B),
        hexBottom = Color(0xFF270E15),
        hexContent = Color(0xFFEFD79C),
        accentGold = Color(0xFFE0C07A),
        accentGoldBright = Color(0xFFEAD091),
        accentGoldSoft = Color(0xFFCBA65C),
        textPrimary = Color(0xFFF7EFEF),
        textSecondary = Color(0xFFCBB8BC),
        onAccent = Color(0xFF260E15),
        pageSurface = Color(0xFFFFFBF4),
        pageSurfaceAlt = Color(0xFFF6EADE),
        pageEdge = Color(0xFFE6D4C4),
        pageInk = Color(0xFF3A121D),
        ribbonTop = Color(0xFFD5A956),
        ribbonBottom = Color(0xFF9E7428),
        errorColor = Color(0xFFFFB8B8)
    )
    AppThemeMode.BLACK_GOLD -> AppPalette(
        mode = mode,
        isDark = true,
        bgTop = Color(0xFF0E0E10),
        bgMid = Color(0xFF141416),
        bgBottom = Color(0xFF070708),
        cardFill = Color(0xFF1B1B1F),
        cardFillElevated = Color(0xFF232329),
        cardBorder = Color(0xFF3A3528),
        sheetSurface = Color(0xFF131316),
        dialogSurface = Color(0xFF1C1C20),
        hexTop = Color(0xFF242428),
        hexBottom = Color(0xFF101012),
        hexContent = Color(0xFFF0D48B),
        accentGold = Color(0xFFE3C06A),
        accentGoldBright = Color(0xFFF0D48B),
        accentGoldSoft = Color(0xFFC4A04A),
        textPrimary = Color(0xFFF5F3EC),
        textSecondary = Color(0xFFB5B0A2),
        onAccent = Color(0xFF121212),
        pageSurface = Color(0xFFFFFDF8),
        pageSurfaceAlt = Color(0xFFF5F0E3),
        pageEdge = Color(0xFFE2DAC6),
        pageInk = Color(0xFF1B1B1F),
        ribbonTop = Color(0xFFD3A84C),
        ribbonBottom = Color(0xFF947024),
        errorColor = Color(0xFFFFB4A2)
    )
    AppThemeMode.CARAMEL -> AppPalette(
        mode = mode,
        isDark = false,
        bgTop = Color(0xFFEBD7B9),
        bgMid = Color(0xFFE0C49A),
        bgBottom = Color(0xFFD2B07E),
        cardFill = Color(0xFFF4E6CF),
        cardFillElevated = Color(0xFFECD9BC),
        cardBorder = Color(0xFFC5A477),
        sheetSurface = Color(0xFFF0DEC2),
        dialogSurface = Color(0xFFF6E9D5),
        hexTop = Color(0xFF5A3B22),
        hexBottom = Color(0xFF3B2413),
        hexContent = Color(0xFFF4DCB2),
        accentGold = Color(0xFF8C5D29),
        accentGoldBright = Color(0xFFB5803F),
        accentGoldSoft = Color(0xFF9C6D34),
        textPrimary = Color(0xFF362111),
        textSecondary = Color(0xFF6A4E33),
        onAccent = Color(0xFFFFF8EE),
        pageSurface = Color(0xFFFFF9EF),
        pageSurfaceAlt = Color(0xFFF3E4CE),
        pageEdge = Color(0xFFE1CCA9),
        pageInk = Color(0xFF3B2413),
        ribbonTop = Color(0xFF8B2E26),
        ribbonBottom = Color(0xFF5E1B16),
        errorColor = Color(0xFFA62F2F)
    )
    AppThemeMode.CHARCOAL -> AppPalette(
        mode = mode,
        isDark = true,
        bgTop = Color(0xFF1A1E24),
        bgMid = Color(0xFF22272F),
        bgBottom = Color(0xFF14171C),
        cardFill = Color(0xFF282E37),
        cardFillElevated = Color(0xFF313844),
        cardBorder = Color(0xFF454E5C),
        sheetSurface = Color(0xFF1E232B),
        dialogSurface = Color(0xFF282E37),
        hexTop = Color(0xFF323945),
        hexBottom = Color(0xFF1D2229),
        hexContent = Color(0xFFEBD6A8),
        accentGold = Color(0xFFD9BE82),
        accentGoldBright = Color(0xFFE7CFA0),
        accentGoldSoft = Color(0xFFBFA267),
        textPrimary = Color(0xFFF0F2F5),
        textSecondary = Color(0xFFB4BCC7),
        onAccent = Color(0xFF181C22),
        pageSurface = Color(0xFFFFFFFF),
        pageSurfaceAlt = Color(0xFFF2F3F5),
        pageEdge = Color(0xFFDCDFE5),
        pageInk = Color(0xFF1F252E),
        ribbonTop = Color(0xFF9C3636),
        ribbonBottom = Color(0xFF6B2121),
        errorColor = Color(0xFFFFB4A2)
    )
    AppThemeMode.OLIVE -> AppPalette(
        mode = mode,
        isDark = true,
        bgTop = Color(0xFF121D15),
        bgMid = Color(0xFF18281D),
        bgBottom = Color(0xFF0C150F),
        cardFill = Color(0xFF1E3023),
        cardFillElevated = Color(0xFF263B2C),
        cardBorder = Color(0xFF3B5441),
        sheetSurface = Color(0xFF142118),
        dialogSurface = Color(0xFF1E3023),
        hexTop = Color(0xFF263E2C),
        hexBottom = Color(0xFF122016),
        hexContent = Color(0xFFECD595),
        accentGold = Color(0xFFDEC174),
        accentGoldBright = Color(0xFFE9CF88),
        accentGoldSoft = Color(0xFFC2A356),
        textPrimary = Color(0xFFF2F5F1),
        textSecondary = Color(0xFFB5C2B7),
        onAccent = Color(0xFF101C14),
        pageSurface = Color(0xFFFFFDF8),
        pageSurfaceAlt = Color(0xFFF1F0E4),
        pageEdge = Color(0xFFDDDEC9),
        pageInk = Color(0xFF142A1B),
        ribbonTop = Color(0xFF942B2B),
        ribbonBottom = Color(0xFF621818),
        errorColor = Color(0xFFFFB4A2)
    )
    AppThemeMode.BEIGE -> AppPalette(
        mode = mode,
        isDark = false,
        bgTop = Color(0xFFFAF3E4),
        bgMid = Color(0xFFF1E5CA),
        bgBottom = Color(0xFFE4D3AF),
        cardFill = Color(0xFFFFFAF0),
        cardFillElevated = Color(0xFFF6ECDA),
        cardBorder = Color(0xFFDCC9A3),
        sheetSurface = Color(0xFFFAF2E2),
        dialogSurface = Color(0xFFFFFAF2),
        hexTop = Color(0xFF0D3D30),
        hexBottom = Color(0xFF07251C),
        hexContent = Color(0xFFEED38E),
        accentGold = Color(0xFFC69C44),
        accentGoldBright = Color(0xFFDCBA68),
        accentGoldSoft = Color(0xFFB38B3A),
        textPrimary = Color(0xFF0F352A),
        textSecondary = Color(0xFF5D5340),
        onAccent = Color(0xFF0C2B22),
        pageSurface = Color(0xFFFFFDF8),
        pageSurfaceAlt = Color(0xFFF5ECD8),
        pageEdge = Color(0xFFE4D6B8),
        pageInk = Color(0xFF0D3D30),
        ribbonTop = Color(0xFF942626),
        ribbonBottom = Color(0xFF671717),
        errorColor = Color(0xFFB33939)
    )
    AppThemeMode.BROWN -> AppPalette(
        mode = mode,
        isDark = true,
        bgTop = Color(0xFF231710),
        bgMid = Color(0xFF2F1F15),
        bgBottom = Color(0xFF19100B),
        cardFill = Color(0xFF39261B),
        cardFillElevated = Color(0xFF452F21),
        cardBorder = Color(0xFF604330),
        sheetSurface = Color(0xFF271A12),
        dialogSurface = Color(0xFF39261B),
        hexTop = Color(0xFF4A3224),
        hexBottom = Color(0xFF24170F),
        hexContent = Color(0xFFF0D79D),
        accentGold = Color(0xFFDFBE77),
        accentGoldBright = Color(0xFFEBCE8D),
        accentGoldSoft = Color(0xFFC5A25A),
        textPrimary = Color(0xFFF6F0E9),
        textSecondary = Color(0xFFCBBBA9),
        onAccent = Color(0xFF22160F),
        pageSurface = Color(0xFFFFFAF2),
        pageSurfaceAlt = Color(0xFFF3E6D3),
        pageEdge = Color(0xFFE2CFBA),
        pageInk = Color(0xFF2F1F15),
        ribbonTop = Color(0xFFD5A653),
        ribbonBottom = Color(0xFF986F2A),
        errorColor = Color(0xFFFFB4A2)
    )
}

/**
 * Returns the default Mushaf reader background preset index (0..15) matching each theme.
 */
fun AppThemeMode.toReaderBgIndex(): Int = when (this) {
    AppThemeMode.NAVY -> 0       // كحلي ليلي
    AppThemeMode.IVORY -> 1      // كريمي مصحف
    AppThemeMode.BURGUNDY -> 6   // عنابي
    AppThemeMode.BLACK_GOLD -> 5 // أسود ذهبي
    AppThemeMode.CARAMEL -> 14   // كراميل فاتح
    AppThemeMode.CHARCOAL -> 8   // فحمي
    AppThemeMode.OLIVE -> 4      // أخضر داكن
    AppThemeMode.BEIGE -> 3      // رق قديم
    AppThemeMode.BROWN -> 7      // بني دافئ
}

val LocalAppPalette = staticCompositionLocalOf { paletteForTheme(AppThemeMode.NAVY) }

private val ElMushafShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun ElMushafTheme(
    themeMode: AppThemeMode = AppThemeMode.NAVY,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(themeMode)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accentGold,
            onPrimary = palette.onAccent,
            primaryContainer = palette.cardFillElevated,
            onPrimaryContainer = palette.accentGoldBright,
            secondary = palette.accentGoldBright,
            onSecondary = palette.onAccent,
            background = palette.bgMid,
            onBackground = palette.textPrimary,
            surface = palette.cardFill,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardFillElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            outlineVariant = palette.accentGoldSoft.copy(alpha = 0.45f)
        )
    } else {
        lightColorScheme(
            primary = palette.hexTop,
            onPrimary = palette.hexContent,
            primaryContainer = palette.cardFillElevated,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.accentGold,
            onSecondary = palette.onAccent,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.cardFill,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.bgMid,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            outlineVariant = palette.accentGoldSoft.copy(alpha = 0.5f)
        )
    }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = ElMushafShapes,
            content = content
        )
    }
}
