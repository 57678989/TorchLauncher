package com.movtery.zalithlauncher.utils.file

import java.io.InputStream
import java.nio.charset.StandardCharsets

/**
 * 把输入流按 UTF-8 读成字符串（ZL2 FileUtils 的工程适配桩）。
 */
fun InputStream.readString(): String = use {
    it.readBytes().toString(StandardCharsets.UTF_8)
}
