package com.sosauce.cinnamon.core.ui.components.dialogs

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.miuix.AlertDialog
import com.sosauce.cinnamon.core.ui.miuix.TextButton

/**
 * A call that is waiting for the user to confirm it, so a stray tap on the dialpad button, on a
 * contact row or on a call log can't dial on its own.
 *
 * @param number the number that will be dialed
 * @param displayName who the number belongs to, when it's known (shown instead of the number)
 */
@Stable
data class PendingCall(
    val number: String,
    val displayName: String? = null
) {
    /** Who the dialog says the call is for */
    val label: String get() = displayName?.takeIf { it.isNotBlank() } ?: number
}

/**
 * "Call %1$s ?" confirmation, shown when [PendingCall] is not null and the user hasn't turned
 * [com.sosauce.cinnamon.core.datastore.rememberConfirmBeforeCall] off.
 */
@Composable
fun ConfirmCallDialog(
    call: PendingCall,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        // no tint: the dialog already colors the icon slot with the accent color of the style
        icon = { Icon(painter = painterResource(R.drawable.call), contentDescription = null) },
        title = { Text(stringResource(R.string.confirm_call_title, call.label)) },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.call))
            }
        }
    )
}
