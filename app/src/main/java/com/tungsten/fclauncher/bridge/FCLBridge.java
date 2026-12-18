package com.tungsten.fclauncher.bridge;

import android.view.Surface;

import java.util.List;

/**
 * Java 侧到 JVM 运行时的入口。
 *
 * 类名与包名不能改：libpojavexec.so / libfcl.so 里按名字绑定符号，
 * 且 libfcl 会反射调用本类的 {@code onExit(int)}。除这些二进制约定外，
 * 方法体全部是本项目自己实现的。
 *
 * 职责边界：本类只做 native 调用的薄封装与回调转发。
 * 环境变量、classpath、参数拼装都在 com.torch.launcher.core.runtime 里，
 * 这样启动流程可以单独测试，也不必把 Activity 传进来。
 */
public final class FCLBridge {

    /** 退出回调。native 侧在 JVM 结束后于同一线程回调。 */
    public interface ExitCallback {
        void onExit(int code);
    }

    private ExitCallback exitCallback;

    public FCLBridge() {}

    static {
        // libfcl 依赖 libbytehook，必须先加载 hook 再加载 fcl
        System.loadLibrary("bytehook");
        System.loadLibrary("fcl");
    }

    // ================= native（二进制约定） =================

    public native int redirectStdio(String path);

    public native int chdir(String path);

    public native void setenv(String key, String value);

    public native long dlopen(String path);

    public native void setLdLibraryPath(String path);

    public native void setupExitTrap(FCLBridge bridge);

    public static native void initializeHooks();

    public static native int setupBridgeSurfaceAWT(android.view.Surface surface);

    public static native long getJavaVMPointer();

    public static native String jObjectToString(Object object);

    // ================= 回调（native 反射调用） =================

    /**
     * JVM 退出。native 通过反射按这个名字找方法，签名必须保持 (I)V。
     */
    public void onExit(int code) {
        ExitCallback cb = exitCallback;
        if (cb != null) cb.onExit(code);
    }

    public void setExitCallback(ExitCallback callback) {
        this.exitCallback = callback;
    }

    // ================= 编排 =================

    /**
     * 依序加载运行时依赖。
     *
     * 顺序不是随便排的：libjli 带出 JVM 的启动器逻辑，libjvm 才是虚拟机本体；
     * 后面几个是 JVM 起来后按需 dlopen 的，提前加载能让它们的符号参与全局解析，
     * 避免游戏跑到一半才因为找不到 freetype / fontmanager 而崩。
     *
     * @param javaHome  JRE 根目录
     * @param extraLibs 需要额外预加载的 so（渲染器、openal 等）
     */
    public void loadRuntimeLibraries(String javaHome, List<String> extraLibs) {
        String jli = javaHome + "/lib/jli/libjli.so";
        String jvm = javaHome + "/lib/server/libjvm.so";
        String lib = javaHome + "/lib";

        dlopen(jli);
        dlopen(jvm);
        dlopen(lib + "/libfreetype.so");
        dlopen(lib + "/libverify.so");
        dlopen(lib + "/libjava.so");
        dlopen(lib + "/libnet.so");
        dlopen(lib + "/libnio.so");
        dlopen(lib + "/libawt.so");
        dlopen(lib + "/libawt_headless.so");
        dlopen(lib + "/libfontmanager.so");

        if (extraLibs != null) {
            for (String path : extraLibs) dlopen(path);
        }
    }

    /**
     * 预加载目录下所有 .so。用于 libawt 这类需要同目录符号的库。
     */
    public void loadAllInDirectory(java.io.File dir) {
        if (dir == null || !dir.isDirectory()) return;
        java.io.File[] files = dir.listFiles();
        if (files == null) return;
        for (java.io.File f : files) {
            if (f.getName().endsWith(".so")) dlopen(f.getAbsolutePath());
        }
    }

    /**
     * 装好退出陷阱。必须在启动 JVM 之前调用，
     * 否则 JVM 异常退出时进程会直接消失，拿不到退出码。
     */
    public void installExitTrap() {
        setupExitTrap(this);
    }

    public void setWorkingDirectory(String path) {
        chdir(path);
    }

    public void setLibraryPath(String path) {
        setLdLibraryPath(path);
    }

    public void putEnv(String key, String value) {
        setenv(key, value);
    }

    public int redirectStdout(String logPath) {
        return redirectStdio(logPath);
    }
}
