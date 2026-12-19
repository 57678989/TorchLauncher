package com.tungsten.fcl.game.sdl;

public final class SdlBridge {
    private SdlBridge() {}

    public static native boolean isSdlRenderActive();
    public static native boolean isNativeTextInputActive();
    public static native boolean setNativeTextInputActive(boolean active);
    public static native void initializeControllerSubsystems(boolean joypad, boolean haptic, boolean sensor);
}
