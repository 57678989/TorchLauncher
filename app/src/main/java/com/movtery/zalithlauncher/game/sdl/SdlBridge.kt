package com.movtery.zalithlauncher.game.sdl

import com.tungsten.fcl.game.sdl.SdlBridge as NativeSdlBridge

object SdlBridge {

    @JvmStatic
    fun getSdlEnabled(): Boolean = false

    @JvmStatic
    fun isSdlRenderActive(): Boolean =
        runCatching { NativeSdlBridge.isSdlRenderActive() }.getOrDefault(false)

    @JvmStatic
    fun requestComposeFocus() {}
}