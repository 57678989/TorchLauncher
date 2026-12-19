package com.movtery.zalithlauncher.ui.screens.content.elements

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.screens.TitledNavKey

@Composable
fun CategoryIcon(
    @DrawableRes
    icon: Int,
    @StringRes
    textRes: Int
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = stringResource(textRes),
        modifier = Modifier.size(24.dp)
    )
}

data class CategoryItem(
    val key: TitledNavKey,
    val icon: @Composable () -> Unit,
    val textRes: Int,
    val division: Boolean = false
)