@file:OptIn(ExperimentalMaterial3Api::class)

package com.sosauce.cinnamon.core.ui.style

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.miuix.AlertDialog

/**
 * Date chooser.
 *
 * Material 3 gets the Material `DatePickerDialog`. ZeroUI keeps the Material calendar (Miuix has no
 * date picker) but drops its window: the dialog chrome becomes the HyperOS one of [AlertDialog],
 * which the raw `DatePickerDialog` bypassed by drawing its own tonal surface, shape and scrim.
 */
@Composable
fun StyledDatePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    state: DatePickerState,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = { DatePicker(state = state) }
) {
    if (isMaterial()) {
        // Material's date picker draws its own header (the selected date) inside the dialog, so
        // [title] is only used by the ZeroUI branch, where the HyperOS dialog needs one
        DatePickerDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier,
            dismissButton = dismissButton
        ) { content() }
        return
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title ?: { Text(stringResource(R.string.select_date)) },
        text = content,
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}

/**
 * Time chooser, same as [StyledDatePickerDialog] for the clock.
 */
@Composable
fun StyledTimePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    state: TimePickerState,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = { TimePicker(state = state) }
) {
    if (isMaterial()) {
        TimePickerDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            title = title ?: { Text(stringResource(R.string.select_time)) },
            modifier = modifier,
            dismissButton = dismissButton
        ) { content() }
        return
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title ?: { Text(stringResource(R.string.select_time)) },
        text = content,
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}
