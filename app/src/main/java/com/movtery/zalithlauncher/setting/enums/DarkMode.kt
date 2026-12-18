package com.movtery.zalithlauncher.setting.enums

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable

enum class DarkMode {
    Enable,
    Disable,
    FollowSystem,
}

@Composable
fun isLauncherInDarkTheme(): Boolean = isSystemInDarkTheme()
