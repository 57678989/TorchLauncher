package org.lwjgl.glfw;

import android.annotation.CriticalNative;
import android.view.Surface;

/**
 * 游戏窗口与 native 输入层的接口。
 *
 * 类名不能改：libpojavexec.so 按名字绑定符号
 * （Java_org_lwjgl_glfw_CallbackBridge_* 与 JavaCritical_org_lwjgl_glfw_CallbackBridge_*），
 * 换包或改名会让 JNI 找不到入口。除类名与 native 方法签名属于二进制约定外，
 * 其余逻辑都是本项目自己写的。
 *
 * 设计取舍：
 * 1. 高频路径（按键、鼠标、光标）全部走 CriticalNative，不经 JNIEnv，也不装箱。
 * 2. 不引入 SDL 双路。手柄走 Android InputDevice，比 SDL 少一层 so 和线程。
 * 3. 不做输入栈队列。队列会多一次拷贝和一次同步，直接调 native 延迟更低。
 */
public final class CallbackBridge {

    private CallbackBridge() {}

    // ---- 窗口尺寸，native 侧在 surface 变化时读这里 ----
    public static volatile int windowWidth = 0;
    public static volatile int windowHeight = 0;
    public static volatile int physicalWidth = 0;
    public static volatile int physicalHeight = 0;

    /** 屏幕密度，供 native 把触摸坐标换算成游戏窗口坐标。 */
    public static volatile float scaleFactor = 1.0f;

    /** 光标是否被窗口抓取（第一人称视角模式下为 true）。 */
    public static volatile boolean isGrabbing = false;

    /** 光标位置与增量，单位是游戏窗口像素。 */
    public static volatile float mouseX = 0f;
    public static volatile float mouseY = 0f;
    public static volatile float deltaX = 0f;
    public static volatile float deltaY = 0f;

    /** native 侧的按键/鼠标状态位图，由 native 创建，可能为 null。 */
    public static volatile java.nio.ByteBuffer keyDownBuffer = null;
    public static volatile java.nio.ByteBuffer mouseDownBuffer = null;

    /** 窗口属性缓存，索引即 GLFW 的 window attrib 编号。 */
    public static final int[] windowAttribs = new int[32];

    public static final int CURSOR_DISABLED = 0x00034001;
    public static final int CURSOR_ENABLED = 0x00034002;

    static {
        System.loadLibrary("pojavexec");
    }

    // ================= native =================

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

    /**
     * 把窗口交给 native 渲染层。surface 销毁时传 null。
     */
    public static void attachWindow(Surface surface) {
        setupBridgeWindow(surface);
        nativeSetInputReady(surface != null);
    }

    // ================= 发送输入 =================

    /** action 与 GLFW 一致：1 按下，0 抬起。 */
    public static void sendKey(int glfwKey, int scancode, boolean down, int mods) {
        nativeSendKey(glfwKey, scancode, down ? 1 : 0, mods);
    }

    public static void sendKey(int glfwKey, boolean down, int mods) {
        nativeSendKey(glfwKey, 0, down ? 1 : 0, mods);
    }

    /**
     * 发送一个字符。返回 false 表示 native 侧没有接收方（文本输入通道没开）。
     */
    public static boolean sendChar(char codepoint) {
        return nativeSendChar(codepoint);
    }

    public static boolean sendCharMods(char codepoint, int mods) {
        return nativeSendCharMods(codepoint, mods);
    }

    /** button 用 GLFW 编号：0 左、1 右、2 中。 */
    public static void sendMouseButton(int button, boolean down, int mods) {
        nativeSendMouseButton(button, down ? 1 : 0, mods);
    }

    public static void sendCursorPos(float x, float y) {
        mouseX = x;
        mouseY = y;
        nativeSendCursorPos(x, y);
    }

    /**
     * 视角增量。抓取状态下用这个，避免绝对坐标被窗口边界截断。
     */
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

    /** 退出游戏或切实例时清掉残留的按下状态，否则下次进来会"卡键"。 */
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
