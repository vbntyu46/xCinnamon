package com.sosauce.cinnamon.settings.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.miuix.SelectableTile
import com.sosauce.cinnamon.core.ui.miuix.SettingsGroup
import com.sosauce.cinnamon.core.ui.miuix.SettingsPicker
import com.sosauce.cinnamon.core.ui.style.styleColors
import com.sosauce.cinnamon.core.utils.SwipeAction

data class SwipeActionOption(
    val value: String,
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int
)

val NoSwipeAction = SwipeActionOption(SwipeAction.NONE, R.drawable.close, R.string.nothing)

@Composable
fun SwipeActionsSettings(
    options: List<SwipeActionOption>,
    swipeRight: String,
    swipeLeft: String,
    onSwipeRightChange: (String) -> Unit,
    onSwipeLeftChange: (String) -> Unit
) {
    SettingsGroup(title = stringResource(R.string.swipe_actions)) {
        SwipeActionPicker(
            title = R.string.swipe_right,
            options = options,
            selected = swipeRight,
            onSelect = onSwipeRightChange
        )
        SwipeActionPicker(
            title = R.string.swipe_left,
            options = options,
            selected = swipeLeft,
            onSelect = onSwipeLeftChange
        )
    }
}

@Composable
private fun SwipeActionPicker(
    @StringRes title: Int,
    options: List<SwipeActionOption>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val tileColor = styleColors().surfaceContainerHighest
    SettingsPicker(title = stringResource(title)) {
        items(options, key = { it.value }, contentType = { "action" }) { option ->
            SelectableTile(
                selected = selected == option.value,
                onClick = { onSelect(option.value) },
                label = stringResource(option.label),
                containerColor = tileColor
            ) {
                Icon(
                    painter = painterResource(option.icon),
                    contentDescription = null,
                    tint = contentColorFor(tileColor)
                )
            }
        }
    }
}
