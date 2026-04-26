package com.wellness.habitlog.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WellnessLightColorScheme = lightColorScheme(
    primary            = Green40,
    onPrimary          = Color.White,
    primaryContainer   = Green90,
    onPrimaryContainer = Green10,
    secondary          = Teal40,
    onSecondary        = Color.White,
    secondaryContainer = Teal90,
    onSecondaryContainer = Color(0xFF001F24),
    background         = Grey99,
    onBackground       = Grey10,
    surface            = Grey99,
    onSurface          = Grey10,
    surfaceVariant     = Grey95,
    onSurfaceVariant   = Grey20,
    outline            = Color(0xFF6F7972)
)


@Composable
fun WellnessHabitLogTheme(content: @Composable () -> Unit) {
    val colorScheme = WellnessLightColorScheme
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
        typography  = Typography(),
        content     = content
    )
}
