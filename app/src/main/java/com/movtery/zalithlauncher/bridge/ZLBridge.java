package com.movtery.zalithlauncher.bridge;

import org.lwjgl.glfw.CallbackBridge;

/**
 * ZL2 AWT 渲染路径桥接桩。
 *
 * 工程运行时走 LWJGL 通道（见 game/input/LWJGLCharSender），AWT 事件路尚未接入；
 * 这里仅保留高层方法签名以保持编译自洽：字符事件转发到 LWJGL 通道，
 * AWT 按键/鼠标事件暂不派发，待后续 AWT 渲染支持时再补 native 通道。
 */
public final class ZLBridge {

    private ZLBridge() {}

    public static void sendChar(char keychar) {
        CallbackBridge.sendChar(keychar, 0);
    }

    public static void sendKey(char keychar, int keycode) {
        // AWT 按键路径未接入工程 LWJGL 运行时，保留签名待后续支持。
    }

    public static void sendKey(char keychar, int keycode, int state) {
        // AWT 按键路径未接入工程 LWJGL 运行时，保留签名待后续支持。
    }
}
