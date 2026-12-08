package com.minimal.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.minimal.launcher.R

private val Inter = FontFamily(
    listOf(FontWeight.Thin, FontWeight.ExtraLight, FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold)
        .map { weight -> Font(R.font.inter, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))) },
)

private val DarkColors = darkColorScheme(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0C0C0C),
    surfaceContainer = Color(0xFF141414),
    surfaceContainerHigh = Color(0xFF1C1C1C),
    surfaceContainerHighest = Color(0xFF262626),
    onBackground = Color(0xFFF2F2F2),
    onSurface = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF8C8C8C),
    outline = Color(0xFF3A3A3A),
    outlineVariant = Color(0xFF242424),
    primary = Color.White,
    onPrimary = Color.Black,
    secondaryContainer = Color(0xFF262626),
    onSecondaryContainer = Color.White,
)

private val LightColors = lightColorScheme(
    background = Color.White,
    surface = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F7F7),
    surfaceContainer = Color(0xFFF2F2F2),
    surfaceContainerHigh = Color(0xFFEBEBEB),
    surfaceContainerHighest = Color(0xFFE2E2E2),
    onBackground = Color(0xFF111111),
    onSurface = Color(0xFF111111),
    onSurfaceVariant = Color(0xFF6E6E6E),
    outline = Color(0xFFCFCFCF),
    outlineVariant = Color(0xFFE6E6E6),
    primary = Color.Black,
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFE2E2E2),
    onSecondaryContainer = Color.Black,
)

private fun style(size: Int, weight: FontWeight, tracking: Double = 0.0, lineHeight: Int = (size * 1.3).toInt()) =
    TextStyle(fontFamily = Inter, fontWeight = weight, fontSize = size.sp, lineHeight = lineHeight.sp, letterSpacing = tracking.em)

private val MinimalTypography = Typography(
    displayLarge = style(96, FontWeight.Thin, tracking = -0.04, lineHeight = 100),
    displayMedium = style(56, FontWeight.ExtraLight, tracking = -0.03),
    headlineLarge = style(36, FontWeight.Light, tracking = -0.02),
    headlineMedium = style(30, FontWeight.Light, tracking = -0.02),
    headlineSmall = style(24, FontWeight.Light, tracking = -0.01),
    titleLarge = style(22, FontWeight.Medium, tracking = -0.01),
    titleMedium = style(17, FontWeight.Medium),
    titleSmall = style(15, FontWeight.Medium),
    bodyLarge = style(17, FontWeight.Normal),
    bodyMedium = style(15, FontWeight.Normal),
    bodySmall = style(13, FontWeight.Normal),
    labelLarge = style(15, FontWeight.Medium),
    labelMedium = style(12, FontWeight.SemiBold, tracking = 0.08),
    labelSmall = style(11, FontWeight.Medium, tracking = 0.04),
)

private val MinimalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MinimalTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MinimalTypography,
        shapes = MinimalShapes,
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
    }
}
