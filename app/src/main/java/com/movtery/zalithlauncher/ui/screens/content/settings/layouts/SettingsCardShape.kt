package com.movtery.zalithlauncher.ui.screens.content.settings.layouts

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class CardPosition {
    Top,
    TopStart,
    TopEnd,
    Middle,
    Bottom,
    BottomStart,
    BottomEnd,
    Single,
}

@Composable
fun rememberSettingsCardShape(
    position: CardPosition,
    outerShape: Dp = 28.dp,
    innerShape: Dp = 4.dp,
): Shape {
    return remember(position, outerShape, innerShape) {
        when (position) {
            CardPosition.Top -> RoundedCornerShape(
                topStart = outerShape,
                topEnd = outerShape,
                bottomStart = innerShape,
                bottomEnd = innerShape,
            )
            CardPosition.TopStart -> RoundedCornerShape(
                topStart = outerShape,
                topEnd = innerShape,
                bottomStart = innerShape,
                bottomEnd = innerShape,
            )
            CardPosition.TopEnd -> RoundedCornerShape(
                topStart = innerShape,
                topEnd = outerShape,
                bottomStart = innerShape,
                bottomEnd = innerShape,
            )
            CardPosition.Middle -> RoundedCornerShape(innerShape)
            CardPosition.Bottom -> RoundedCornerShape(
                topStart = innerShape,
                topEnd = innerShape,
                bottomStart = outerShape,
                bottomEnd = outerShape,
            )
            CardPosition.BottomStart -> RoundedCornerShape(
                topStart = innerShape,
                topEnd = innerShape,
                bottomStart = outerShape,
                bottomEnd = innerShape,
            )
            CardPosition.BottomEnd -> RoundedCornerShape(
                topStart = innerShape,
                topEnd = innerShape,
                bottomStart = innerShape,
                bottomEnd = outerShape,
            )
            CardPosition.Single -> RoundedCornerShape(outerShape)
        }
    }
}
