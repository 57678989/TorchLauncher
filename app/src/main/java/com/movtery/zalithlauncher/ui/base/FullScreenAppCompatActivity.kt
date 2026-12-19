package com.movtery.zalithlauncher.ui.base

import android.app.Activity
import android.view.Window

abstract class FullScreenAppCompatActivity : Activity() {

    fun attachDialogWindow(window: Window): () -> Unit = {}
}
