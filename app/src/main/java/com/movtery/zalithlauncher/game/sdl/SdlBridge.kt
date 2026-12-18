package com.movtery.zalithlauncher.game.sdl

import com.tungsten.fcl.game.sdl.SdlBridge as NativeSdlBridge

/**
 * ZL2 输入层使用的 SDL 通道开关桩。
 * 工程运行时为 LWJGL 单路，默认不走 SDL 渲染路径；isSdlRenderActive 桥接现有 native 桥接。
 */
object SdlBridge {

    /** 是否启用 SDL 输入通道。工程 LWJGL 单路，固定为 false。 */
    fun getSdlEnabled(): Boolean = false

    fun isSdlRenderActive(): Boolean =
        runCatching { NativeSdlBridge.isSdlRenderActive() }.getOrDefault(false)

    /** 通知 SDL 侧交还文本输入焦点，工程内暂为空实现。 */
    fun requestComposeFocus() {}
}
