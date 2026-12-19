package com.movtery.zalithlauncher.context

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

@Throws(IOException::class)
fun Context.copyAssetFile(fileName: String, output: File, overwrite: Boolean) {
    if (output.exists() && !overwrite) return
    output.parentFile?.mkdirs()
    assets.open(fileName).use { input ->
        FileOutputStream(output).use { out ->
            input.copyTo(out)
            out.flush()
            out.fd.sync()
        }
    }
}

@Throws(IOException::class)
fun Context.copyAssetFile(fileName: String, output: String, overwrite: Boolean) {
    copyAssetFile(fileName, File(output), overwrite)
}
