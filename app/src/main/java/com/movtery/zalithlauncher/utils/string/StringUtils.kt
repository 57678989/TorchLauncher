package com.movtery.zalithlauncher.utils.string

fun String.toSingleLine(replace: String = " "): String = this.replace("\n", replace)

fun String.isEmptyOrBlank(): Boolean = this.isEmpty() || this.isBlank()

fun String.isNotEmptyOrBlank(): Boolean = !this.isEmptyOrBlank()

fun Throwable.getMessageOrToString(): String = this.message ?: this.toString()
