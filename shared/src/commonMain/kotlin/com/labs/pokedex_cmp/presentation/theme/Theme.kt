package com.labs.pokedex_cmp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RedPrimary = Color(0xFFCC2936)
val RedLight = Color(0xFFFDECEE)
val BackgroundGray = Color(0xFFF9F9FB)
val BorderGray = Color(0xFFE4E6EC)
val TextBlack = Color(0xFF1C1B1F)
val TextGray = Color(0xFF5F6368)
val GreenSuccess = Color(0xFF15803D)
val GreenBg = Color(0xFFECFDF5)


private val AppColors = lightColorScheme(
    primary = RedPrimary,
    onPrimary = Color.White,
    primaryContainer = RedLight,
    background = BackgroundGray,
    surface = Color.White,
    onSurface = TextBlack,
    onSurfaceVariant = TextGray,
    outline = BorderGray,
    error = RedPrimary
)

@Composable
fun PokedexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        content = content
    )
}