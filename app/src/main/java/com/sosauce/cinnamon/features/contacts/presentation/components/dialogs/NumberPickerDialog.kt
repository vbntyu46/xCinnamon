package com.sosauce.cinnamon.features.contacts.presentation.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.glass.CinnamonGlassDialog
import com.sosauce.cinnamon.core.utils.beautifyNumber
import com.sosauce.cinnamon.core.ui.style.StyledDialogButton
import com.sosauce.cinnamon.core.ui.style.StyledOptionCard
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun NumberPickerDialog(
    onDismissRequest: () -> Unit,
    onPickNumber: (String) -> Unit,
    phoneNumbers: List<String>,
    callRecipient: String? = null
) {
    CinnamonGlassDialog(
        onDismissRequest = onDismissRequest,
        title = when {
            callRecipient == null -> stringResource(R.string.select_number)
            callRecipient.isBlank() -> stringResource(R.string.call)
            else -> stringResource(R.string.call_recipient, callRecipient)
        }
    ) { dismissThen ->
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            phoneNumbers.fastForEachIndexed { index, number ->
                StyledOptionCard(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    onClick = { dismissThen { onPickNumber(number) } }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = number.beautifyNumber(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MiuixTheme.colorScheme.onSurfaceContainer
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            StyledDialogButton(
                text = stringResource(R.string.cancel),
                onClick = { dismissThen(onDismissRequest) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
