package com.lapordab.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat


private val LightColorScheme = lightColorScheme(
    // Primary
    primary = GreenPrimary,
    onPrimary = White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenPrimary,

    // Secondary
    secondary = GreenSecondary,
    onSecondary = White,
    secondaryContainer = GreenSurface,
    onSecondaryContainer = GreenSecondary,

    // Tertiary
    tertiary = GreenTertiary,
    onTertiary = White,
    tertiaryContainer = GreenLight,
    onTertiaryContainer = GreenPrimary,

    // Background & Surface (DOMINAN PUTIH)
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = WhiteSmoke,
    onSurfaceVariant = GrayDark,

    // Outline
    outline = GrayMedium,
    outlineVariant = GrayLight,

    // Inverse
    inverseSurface = GrayDark,
    inverseOnSurface = White,
    inversePrimary = GreenTertiary
)

@Composable
fun LapordabTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = GreenPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}