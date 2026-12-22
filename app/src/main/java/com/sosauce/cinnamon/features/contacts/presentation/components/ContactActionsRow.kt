@file:OptIn(ExperimentalUuidApi::class, ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.contacts.presentation.components

import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.sosauce.cinnamon.core.ui.miuix.FilledTonalIconButton
import com.sosauce.cinnamon.core.ui.style.isMaterial
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.util.fastMap
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.utils.getThreadIdOrCreate
import com.sosauce.cinnamon.features.contacts.presentation.ContactDetailsAction
import com.sosauce.cinnamon.features.contacts.presentation.ContactDetailsState
import com.sosauce.cinnamon.features.contacts.presentation.components.dialogs.NumberPickerDialog
import com.sosauce.cinnamon.features.phone.domain.CallTrigger
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import com.sosauce.cinnamon.core.ui.style.styleColors

@Composable
fun ContactActionsRow(
    state: ContactDetailsState,
    onNavigate: (Screen) -> Unit,
    onHandleContactDetailsAction: (ContactDetailsAction) -> Unit,
    onPlayFavoriteAnimation: () -> Unit
) {

    val context = LocalContext.current
    val interactionSources = List(4) { remember { MutableInteractionSource() } }
    var showNumberPicker by remember { mutableStateOf(false) }
    var action by remember { mutableStateOf(NumberPickerAction.MESSAGE) }
    val actions = buildList {
        if (state.contact.phoneNumbers.isNotEmpty()) {
            add(
                ContactActionsItem(
                    icon = R.drawable.call,
                    description = R.string.call,
                    onClick = {
                        if (state.contact.phoneNumbers.size > 1) {
                            action = NumberPickerAction.CALL
                            showNumberPicker = true
                        } else {
                            val number = state.contact.phoneNumbers.first().number
                            onHandleContactDetailsAction(ContactDetailsAction.CallNumber(number))
                        }
                    }
                )
            )
            add(
                ContactActionsItem(
                    icon = R.drawable.messages_filled,
                    description = R.string.send_msg,
                    onClick = {
                        if (state.contact.phoneNumbers.size > 1) {
                            action = NumberPickerAction.MESSAGE
                            showNumberPicker = true
                        } else {
                            val threadId =
                                state.contact.phoneNumbers.first().number.getThreadIdOrCreate(
                                    context
                                )
                            onNavigate(Screen.ConversationDetails(threadId))
                        }
                    }
                )
            )
        }
//        add(
//            ContactActionsItem(
//                icon = if (state.contact.isFavorite) R.drawable.favorite_filled else R.drawable.favorite,
//                onClick = {
//                    onHandleContactDetailsAction(ContactDetailsAction.ToggleFavorite)
//                    onPlayFavoriteAnimation()
//                },
//                tint = if (state.contact.isFavorite) styleColors().error else null
//            )
//        )

    }

    if (showNumberPicker) {
        NumberPickerDialog(
            callRecipient = state.contact.displayName.takeIf { action == NumberPickerAction.CALL },
            onDismissRequest = { showNumberPicker = false },
            onPickNumber = { number ->
                showNumberPicker = false
                when (action) {
                    NumberPickerAction.MESSAGE -> {
                        val threadId = number.getThreadIdOrCreate(context)
                        onNavigate(Screen.ConversationDetails(threadId))
                    }

                    NumberPickerAction.CALL -> onHandleContactDetailsAction(
                        ContactDetailsAction.CallNumber(number, CallTrigger.NUMBER_PICKER)
                    )
                }
            },
            phoneNumbers = state.contact.phoneNumbers.fastMap { it.number }
        )
    }


    if (isMaterial()) {
        ButtonGroup(
            overflowIndicator = {}
        ) {
            actions.forEachIndexed { index, item ->
                customItem(
                    {
                        androidx.compose.material3.FilledTonalIconButton(
                            onClick = item.onClick,
                            interactionSource = interactionSources[index],
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier
                                .weight(1f)
                                .size(IconButtonDefaults.mediumContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide))
                                .animateWidth(interactionSources[index])
                        ) {
                            Icon(
                                painter = painterResource(item.icon),
                                contentDescription = stringResource(item.description)
                            )
                        }
                    },
                    {}
                )
            }
        }
        return
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        actions.forEachIndexed { index, item ->
            FilledTonalIconButton(
                onClick = item.onClick,
                interactionSource = interactionSources[index],
                shape = RoundedCornerShape(16.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = styleColors().surfaceContainer,
                    contentColor = styleColors().primary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(item.icon),
                    contentDescription = stringResource(item.description)
                )
            }
        }
    }
}

private data class ContactActionsItem(
    val id: String = Uuid.random().toString(),
    val icon: Int,
    @StringRes val description: Int,
    val onClick: () -> Unit,
    val tint: Color? = null
)

internal enum class NumberPickerAction {
    MESSAGE,
    CALL
}
