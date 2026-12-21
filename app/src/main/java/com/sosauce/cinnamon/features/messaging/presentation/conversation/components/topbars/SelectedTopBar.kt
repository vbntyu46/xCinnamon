@file:OptIn(
    ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalHazeMaterialsApi::class
)

package com.sosauce.cinnamon.features.messaging.presentation.conversation.components.topbars

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import com.sosauce.cinnamon.core.ui.miuix.AlertDialog
import com.sosauce.cinnamon.core.ui.miuix.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.sosauce.cinnamon.core.ui.miuix.FilledIconButton
import androidx.compose.material3.Icon
import com.sosauce.cinnamon.core.ui.miuix.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.sosauce.cinnamon.core.ui.miuix.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.utils.selfAlignHorizontally
import com.sosauce.cinnamon.features.messaging.domain.CuteMessage
import com.sosauce.cinnamon.features.messaging.presentation.conversation.ConversationActions
import com.sosauce.nekobites.animations.AnimatedCounter
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidCapsule
import com.sosauce.cinnamon.core.ui.style.styleColors
import com.sosauce.nekobites.animations.bouncySpec
import com.sosauce.sweetselect.SweetSelectState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SelectedTopBar(
    sweetSelectState: SweetSelectState<CuteMessage>,
    onSelectAll: () -> Unit,
    onUnselectAll: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onHandleConversationActions: (ConversationActions) -> Unit
) {

    val clipboard = LocalClipboard.current
    var showDeleteMsgDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val colors = styleColors()

    if (showDeleteMsgDialog) {
        DeleteMessagesDialog(
            numberOfMessages = sweetSelectState.selectedItems.size,
            onDismissRequest = { showDeleteMsgDialog = false },
            onDelete = {
                onHandleConversationActions(
                    ConversationActions.DeleteSelectedMessages(
                        sweetSelectState.selectedItems.toList()
                    )
                )
                sweetSelectState.clearSelected()
                showDeleteMsgDialog = false
            }
        )
    }
    // the same liquid glass capsule the contacts / call log selection bars use: the raw M3 tonal
    // surface it used to draw here stayed Material chrome while the style was ZeroUI
    LiquidCapsule(
        modifier = Modifier
            .selfAlignHorizontally()
            .fillMaxWidth(0.95f)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Button(
            onClick = onUnselectAll,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.surfaceContainerHighest,
                contentColor = colors.onSurface
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.close),
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            AnimatedCounter(
                count = sweetSelectState.selectedItems.size,
                textStyle = MaterialTheme.typography.labelLargeEmphasized
            )
        }
        Spacer(Modifier.weight(1f))
        AnimatedVisibility(
            visible = sweetSelectState.selectedItems.size == 1,
            enter = scaleIn(bouncySpec()) + fadeIn(),
            exit = scaleOut(bouncySpec()) + fadeOut()
        ) {
            Row {
                IconButton(
                    onClick = {
                        val message =
                            sweetSelectState.selectedItems.firstOrNull()?.body ?: return@IconButton
                        println("forward, selected top bar: $message")
                        onNavigate(
                            Screen.Forwarding(message)
                        )
                    },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.forward),
                        contentDescription = null
                    )
                }
                IconButton(
                    onClick = {
                        val message =
                            sweetSelectState.selectedItems.firstOrNull()?.body ?: return@IconButton
                        scope.launch(Dispatchers.IO) {
                            clipboard.setClipEntry(
                                ClipEntry(
                                    ClipData.newPlainText(
                                        "",
                                        message
                                    )
                                )
                            )
                        }
                        onUnselectAll()
                    },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.copy_filled),
                        contentDescription = null
                    )
                }
            }
        }
        IconButton(
            onClick = onSelectAll
        ) {
            Icon(
                painter = painterResource(R.drawable.select_all),
                contentDescription = null
            )
        }
        FilledIconButton(
            onClick = { showDeleteMsgDialog = true },
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer
            ),
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.delete_filled),
                contentDescription = null
            )
        }
    }
}

@Composable
fun DeleteMessagesDialog(
    numberOfMessages: Int,
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(pluralStringResource(R.plurals.delete_msg, numberOfMessages, numberOfMessages))
        },
        text = {
            Text(
                text = stringResource(R.string.are_you_sure_irreversible)
            )
        },
        icon = {
            Icon(
                painter = painterResource(R.drawable.delete_filled),
                contentDescription = null
            )
        },
        confirmButton = {
            TextButton(
                onClick = onDelete,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
