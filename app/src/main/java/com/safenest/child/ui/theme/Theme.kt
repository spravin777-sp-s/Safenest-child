package com.safenest.child.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = Primary,
    secondary = AccentTeal,
    onSecondary = Color.White,
    tertiary = PurpleAI,
    onTertiary = Color.White,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextSecondary,
    error = DangerRed,
    onError = Color.White,
    outline = BorderColor,
    outlineVariant = Surface3
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryVariant,
    onPrimary = Color.White,
    primaryContainer = Color(0x406366F1),
    onPrimaryContainer = PrimaryVariant,
    secondary = AccentTeal,
    onSecondary = Color.Black,
    tertiary = PurpleAI,
    onTertiary = Color.Black,
    background = Color(0xFF111318),
    onBackground = Color(0xFFE1E2E8),
    surface = Color(0x26FFFFFF),
    onSurface = Color(0xFFE1E2E8),
    surfaceVariant = Color(0x33FFFFFF),
    onSurfaceVariant = Color(0xFFC4C6CF),
    error = DangerRed,
    onError = Color.White,
    outline = Color(0x1AFFFFFF),
    outlineVariant = Color(0x40FFFFFF)
)

@Composable
fun SafeNestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SafeNestTypography,
        shapes = SafeNestShapes,
        content = content
    )
}
