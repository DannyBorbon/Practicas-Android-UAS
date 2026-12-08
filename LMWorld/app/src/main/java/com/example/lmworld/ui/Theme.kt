package com.example.lmworld.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LMColors = darkColorScheme(
    primary = Color(0xFF35A7FF),
    onPrimary = Color(0xFF001D33),
    background = Color(0xFF080D13),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111923),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1B2733),
    onSurfaceVariant = Color(0xFFA6B4C2),
    secondary = Color(0xFF8BCBFF)
)

@Composable
fun LMWorldTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LMColors, content = content)
}
