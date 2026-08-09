package com.kumaran.nutrilens.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Brand palette — a premium dark "lab" look with an emerald/lime accent. */
object Brand {
    val BgTop = Color(0xFF0B0F14)
    val BgBottom = Color(0xFF10151C)
    val Surface = Color(0xFF161C24)
    val SurfaceHi = Color(0xFF1D2530)
    val Stroke = Color(0xFF2A3340)

    val Emerald = Color(0xFF34D399)
    val Lime = Color(0xFFA3E635)
    val Amber = Color(0xFFF59E0B)
    val Blue = Color(0xFF60A5FA)
    val Purple = Color(0xFFA78BFA)
    val Rose = Color(0xFFFB7185)

    val Text = Color(0xFFE6EDF3)
    val TextMuted = Color(0xFF9BA7B4)
    val TextFaint = Color(0xFF6B7785)

    // Macro colors used across charts + tables
    val Protein = Emerald
    val Carbs = Blue
    val Fat = Amber
    val Fibre = Purple
    val Sugar = Rose

    val screenGradient = Brush.verticalGradient(listOf(BgTop, BgBottom))
    fun accentGradient() = Brush.horizontalGradient(listOf(Emerald, Lime))
}

private val NutriColorScheme = darkColorScheme(
    primary = Brand.Emerald,
    onPrimary = Color(0xFF04120C),
    secondary = Brand.Lime,
    background = Brand.BgTop,
    onBackground = Brand.Text,
    surface = Brand.Surface,
    onSurface = Brand.Text,
    surfaceVariant = Brand.SurfaceHi,
    onSurfaceVariant = Brand.TextMuted,
    outline = Brand.Stroke,
    error = Brand.Rose
)

private val NutriTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

@Composable
fun NutriLensTheme(content: @Composable () -> Unit) {
    // App is designed dark-first regardless of system setting.
    MaterialTheme(
        colorScheme = NutriColorScheme,
        typography = NutriTypography,
        content = content
    )
}
