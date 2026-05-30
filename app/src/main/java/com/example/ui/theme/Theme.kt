package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ImperialGold,
    secondary = CinnabarRed,
    tertiary = Goldenrod,
    background = InkBlack,
    surface = InkCharcoal,
    onPrimary = InkBlack,
    onSecondary = RicePaper,
    onTertiary = InkBlack,
    onBackground = RicePaper,
    onSurface = RicePaper,
    surfaceVariant = BrushGrey
)

private val LightColorScheme = lightColorScheme(
    primary = CinnabarRed,
    secondary = ImperialGold,
    tertiary = SageGreen,
    background = RicePaper,
    surface = CardBackground,
    onPrimary = RicePaper,
    onSecondary = InkBlack,
    onTertiary = RicePaper,
    onBackground = InkBlack,
    onSurface = InkBlack,
    surfaceVariant = RicePaperDarkItem
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default for premium ink aesthetic
    dynamicColor: Boolean = false, // Disable dynamic colors to enforce branding
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
