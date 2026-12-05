package com.example.practica12pokeapi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PokedexDarkColors = darkColorScheme(
    primary = Color(0xFF9B7BFF),
    secondary = Color(0xFFB7A1FF),
    background = Color(0xFF0B0B12),
    surface = Color(0xFF171722),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFFF4F2FA),
    onSurface = Color(0xFFF4F2FA)
)

@Composable
fun Practica12PokeAPITheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PokedexDarkColors,
        typography = Typography,
        content = content
    )
}
