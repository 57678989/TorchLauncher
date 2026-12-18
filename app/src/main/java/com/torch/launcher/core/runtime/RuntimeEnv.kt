package com.torch.launcher.core.runtime

import android.content.Context
import android.system.Os
import com.tungsten.fclauncher.bridge.FCLBridge
import java.io.File

object RuntimeEnv {

    fun apply(
        ctx: Context,
        javaHome: File,
        gameDir: File,
        libraryPath: String,
        renderer: RendererSpec,
    ) {
        val nativeDir = ctx.applicationInfo.nativeLibraryDir
        val systemPath = System.getenv("PATH") ?: ""

        set("HOME", gameDir.absolutePath)
        set("JAVA_HOME", javaHome.absolutePath)
        set("PATH", "${javaHome.absolutePath}/bin:$systemPath")
        set("LD_LIBRARY_PATH", libraryPath)
        set("TMPDIR", ctx.cacheDir.absolutePath)
        set("POJAV_NATIVEDIR", nativeDir)
        set("FCL_NATIVEDIR", nativeDir)

        runCatching {
            set("DALVIK_JAVAVM", FCLBridge.getJavaVMPointer().toString())
            FCLBridge.jObjectToString(ctx.applicationContext)?.let { set("DALVIK_APPLICATION", it) }
        }

        set("ALSOFT_DRIVERS", "opensl")

        set("POJAV_RENDERER", renderer.id)
        renderer.env.forEach { (k, v) -> set(k, v) }
        set("FORCE_VSYNC", "false")
    }

    private fun set(key: String, value: String) {
        runCatching { Os.setenv(key, value, true) }
    }
}
