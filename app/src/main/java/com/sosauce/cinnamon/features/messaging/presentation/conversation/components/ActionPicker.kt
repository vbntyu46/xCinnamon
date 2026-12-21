@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.messaging.presentation.conversation.components

import com.sosauce.cinnamon.core.ui.miuix.MiuixMenuItem
import com.sosauce.cinnamon.core.ui.miuix.MiuixDropdownPopup
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R

@Composable
fun ActionPicker(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onUpdateMediasToSend: (Uri) -> Unit,
) {

    val photoPickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
            it?.let { uri ->
                onUpdateMediasToSend(uri)
            }
        }

    val filePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
            it?.let { uri ->
                onUpdateMediasToSend(uri)
            }
        }


    val actionPickerItems = listOf(
        ActionPickerItem(
            text = R.string.capture,
            icon = R.drawable.camera,
            onClick = {}
        ),
        ActionPickerItem(
            text = R.string.attach_media,
            icon = R.drawable.add_photo,
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageAndVideo
                    )
                )
            }
        ),
        ActionPickerItem(
            text = R.string.attach_file,
            icon = R.drawable.file,
            onClick = {
                filePickerLauncher.launch(arrayOf("*/*"))
            }
        )
    )

    MiuixDropdownPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        alignEnd = false
    ) {
        actionPickerItems.forEach { item ->
            MiuixMenuItem(
                text = stringResource(item.text),
                icon = item.icon,
                onClick = {
                    item.onClick()
                    onDismissRequest()
                }
            )
        }
    }
}

private data class ActionPickerItem(
    val text: Int,
    val icon: Int,
    val onClick: () -> Unit
)