package com.john.guardian.ui.theme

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

// onBackground is the primary text colour, onSurfaceVariant the secondary one.
// surfaceTint equals surface so that elevation doesn't tint anything.
private val DarkColorScheme = darkColorScheme(
    primary = Purple200,
    onPrimary = Color.Black,
    secondary = Teal200,
    onSecondary = Color.Black,
    background = DarkSurface,
    onBackground = Color.White,
    surface = DarkSurface,
    onSurface = Color.White,
    onSurfaceVariant = TextSecondaryDark,
    surfaceTint = DarkSurface
)

private val LightColorScheme = lightColorScheme(
    primary = Purple500,
    onPrimary = Color.Black,
    secondary = Teal200,
    onSecondary = Color.Black,
    background = Color.White,
    onBackground = TextPrimaryLight,
    surface = Color.White,
    onSurface = Color.Black,
    onSurfaceVariant = TextSecondaryLight,
    surfaceTint = Color.White
)

@Composable
fun TheGuardianNewsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Purple700.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
