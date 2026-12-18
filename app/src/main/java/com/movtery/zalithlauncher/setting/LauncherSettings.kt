package com.movtery.zalithlauncher.setting

import com.movtery.zalithlauncher.setting.enums.DarkMode
import com.tencent.mmkv.MMKV

object LauncherSettings {

    private val mm: MMKV = MMKV.mmkvWithID("torch_settings")

    val backgroundBlur = IntSetting(mm, "backgroundBlur", 0, 0..40)

    val launcherBackgroundOpacity = IntSetting(mm, "launcherBackgroundOpacity", 80, 20..100)

    val launcherDarkMode = EnumSetting(mm, "launcherDarkMode", DarkMode.FollowSystem)

    val launcherAnimateSpeedLevel = IntSetting(mm, "launcherAnimateSpeedLevel", 10, 1..30)

    class IntSetting(
        private val mm: MMKV,
        private val key: String,
        private val defaultValue: Int,
        private val range: IntRange,
    ) {
        var state: Int = mm.decodeInt(key, defaultValue)
            private set

        fun getValue(): Int = state

        fun save(value: Int) {
            state = value.coerceIn(range)
            mm.encode(key, state)
        }

        fun reset() = save(defaultValue)
    }

    class EnumSetting(
        private val mm: MMKV,
        private val key: String,
        private val defaultValue: DarkMode,
    ) {
        var state: DarkMode = runCatching {
            DarkMode.valueOf(mm.decodeString(key, defaultValue.name) ?: defaultValue.name)
        }.getOrDefault(defaultValue)
            private set

        fun getValue(): DarkMode = state

        fun save(value: DarkMode) {
            state = value
            mm.encode(key, value.name)
        }

        fun reset() = save(defaultValue)
    }
}
