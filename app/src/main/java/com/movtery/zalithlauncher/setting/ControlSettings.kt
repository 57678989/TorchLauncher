package com.movtery.zalithlauncher.setting

import com.tencent.mmkv.MMKV
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 控制布局相关偏好（ZL2 ControlSettings 的工程适配桩）。
 * controlLayout 记录当前选中的控制布局文件名；imeMagnifierAutoShow 控制放大镜自动弹出，均桥接 MMKV。
 */
object ControlSettings {

    private val mm: MMKV = MMKV.mmkvWithID("torch_control")
    private const val KEY_CONTROL_LAYOUT = "control_layout"
    private const val KEY_IME_MAGNIFIER = "ime_magnifier_auto_show"
    private const val DEFAULT_VALUE = ""

    val controlLayout: StringSetting = StringSetting()

    val imeMagnifierAutoShow: BooleanSetting = BooleanSetting(KEY_IME_MAGNIFIER, true)

    class StringSetting {

        fun getValue(): String = mm.decodeString(KEY_CONTROL_LAYOUT, DEFAULT_VALUE) ?: DEFAULT_VALUE

        fun save(value: String) {
            mm.encode(KEY_CONTROL_LAYOUT, value)
        }

        fun reset() {
            mm.encode(KEY_CONTROL_LAYOUT, DEFAULT_VALUE)
        }
    }

    class BooleanSetting(private val key: String, private val defaultValue: Boolean) {

        private val _flow = MutableStateFlow(mm.decodeBool(key, defaultValue))
        val flow: StateFlow<Boolean> = _flow

        fun getValue(): Boolean = _flow.value

        fun save(value: Boolean) {
            mm.encode(key, value)
            _flow.value = value
        }

        fun reset() {
            save(defaultValue)
        }
    }
}
