package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val NotoArabic = FontFamily(
    Font(R.font.noto_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic_bold, FontWeight.Bold),
    Font(R.font.noto_sans_arabic_bold, FontWeight.ExtraBold),
)

@Immutable
data class StudyColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    val lineStrong: Color,
    val amber: Color = Color(0xFFE0A83C),
    val amberHover: Color = Color(0xFFEDB955),
    val amberInk: Color = Color(0xFF241A04),
    val brandViolet: Color = Color(0xFF6B5CFF),
    val red: Color = Color(0xFFD92D20),
    val ok: Color = Color(0xFF1F9D63),
    val okBg: Color,
    val badBg: Color,
    val isDark: Boolean,
)

val HomeStudyColors = StudyColors(
    bg = Color(0xFF100E13),
    surface = Color(0xFF191820),
    surface2 = Color(0xFF201E28),
    ink = Color(0xFFF7F5F0),
    ink2 = Color(0xFFCFC9C0),
    ink3 = Color(0xFF9A948B),
    line = Color(0xFF2C2A35),
    lineStrong = Color(0xFF3D3A48),
    okBg = Color(0xFF12261C),
    badBg = Color(0xFF2A1414),
    isDark = true,
)

val LightStudyColors = StudyColors(
    bg = Color(0xFFF6F4EF),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFFAF8F3),
    ink = Color(0xFF14131A),
    ink2 = Color(0xFF46434F),
    ink3 = Color(0xFF7D7A88),
    line = Color(0xFFE2DDD1),
    lineStrong = Color(0xFFCFC8B8),
    okBg = Color(0xFFEAF6EF),
    badBg = Color(0xFFFDECEA),
    isDark = false,
)

val DarkStudyColors = StudyColors(
    bg = Color(0xFF0D0C11),
    surface = Color(0xFF17161D),
    surface2 = Color(0xFF1D1C24),
    ink = Color(0xFFF6F4EF),
    ink2 = Color(0xFFCBC6BD),
    ink3 = Color(0xFF938E86),
    line = Color(0xFF2C2A35),
    lineStrong = Color(0xFF3D3A48),
    okBg = Color(0xFF12261C),
    badBg = Color(0xFF2A1414),
    isDark = true,
)

val LocalStudyColors = staticCompositionLocalOf { HomeStudyColors }

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 38.sp,
        lineHeight = 46.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 19.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.Bold,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 26.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 23.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.Bold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = NotoArabic,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

@Composable
fun IbnEstTheme(
    palette: StudyColors,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.amber,
            onPrimary = palette.amberInk,
            secondary = palette.brandViolet,
            onSecondary = Color.White,
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surface2,
            onSurfaceVariant = palette.ink2,
            outline = palette.line,
            outlineVariant = palette.lineStrong,
            error = palette.red,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = palette.brandViolet,
            onPrimary = Color.White,
            secondary = palette.amber,
            onSecondary = palette.amberInk,
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.surface2,
            onSurfaceVariant = palette.ink2,
            outline = palette.line,
            outlineVariant = palette.lineStrong,
            error = palette.red,
            onError = Color.White,
        )
    }

    CompositionLocalProvider(
        LocalStudyColors provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF6B5CFF)): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrDefault(fallback)
}
