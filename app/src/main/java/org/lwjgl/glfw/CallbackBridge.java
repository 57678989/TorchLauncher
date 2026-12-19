package org.lwjgl.glfw;

import android.annotation.CriticalNative;
import android.view.Surface;

import com.movtery.inputmap.keycodes.LwjglGlfwKeycode;

public final class CallbackBridge {

    private CallbackBridge() {}

    public volatile static boolean holdingAlt, holdingCapslock, holdingCtrl, holdingNumlock, holdingShift;

    public static volatile int windowWidth = 0;
    public static volatile int windowHeight = 0;
    public static volatile int physicalWidth = 0;
    public static volatile int physicalHeight = 0;

    public static volatile float scaleFactor = 1.0f;

    public static volatile boolean isGrabbing = false;

    public static volatile float mouseX = 0f;
    public static volatile float mouseY = 0f;
    public static volatile float deltaX = 0f;
    public static volatile float deltaY = 0f;

    public static volatile java.nio.ByteBuffer keyDownBuffer = null;
    public static volatile java.nio.ByteBuffer mouseDownBuffer = null;

    public static final int[] windowAttribs = new int[32];

    public static final int CURSOR_DISABLED = 0x00034001;
    public static final int CURSOR_ENABLED = 0x00034002;

    static {
        System.loadLibrary("pojavexec");
    }

    @CriticalNative
    public static native void nativeSendKey(int key, int scancode, int action, int mods);

    @CriticalNative
    public static native boolean nativeSendChar(char codepoint);

    @CriticalNative
    public static native boolean nativeSendCharMods(char codepoint, int mods);

    @CriticalNative
    public static native void nativeSendMouseButton(int button, int action, int mods);

    @CriticalNative
    public static native void nativeSendCursorPos(float x, float y);

    @CriticalNative
    public static native void nativeSendScroll(double xoffset, double yoffset);

    @CriticalNative
    public static native void nativeSendScreenSize(int width, int height);

    @CriticalNative
    public static native void nativeResetInputState();

    @CriticalNative
    public static native void nativeSetUseInputStackQueue(boolean useInputStackQueue);

    public static native void setupBridgeWindow(Surface surface);

    public static native void nativeSetGrabbing(boolean grab);

    public static native void nativeSetWindowAttrib(int attrib, int value);

    public static native int getFps();

    public static native void nativeClipboard(int action, String data);

    public static native void nativeSetInputReady(boolean ready);

    public static native void nativeEnableGamepadDirectInput(boolean enable);

    public static native void nativeNotifyLauncher(int type, int action, int x, int y);

    public static void attachWindow(Surface surface) {
        setupBridgeWindow(surface);
        nativeSetInputReady(surface != null);
    }

    public static void sendKey(int glfwKey, int scancode, boolean down, int mods) {
        nativeSendKey(glfwKey, scancode, down ? 1 : 0, mods);
    }

    public static void sendKey(int glfwKey, boolean down, int mods) {
        nativeSendKey(glfwKey, 0, down ? 1 : 0, mods);
    }

    public static boolean sendChar(char codepoint) {
        return nativeSendChar(codepoint);
    }

    public static boolean sendCharMods(char codepoint, int mods) {
        return nativeSendCharMods(codepoint, mods);
    }

    public static void sendKeycode(int keycode, char keychar, int scancode, int modifiers, boolean isDown) {
        if (keycode > LwjglGlfwKeycode.GLFW_KEY_UNKNOWN && keycode <= LwjglGlfwKeycode.GLFW_KEY_LAST) {
            nativeSendKey(keycode, scancode, isDown ? 1 : 0, modifiers);
        }
        if (isDown && !Character.isISOControl(keychar)) {
            nativeSendCharMods(keychar, modifiers);
            nativeSendChar(keychar);
        }
    }

    public static void sendChar(char keychar, int modifiers) {
        nativeSendCharMods(keychar, modifiers);
        nativeSendChar(keychar);
    }

    public static void sendKeyPress(int keyCode, int modifiers, boolean status) {
        sendKeyPress(keyCode, 0, modifiers, status);
    }

    public static void sendKeyPress(int keyCode, int scancode, int modifiers, boolean status) {
        sendKeyPress(keyCode, '\u0000', scancode, modifiers, status);
    }

    public static void sendKeyPress(int keyCode, char keyChar, int scancode, int modifiers, boolean status) {
        sendKeycode(keyCode, keyChar, scancode, modifiers, status);
    }

    public static void sendKeyPress(int keyCode) {
        sendKeyPress(keyCode, getCurrentMods(), true);
        sendKeyPress(keyCode, getCurrentMods(), false);
    }

    public static int getCurrentMods() {
        int currMods = 0;
        if (holdingAlt) currMods |= LwjglGlfwKeycode.GLFW_MOD_ALT;
        if (holdingCapslock) currMods |= LwjglGlfwKeycode.GLFW_MOD_CAPS_LOCK;
        if (holdingCtrl) currMods |= LwjglGlfwKeycode.GLFW_MOD_CONTROL;
        if (holdingNumlock) currMods |= LwjglGlfwKeycode.GLFW_MOD_NUM_LOCK;
        if (holdingShift) currMods |= LwjglGlfwKeycode.GLFW_MOD_SHIFT;
        return currMods;
    }

    public static void setModifiers(int keyCode, boolean isDown) {
        switch (keyCode) {
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_SHIFT:
                holdingShift = isDown;
                return;
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_CONTROL:
                holdingCtrl = isDown;
                return;
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_ALT:
                holdingAlt = isDown;
                return;
            case LwjglGlfwKeycode.GLFW_KEY_CAPS_LOCK:
                holdingCapslock = isDown;
                return;
            case LwjglGlfwKeycode.GLFW_KEY_NUM_LOCK:
                holdingNumlock = isDown;
                return;
        }
    }

    public static void sendMouseButton(int button, boolean down, int mods) {
        nativeSendMouseButton(button, down ? 1 : 0, mods);
    }

    public static void sendCursorPos(float x, float y) {
        mouseX = x;
        mouseY = y;
        nativeSendCursorPos(x, y);
    }

    public static void sendLookDelta(float dx, float dy) {
        deltaX = dx;
        deltaY = dy;
        mouseX += dx;
        mouseY += dy;
        nativeSendCursorPos(mouseX, mouseY);
    }

    public static void sendScroll(double xoffset, double yoffset) {
        nativeSendScroll(xoffset, yoffset);
    }

    public static void sendWindowSize(int width, int height) {
        windowWidth = width;
        windowHeight = height;
        nativeSendScreenSize(width, height);
    }

    public static void resetInput() {
        nativeResetInputState();
    }

    public static void setGrabbing(boolean grab) {
        if (isGrabbing == grab) return;
        isGrabbing = grab;
        nativeSetGrabbing(grab);
    }

    public static void setWindowAttrib(int attrib, int value) {
        if (attrib >= 0 && attrib < windowAttribs.length) windowAttribs[attrib] = value;
        nativeSetWindowAttrib(attrib, value);
    }

    public static int getWindowAttrib(int attrib) {
        return attrib >= 0 && attrib < windowAttribs.length ? windowAttribs[attrib] : 0;
    }

    public static void setClipboard(int action, String data) {
        nativeClipboard(action, data);
    }
}
