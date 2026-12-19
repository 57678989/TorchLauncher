package com.movtery.zalithlauncher.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList

interface TitledNavKey

@Composable
fun rememberTitledNavBackStack(vararg elements: TitledNavKey): SnapshotStateList<TitledNavKey> =
    remember { mutableStateListOf(*elements) }

fun <E : TitledNavKey> SnapshotStateList<E>.clearWith(navKey: E) {
    val targetClass = navKey::class.java
    if (none { it::class.java == targetClass }) {
        add(navKey)
    }
    removeIf { it::class.java != targetClass }
}