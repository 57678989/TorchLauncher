package com.movtery.zalithlauncher.setting

import com.movtery.layer_controller.utils.snap.SnapMode
import com.tencent.mmkv.MMKV

object GameUiSettings {

    private val mm: MMKV = MMKV.mmkvWithID("torch_game_ui")

    val editorEnableWidgetSnap = BoolSetting(mm, "editorEnableWidgetSnap", true)

    val editorSnapInAllLayers = BoolSetting(mm, "editorSnapInAllLayers", false)

    val editorWidgetSnapMode = EnumSetting(mm, "editorWidgetSnapMode", SnapMode.FullScreen)

    class BoolSetting(
        private val mm: MMKV,
        private val key: String,
        private val defaultValue: Boolean,
    ) {
        var state: Boolean = mm.decodeBool(key, defaultValue)
            private set

        fun save(value: Boolean) {
            state = value
            mm.encode(key, state)
        }

        fun reset() = save(defaultValue)
    }

    class EnumSetting<E : Enum<E>>(
        private val mm: MMKV,
        private val key: String,
        private val defaultValue: E,
    ) {
        var state: E = runCatching {
            val name = mm.decodeString(key, defaultValue.name) ?: defaultValue.name
            defaultValue.declaringJavaClass.enumConstants.first { it.name == name }
        }.getOrDefault(defaultValue)
            private set

        fun save(value: E) {
            state = value
            mm.encode(key, value.name)
        }

        fun reset() = save(defaultValue)
    }
}