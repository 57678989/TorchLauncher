package com.movtery.zalithlauncher.bridge

import android.util.Log

/**
 * 启动器日志桥（ZL2 LoggerBridge 的工程适配桩）。
 * 原版 append 走 native 写日志文件；工程桩先落到 logcat，不引入额外 native 符号。
 */
object LoggerBridge {

    private const val TAG = "ZL2Logger"

    fun append(log: String) {
        Log.i(TAG, log)
    }

    fun appendTitle(title: String) {
        append("==================== $title ====================")
    }

    fun appendInfo(info: String) {
        append("▷ $info")
    }
}
