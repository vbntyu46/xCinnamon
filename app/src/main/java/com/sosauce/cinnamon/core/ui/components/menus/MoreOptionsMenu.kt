package com.sosauce.cinnamon.core.ui.components.menus

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sosauce.cinnamon.core.ui.miuix.MiuixDropdownPopup
import com.sosauce.cinnamon.core.ui.miuix.MiuixMenuItem
import com.sosauce.cinnamon.features.messaging.presentation.conversation.components.bottombar.MoreOptions
import com.sosauce.nekobites.components.SelectOverlayAction

/**
 * HyperOS popup menu listing [options], it is dismissed once an option is clicked
 */
@Composable
fun MoreOptionsMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    options: List<MoreOptions>
) {
    MiuixDropdownPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest
    ) {
        options.forEachIndexed { index, option ->
            MiuixMenuItem(
                text = stringResource(option.text),
                icon = option.icon,
                tint = option.tint,
                isFirst = index == 0,
                isLast = index == options.lastIndex,
                onClick = {
                    option.onClick()
                    onDismissRequest()
                }
            )
        }
    }
}

@Composable
fun List<MoreOptions>.toSelectOverlayActions(): List<SelectOverlayAction> {
    val errorColor = MaterialTheme.colorScheme.error
    return map { option ->
        SelectOverlayAction(
            label = stringResource(option.text),
            icon = option.icon,
            isDestructive = option.tint == errorColor,
            onClick = option.onClick
        )
    }
}
