package com.continuum.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    surface = Color(0xFF1E1E2E),
    background = Color(0xFF18181B),
    onSurface = Color(0xFFE4E4E7),
    onPrimary = Color(0xFF0B2A45),
)

@Composable
fun ContinuumTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
