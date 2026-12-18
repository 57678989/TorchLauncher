package com.movtery.zalithlauncher.bridge

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

const val CURSOR_ENABLED = 1
const val CURSOR_DISABLED = 0

object ZLBridgeStates {

    private val _cursorMode = MutableStateFlow(CURSOR_ENABLED)
    val cursorMode = _cursorMode.asStateFlow()

    @JvmStatic
    fun changeCursorMode(mode: Int) {
        require(mode in 0..1)
        _cursorMode.update { mode }
    }
}
