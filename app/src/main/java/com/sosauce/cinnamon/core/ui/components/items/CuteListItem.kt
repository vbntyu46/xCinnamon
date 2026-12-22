package com.sosauce.cinnamon.core.ui.components.items

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.core.ui.miuix.miuixGroupedShape
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.nekobites.animations.bouncySpec
import com.sosauce.nekobites.helpers.rememberInteractionSource
import com.sosauce.nekobites.utils.groupedShape

/**
 * List row:
 * - Material 3 Expressive: upstream bouncy press scale (`0.95f` via `bouncySpec()`) and rounded item.
 * - ZeroUI: full-width HyperOS list row with Miuix press highlight (no bounce/scale).
 */
@Composable
fun CuteListItem(
    modifier: Modifier = Modifier,
    shape: Shape = if (isMaterial()) RoundedCornerShape(24.dp) else RectangleShape,
    backgroundColor: Color = Color.Transparent,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)? = null,
    leadingContent: @Composable () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = rememberInteractionSource()

    if (isMaterial()) {
        val isPressed by interactionSource.collectIsPressedAsState()
        val cardScale by animateFloatAsState(
            targetValue = if (isPressed) 0.95f else 1f,
            animationSpec = bouncySpec()
        )

        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = cardScale
                    scaleY = cardScale
                }
                .padding(horizontal = 5.dp, vertical = 1.dp)
                .clip(shape)
                .background(backgroundColor)
                .combinedClickable(
                    enabled = onClick != null || onLongClick != null,
                    onClick = { onClick?.invoke() },
                    onLongClick = onLongClick,
                    interactionSource = interactionSource
                )
        ) {
            Row(
                modifier = Modifier.padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leadingContent()
                Column(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .weight(1f)
                ) { content() }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) { trailingContent?.invoke() }
            }
        }
        return
    }

    Box(
        modifier = modifier
            .then(if (shape != RectangleShape) Modifier.padding(horizontal = 12.dp) else Modifier)
            .clip(shape)
            .background(backgroundColor)
            .combinedClickable(
                enabled = onClick != null || onLongClick != null,
                onClick = { onClick?.invoke() },
                onLongClick = onLongClick,
                interactionSource = interactionSource,
                indication = LocalIndication.current
            )
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingContent()
            Column(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .weight(1f)
            ) { content() }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) { trailingContent?.invoke() }
        }
    }
}

object CuteListItemDefaults {
    @Composable
    fun getItemShape(
        index: Int,
        count: Int
    ): Shape {
        return if (isMaterial()) {
            groupedShape(isFirst = index == 0, isLast = index == count - 1)
        } else {
            miuixGroupedShape(isFirst = index == 0, isLast = index == count - 1)
        }
    }
}
