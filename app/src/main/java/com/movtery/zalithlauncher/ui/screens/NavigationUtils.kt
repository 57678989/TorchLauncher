package com.movtery.zalithlauncher.ui.screens

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.utils.animation.SwapTimeline

@Composable
fun rememberSwapTween(): FiniteAnimationSpec<Float> {
    val level = LauncherSettings.launcherAnimateSpeedLevel.state
    return remember(level) {
        tween(durationMillis = SwapTimeline.time(SwapTimeline.CONTENT_BASE))
    }
}