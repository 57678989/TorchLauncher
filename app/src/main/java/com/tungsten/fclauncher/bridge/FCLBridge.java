package com.tungsten.fclauncher.bridge;

import android.view.Surface;

import java.util.List;

public final class FCLBridge {

    public interface ExitCallback {
        void onExit(int code);
    }

    private ExitCallback exitCallback;

    public FCLBridge() {}

    static {

        System.loadLibrary("bytehook");
        System.loadLibrary("fcl");
    }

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

    public void onExit(int code) {
        ExitCallback cb = exitCallback;
        if (cb != null) cb.onExit(code);
    }

    public void setExitCallback(ExitCallback callback) {
        this.exitCallback = callback;
    }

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

    public void loadAllInDirectory(java.io.File dir) {
        if (dir == null || !dir.isDirectory()) return;
        java.io.File[] files = dir.listFiles();
        if (files == null) return;
        for (java.io.File f : files) {
            if (f.getName().endsWith(".so")) dlopen(f.getAbsolutePath());
        }
    }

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
