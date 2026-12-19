package com.torch.launcher.core

import com.tencent.mmkv.MMKV
import com.torch.launcher.core.network.Mirror
import com.torch.launcher.core.runtime.RendererSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LauncherSettings {

    private val mm: MMKV = MMKV.mmkvWithID(SettingKey.FILE)

    var defaultMemoryMb: Int
        get() = mm.decodeInt(SettingKey.MEMORY_MB, Defaults.MEMORY_MB)
            .coerceIn(Defaults.MEMORY_MIN_MB, Defaults.MEMORY_MAX_MB)
        set(value) {
            mm.encode(
                SettingKey.MEMORY_MB,
                value.coerceIn(Defaults.MEMORY_MIN_MB, Defaults.MEMORY_MAX_MB),
            )
        }

    var windowWidth: Int
        get() = mm.decodeInt(SettingKey.WINDOW_WIDTH, Defaults.WINDOW_WIDTH)
        set(value) {
            mm.encode(SettingKey.WINDOW_WIDTH, value)
        }

    var windowHeight: Int
        get() = mm.decodeInt(SettingKey.WINDOW_HEIGHT, Defaults.WINDOW_HEIGHT)
        set(value) {
            mm.encode(SettingKey.WINDOW_HEIGHT, value)
        }

    var renderer: RendererSpec
        get() = RendererSpec.byId(mm.decodeString(SettingKey.RENDERER_ID, null))
        set(value) {
            mm.encode(SettingKey.RENDERER_ID, value.name)
        }

    var playerName: String
        get() = mm.decodeString(SettingKey.PLAYER_NAME, null)?.takeIf { it.isNotBlank() } ?: Defaults.PLAYER_NAME
        set(value) {
            mm.encode(SettingKey.PLAYER_NAME, value.trim())
        }

    var javaMajorOverride: Int?
        get() = mm.decodeInt(SettingKey.JAVA_MAJOR, -1).takeIf { it > 0 }
        set(value) {
            mm.encode(SettingKey.JAVA_MAJOR, value ?: -1)
        }

    var mirror: Mirror
        get() = Mirror.byId(mm.decodeString(SettingKey.MIRROR_ID, null))
        set(value) {
            mm.encode(SettingKey.MIRROR_ID, value.id)
        }

    private val _themeMode = MutableStateFlow(mm.decodeInt(SettingKey.THEME_MODE, 0))
    val themeModeFlow: StateFlow<Int> = _themeMode

    var themeMode: Int
        get() = _themeMode.value
        set(value) {
            mm.encode(SettingKey.THEME_MODE, value)
            _themeMode.value = value
        }

    val hasFixedWindow: Boolean get() = windowWidth > 0 && windowHeight > 0

    fun resetAll() = mm.clearAll()
}
