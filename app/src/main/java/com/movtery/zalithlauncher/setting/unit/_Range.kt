package com.movtery.zalithlauncher.setting.unit

fun IntRange.toFloatRange(): ClosedFloatingPointRange<Float> = start.toFloat()..endInclusive.toFloat()