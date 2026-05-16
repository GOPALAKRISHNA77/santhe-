package com.santheconnect.santheconnect.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SantheSaffron,
    onPrimary = SantheWhite,
    primaryContainer = SantheLight,
    onPrimaryContainer = SantheEarth,
    secondary = SantheGreen,
    onSecondary = SantheWhite,
    secondaryContainer = Color(0xFFB8F5B1),
    onSecondaryContainer = Color(0xFF002204),
    tertiary = SantheTeal,
    background = SantheWhite,
    surface = SantheWhite,
    onBackground = SantheDark,
    onSurface = SantheDark,
    error = SantheError
)

@Composable
fun SantheConnectTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}