package com.tungsten.fcl.game.sdl;

/**
 * SDL 文本输入通道的四个 native 符号（二进制约定）。
 *
 * 本项目不走 SDL 渲染与 SDL 手柄，所以这里是纯声明，
 * 谁都不应该调用它；保留是因为 libpojavexec.so 会按名字查找这个类。
 */
public final class SdlBridge {
    private SdlBridge() {}

    public static native boolean isSdlRenderActive();
    public static native boolean isNativeTextInputActive();
    public static native boolean setNativeTextInputActive(boolean active);
    public static native void initializeControllerSubsystems(boolean joypad, boolean haptic, boolean sensor);
}
