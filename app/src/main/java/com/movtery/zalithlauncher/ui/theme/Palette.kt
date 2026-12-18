package com.movtery.zalithlauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun backgroundColor(): Color = MaterialTheme.colorScheme.surfaceContainer

@Composable
fun onBackgroundColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun cardColor(influencedByBackground: Boolean = true): Color {
    val color = MaterialTheme.colorScheme.surfaceBright
    return if (influencedByBackground) color.copy(alpha = 0.85f) else color
}

@Composable
fun onCardColor(): Color = MaterialTheme.colorScheme.onSurface

@Composable
fun cardTitleColor(alpha: Float = 0.5f): Color =
    MaterialTheme.colorScheme.surface.copy(alpha = alpha)

@Composable
fun itemColor(
    influencedByBackground: Boolean = true,
    isDark: Boolean = isSystemInDarkTheme(),
): Color {
    val color = if (isDark) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
    }
    return if (influencedByBackground) color.copy(alpha = 0.85f) else color
}

@Composable
fun onItemColor(): Color = MaterialTheme.colorScheme.onSurface
