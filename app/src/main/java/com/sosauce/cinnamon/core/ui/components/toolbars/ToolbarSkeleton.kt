package com.sosauce.cinnamon.core.ui.components.toolbars

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidCapsule
import com.sosauce.cinnamon.core.utils.selfAlignHorizontally
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.stylePress
import androidx.compose.foundation.LocalIndication

/**
 * This should be used for any toolbar, it already applies padding, width and the
 * Liquid Glass material. Same API as before.
 */
@Composable
fun ToolbarSkeleton(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable (RowScope.() -> Unit)
) {
    val interactionSource = remember { MutableInteractionSource() }

    LiquidCapsule(
        modifier = modifier
            .selfAlignHorizontally()
            .fillMaxWidth(0.95f)
            .systemBarsPadding()
            .padding(vertical = 8.dp)
            .stylePress(interactionSource, enabled = onClick != null),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = onClick != null,
                    interactionSource = interactionSource,
                    indication = if (isMaterial()) LocalIndication.current else null
                ) { onClick?.invoke() }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            content = content
        )
    }
}
