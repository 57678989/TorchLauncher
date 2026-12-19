package com.movtery.zalithlauncher.ui.theme

import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun MaterialAlertDialogBuilder.createThemed(): AlertDialog = create()

fun MaterialAlertDialogBuilder.showThemed(): AlertDialog = createThemed().also { it.show() }