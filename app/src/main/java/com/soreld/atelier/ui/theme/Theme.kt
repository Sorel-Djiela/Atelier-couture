package com.soreld.atelier.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Bordeaux et safran : contraste élevé, lisible en plein jour. Thème clair seul en V1.
private val Colors = lightColorScheme(
    primary = Color(0xFF7A2E4D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E4),
    onPrimaryContainer = Color(0xFF3B0720),
    secondaryContainer = Color(0xFFFFE3A6),
    onSecondaryContainer = Color(0xFF2A1F00),
    background = Color(0xFFFFFBF8),
    surface = Color(0xFFFFFBF8),
)

@Composable
fun AtelierTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
