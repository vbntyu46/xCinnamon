@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components.menus

import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.util.fastForEachIndexed
import com.sosauce.cinnamon.core.ui.miuix.MiuixDropdownPopup
import com.sosauce.cinnamon.core.ui.miuix.MiuixMenuItem
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.utils.getItemShape
import com.sosauce.cinnamon.features.messaging.presentation.conversation.components.bottombar.MoreOptions
import com.sosauce.nekobites.components.SelectOverlayAction

/**
 * Popup menu listing [options], dismissed once an option is clicked:
 * - Material 3 Expressive: upstream [DropdownMenuPopup] + [DropdownMenuGroup].
 * - ZeroUI: HyperOS [MiuixDropdownPopup].
 */
@Composable
fun MoreOptionsMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    options: List<MoreOptions>
) {
    if (isMaterial()) {
        DropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = onDismissRequest
        ) {
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShapes()
            ) {
                options.fastForEachIndexed { index, option ->
                    DropdownMenuItem(
                        onClick = {
                            option.onClick()
                            onDismissRequest()
                        },
                        shape = MenuDefaults.getItemShape(index, options.lastIndex),
                        leadingIcon = {
                            Icon(
                                painter = painterResource(option.icon),
                                contentDescription = null,
                                tint = option.tint ?: LocalContentColor.current
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(option.text),
                                color = option.tint ?: LocalContentColor.current
                            )
                        }
                    )
                }
            }
        }
        return
    }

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
