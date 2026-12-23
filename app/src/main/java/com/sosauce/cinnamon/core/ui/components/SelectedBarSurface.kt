@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.ui.glass.GlassToolbarAction
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidCapsule
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.styleError
import com.sosauce.cinnamon.core.ui.style.stylePress
import com.sosauce.cinnamon.core.utils.LocalScreen
import com.sosauce.cinnamon.features.contacts.domain.CuteContact
import com.sosauce.cinnamon.features.messaging.domain.CuteConversation
import com.sosauce.cinnamon.features.messaging.presentation.conversation.components.dialogs.DeleteConversationsDialog
import com.sosauce.nekobites.animations.AnimatedCounter
import com.sosauce.nekobites.helpers.rememberInteractionSource
import com.sosauce.sweetselect.SweetSelectState
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Selection bar:
 * - Material 3 Expressive: upstream M3E close button + connected [ButtonGroup] with animated width.
 * - ZeroUI: Liquid Glass selection bar `( ✕ 3 )  ( 📌   🗄   🗑 )`.
 */
@Composable
fun <T> SelectedBarSurface(
    modifier: Modifier = Modifier,
    items: List<T>,
    multiSelectState: SweetSelectState<T>,
    actions: @Composable (RowScope.() -> Unit)
) {
    if (isMaterial()) {
        Column(
            modifier = modifier
                .navigationBarsPadding()
                .fillMaxWidth(0.85f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = multiSelectState::clearSelected,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = contentColorFor(MaterialTheme.colorScheme.surfaceContainer)
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.close),
                        contentDescription = null
                    )
                    Spacer(Modifier.width(5.dp))
                    AnimatedCounter(
                        count = multiSelectState.selectedItems.size,
                        textStyle = MaterialTheme.typography.labelLargeEmphasized
                    )
                }
            }
            Spacer(Modifier.height(5.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxWidth(),
                content = actions
            )
        }
        return
    }

    val clearInteraction = remember { MutableInteractionSource() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 8.dp)
            .fillMaxWidth(0.92f)
    ) {
        LiquidCapsule(
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.stylePress(clearInteraction)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(
                        interactionSource = clearInteraction,
                        indication = null,
                        onClick = { multiSelectState.clearSelected() }
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                GlassIcon(icon = R.drawable.close, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                AnimatedCounter(
                    count = multiSelectState.selectedItems.size,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = MiuixTheme.colorScheme.onBackground
                    )
                )
            }
        }

        LiquidCapsule(
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                content = actions
            )
        }
    }
}

/**
 * Action shown as a button in a selected bar
 *
 * @param tint tint of the icon, the default content color when null
 */
data class SelectedBarAction(
    @DrawableRes val icon: Int,
    val tint: Color? = null,
    val onClick: () -> Unit
)

/**
 * Actions of a selected bar:
 * - Material 3 Expressive: connected [ButtonGroup] with `animateWidth`.
 * - ZeroUI: actions spread inside the glass toolbar.
 */
@Composable
fun RowScope.SelectedBarActions(
    actions: List<SelectedBarAction>
) {
    if (isMaterial()) {
        val interactionSources = List(actions.size) { rememberInteractionSource() }

        ButtonGroup(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            overflowIndicator = {}
        ) {
            actions.forEachIndexed { index, action ->
                customItem(
                    buttonGroupContent = {
                        Button(
                            onClick = action.onClick,
                            interactionSource = interactionSources[index],
                            shape = RoundedCornerShape(
                                topStart = if (index == 0) 50.dp else 4.dp,
                                bottomStart = if (index == 0) 50.dp else 4.dp,
                                topEnd = if (index == actions.lastIndex) 50.dp else 4.dp,
                                bottomEnd = if (index == actions.lastIndex) 50.dp else 4.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = contentColorFor(MaterialTheme.colorScheme.surfaceContainer)
                            ),
                            modifier = Modifier
                                .animateWidth(interactionSources[index])
                                .weight(1f)
                        ) {
                            Icon(
                                painter = painterResource(action.icon),
                                contentDescription = null,
                                tint = action.tint ?: LocalContentColor.current
                            )
                        }
                    },
                    menuContent = {}
                )
            }
        }
        return
    }

    actions.forEach { action ->
        GlassToolbarAction(
            icon = action.icon,
            contentDescription = null,
            tint = action.tint ?: MiuixTheme.colorScheme.onBackground,
            onClick = action.onClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ConversationsSelectedBar(
    modifier: Modifier = Modifier,
    items: List<CuteConversation>,
    multiSelectState: SweetSelectState<CuteConversation>,
    onDeleteConversations: () -> Unit,
    onPinThreads: () -> Unit,
    onArchiveThreads: () -> Unit
) {
    var showDeleteConversationsDialog by remember { mutableStateOf(false) }
    val screen = LocalScreen.current

    if (showDeleteConversationsDialog) {
        DeleteConversationsDialog(
            onDismissRequest = { showDeleteConversationsDialog = false },
            onDelete = {
                onDeleteConversations()
                showDeleteConversationsDialog = false
            },
            numberOfConversations = multiSelectState.selectedItems.size
        )
    }

    SelectedBarSurface(
        modifier = modifier,
        items = items,
        multiSelectState = multiSelectState
    ) {
        SelectedBarActions(
            actions = listOf(
                SelectedBarAction(
                    icon = R.drawable.pin_filled,
                    onClick = onPinThreads
                ),
                SelectedBarAction(
                    icon = if (screen is Screen.ArchivedThreads) R.drawable.unarchive_filled else R.drawable.archive_filled,
                    onClick = onArchiveThreads
                ),
                SelectedBarAction(
                    icon = R.drawable.delete_filled,
                    tint = styleError(),
                    onClick = { showDeleteConversationsDialog = true }
                )
            )
        )
    }
}

@Composable
fun ContactsSelectedBar(
    modifier: Modifier = Modifier,
    items: List<CuteContact>,
    multiSelectState: SweetSelectState<CuteContact>,
    onToggleFavorite: () -> Unit,
    onDeleteContacts: () -> Unit
) {
    SelectedBarSurface(
        modifier = modifier,
        items = items,
        multiSelectState = multiSelectState
    ) {
        SelectedBarActions(
            actions = listOf(
                SelectedBarAction(
                    icon = R.drawable.favorite_filled,
                    onClick = onToggleFavorite
                ),
                SelectedBarAction(
                    icon = R.drawable.delete_filled,
                    tint = styleError(),
                    onClick = onDeleteContacts
                )
            )
        )
    }
}
