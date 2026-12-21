package com.sosauce.cinnamon.features.messaging.presentation.conversation.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.glass.CinnamonGlassDialog
import com.sosauce.cinnamon.core.ui.style.DialogButtonKind
import com.sosauce.cinnamon.core.ui.style.StyledDialogButton

/**
 * Confirmation before deleting several conversations at once
 */
@Composable
fun DeleteConversationsDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
    numberOfConversations: Int
) {
    DeleteConfirmationDialog(
        title = pluralStringResource(
            R.plurals.plural_delete_conversations,
            numberOfConversations,
            numberOfConversations
        ),
        text = pluralStringResource(
            R.plurals.delete_x_conversations_confirm,
            numberOfConversations,
            numberOfConversations
        ),
        onDismissRequest = onDismissRequest,
        onDelete = onDelete
    )
}

/**
 * Confirmation before deleting the conversation that's currently open
 */
@Composable
fun DeleteConversationDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit
) {
    DeleteConfirmationDialog(
        title = stringResource(R.string.delete_convo),
        text = stringResource(R.string.delete_convo_u_sure),
        onDismissRequest = onDismissRequest,
        onDelete = onDelete
    )
}

@Composable
private fun DeleteConfirmationDialog(
    title: String,
    text: String,
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit
) {
    CinnamonGlassDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        summary = text
    ) { dismissThen ->
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StyledDialogButton(
                text = stringResource(R.string.cancel),
                onClick = { dismissThen(onDismissRequest) },
                modifier = Modifier.weight(1f)
            )
            StyledDialogButton(
                text = stringResource(R.string.delete),
                onClick = { dismissThen(onDelete) },
                modifier = Modifier.weight(1f),
                kind = DialogButtonKind.Destructive
            )
        }
    }
}
