package com.sosauce.cinnamon.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import com.sosauce.cinnamon.core.ui.style.StyledCheckbox

/** Duration shared with the other selection animations of the app. */
private const val SELECTION_MILLIS = 220

@Composable
fun SelectionCheckbox(
    visible: Boolean,
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(tween(SELECTION_MILLIS)) + fadeIn(tween(SELECTION_MILLIS / 2)),
        exit = scaleOut(tween(SELECTION_MILLIS)) + fadeOut(tween(SELECTION_MILLIS / 2)),
        modifier = modifier
    ) {
        // the style's own checkbox: Miuix under ZeroUI, Material's tri-state one under Material 3
        StyledCheckbox(
            state = if (checked) ToggleableState.On else ToggleableState.Off,
            onClick = {}
        )
    }
}
