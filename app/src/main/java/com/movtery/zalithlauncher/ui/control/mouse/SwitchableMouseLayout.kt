package com.movtery.zalithlauncher.ui.control.mouse

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.unit.IntSize
import com.movtery.zalithlauncher.bridge.CURSOR_ENABLED

@Composable
fun SwitchableMouseLayout(
    modifier: Modifier = Modifier,
    screenSize: IntSize,
    cursorMode: Int,
    isMoveOnlyPointer: (PointerId) -> Boolean,
    onOccupiedPointer: (PointerId) -> Unit,
    onReleasePointer: (PointerId) -> Unit,
) {
    Box(modifier = modifier) {
        if (cursorMode == CURSOR_ENABLED) {
            Icon(
                imageVector = Icons.Filled.Mouse,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}