package com.f0uri.animeradar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.f0uri.animeradar.R

// Exact colors from Claude design (Sukun)
// Light theme: --bg:#f2f2f7;--card:#fff;--ink:#000;--mute:rgba(60,60,67,.6);--sep:rgba(60,60,67,.16);--fill:rgba(118,118,128,.12);--mat:rgba(255,255,255,.72);--acc:#7c5cff;--on:#34c759
// Dark theme: --bg:#000;--card:#1c1c1e;--ink:#fff;--mute:rgba(235,235,245,.6);--sep:rgba(84,84,88,.55);--fill:rgba(118,118,128,.24);--mat:rgba(44,44,46,.72)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF7C5CFF), // Accent #7C5CFF
    secondary = Color(0xFF34C759), // Green #34C759
    tertiary = Color(0xFF007AFF),
    surface = Color(0xFFFFFFFF), // Card #FFFFFF
    surfaceContainerHighest = Color(0xFFF2F2F7), // Background #F2F2F7
    background = Color(0xFFF2F2F7), // Background #F2F2F7
    onSurface = Color(0xFF000000), // Ink #000
    onBackground = Color(0xFF000000), // Ink #000
    outline = Color(0xFF9A9A9A), // Sep rgba(60,60,67,.16) approx
    outlineVariant = Color(0xFFE5E5EA), // Fill rgba(118,118,128,.12) approx
    inverseSurface = Color(0xFF1C1C1E),
    inverseOnSurface = Color(0xFFFFFFFF),
    surfaceTint = Color(0xFF7C5CFF),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7C5CFF), // Accent #7C5CFF
    secondary = Color(0xFF34C759), // Green #34C759
    tertiary = Color(0xFF0A84FF),
    surface = Color(0xFF1C1C1E), // Card #1C1C1E
    surfaceContainerHighest = Color(0xFF000000), // Background #000
    background = Color(0xFF000000), // Background #000
    onSurface = Color(0xFFFFFFFF), // Ink #fff
    onBackground = Color(0xFFFFFFFF), // Ink #fff
    outline = Color(0xFF545458), // Sep rgba(84,84,88,.55) approx
    outlineVariant = Color(0xFF3A3A3C), // Fill rgba(118,118,128,.24) approx
    inverseSurface = Color(0xFFF2F2F7),
    inverseOnSurface = Color(0xFF000000),
    surfaceTint = Color(0xFF7C5CFF),
)

// Custom colors for specific Naghma design tokens
data class NaghmaColors(
    val bg: Color,
    val card: Color,
    val ink: Color,
    val mute: Color,
    val sep: Color,
    val fill: Color,
    val mat: Color,
    val acc: Color,
    val on: Color,
)

val LocalNaghmaColors = compositionLocalOf {
    NaghmaColors(
        bg = Color(0xFFF2F2F7),
        card = Color(0xFFFFFFFF),
        ink = Color(0xFF000000),
        mute = Color(0x993C3C43), // rgba(60,60,67,.6)
        sep = Color(0x293C3C43), // rgba(60,60,67,.16)
        fill = Color(0x1F767680), // rgba(118,118,128,.12)
        mat = Color(0xB8FFFFFF), // rgba(255,255,255,.72)
        acc = Color(0xFF7C5CFF),
        on = Color(0xFF34C759),
    )
}

@Composable
fun NaghmaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        NaghmaColors(
            bg = Color(0xFF000000),
            card = Color(0xFF1C1C1E),
            ink = Color(0xFFFFFFFF),
            mute = Color(0x99EBEBF5), // rgba(235,235,245,.6)
            sep = Color(0x8C545458), // rgba(84,84,88,.55)
            fill = Color(0x3D767680), // rgba(118,118,128,.24)
            mat = Color(0xB82C2C2E), // rgba(44,44,46,.72)
            acc = Color(0xFF7C5CFF),
            on = Color(0xFF34C759),
        )
    } else {
        NaghmaColors(
            bg = Color(0xFFF2F2F7),
            card = Color(0xFFFFFFFF),
            ink = Color(0xFF000000),
            mute = Color(0x993C3C43),
            sep = Color(0x293C3C43),
            fill = Color(0x1F767680),
            mat = Color(0xB8FFFFFF),
            acc = Color(0xFF7C5CFF),
            on = Color(0xFF34C759),
        )
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NaghmaTypography,
        content = {
            androidx.compose.runtime.CompositionLocalProvider(LocalNaghmaColors provides colors) {
                content()
            }
        }
    )
}

// IBM Plex Sans Arabic typography
val NaghmaTypography = androidx.compose.material3.Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_bold)),
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 34.sp * 1.2f,
        letterSpacing = 0.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_bold)),
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 28.sp * 1.3f
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_bold)),
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 22.sp * 1.35f
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_bold)),
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 22.sp * 1.35f
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_bold)),
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 20.sp * 1.4f
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_medium)),
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 18.sp * 1.4f
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_bold)),
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 17.sp * 1.45f
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_medium)),
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 16.sp * 1.45f
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_medium)),
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 14.sp * 1.45f
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_regular)),
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 17.sp * 1.45f
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_regular)),
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 15.sp * 1.45f
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_regular)),
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 13.sp * 1.45f
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_bold)),
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 18.sp * 1.4f
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_medium)),
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 14.sp * 1.4f
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily(Font(R.font.ibm_plex_sans_arabic_medium)),
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 11.sp * 1.4f
    )
)

// Extension to access Naghma colors easily
@Composable
fun naghmaColors(): NaghmaColors = LocalNaghmaColors.current
