package com.sosauce.cinnamon.core.ui.components.items

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.core.ui.miuix.miuixGroupedShape
import com.sosauce.nekobites.helpers.rememberInteractionSource

/**
 * HyperOS list row: full width, 16dp side padding, Miuix press highlight (no bounce/scale).
 */
@Composable
fun CuteListItem(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    backgroundColor: Color = Color.Transparent,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)? = null,
    leadingContent: @Composable () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {

    val interactionSource = rememberInteractionSource()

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
    /** Rows of the same group share one HyperOS card: only the outer corners are rounded. */
    @Composable
    fun getItemShape(
        index: Int,
        count: Int
    ): Shape {
        return miuixGroupedShape(isFirst = index == 0, isLast = index == count - 1)
    }
}
