package com.movtery.zalithlauncher.path

import com.torch.launcher.TorchApp
import java.io.File

/**
 * 启动器目录定位（ZL2 PathManager 的工程适配桩）。
 * 控制布局与样式文件落在应用私有目录下的 control_layouts 子目录，
 * 与现有 .torchlayout 布局目录隔离。
 */
object PathManager {

    @JvmField
    val DIR_CONTROL_LAYOUTS: File =
        File(TorchApp.instance.filesDir, "control_layouts").apply { mkdirs() }
}
