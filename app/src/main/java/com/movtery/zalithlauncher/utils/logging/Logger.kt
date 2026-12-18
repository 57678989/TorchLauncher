package com.movtery.zalithlauncher.utils.logging

import android.util.Log

/**
 * 启动器日志（ZL2 Logger 的工程适配桩）。
 * 先落到 logcat；后续如需落日志文件，再桥接到工程现有日志目录。
 */
object Logger {

    private const val TAG = "ZL2Input"

    fun error(tag: String, msg: String, t: Throwable? = null) {
        Log.e(TAG, "[$tag] $msg", t)
    }

    fun warning(tag: String, msg: String, t: Throwable? = null) {
        Log.w(TAG, "[$tag] $msg", t)
    }

    fun info(tag: String, msg: String, t: Throwable? = null) {
        Log.i(TAG, "[$tag] $msg", t)
    }

    fun debug(tag: String, msg: String, t: Throwable? = null) {
        Log.d(TAG, "[$tag] $msg", t)
    }
}
