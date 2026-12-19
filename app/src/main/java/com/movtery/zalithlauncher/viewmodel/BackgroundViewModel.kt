package com.movtery.zalithlauncher.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

val LocalBackgroundViewModel = compositionLocalOf<BackgroundViewModel?> { null }

class BackgroundViewModel {
    val isValid: Boolean = false
}

@Composable
fun <E> influencedByBackground(
    value: E,
    influenced: E,
    enabled: Boolean = true,
): E {
    return if (enabled && LocalBackgroundViewModel.current?.isValid == true) influenced else value
}

@Composable
fun backgroundVisible(): Boolean = false
