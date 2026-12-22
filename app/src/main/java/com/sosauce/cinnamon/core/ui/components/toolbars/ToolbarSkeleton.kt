@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components.toolbars

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidCapsule
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.stylePress
import com.sosauce.cinnamon.core.utils.selfAlignHorizontally

/**
 * Shared floating toolbar skeleton:
 * - Material 3 Expressive: upstream [HorizontalFloatingToolbar].
 * - ZeroUI: refracting [LiquidCapsule].
 */
@Composable
fun ToolbarSkeleton(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable (RowScope.() -> Unit)
) {
    if (isMaterial()) {
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = modifier
                .selfAlignHorizontally()
                .fillMaxWidth(0.95f)
                .systemBarsPadding()
                .clip(FloatingToolbarDefaults.ContainerShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(enabled = onClick != null) { onClick?.invoke() },
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                toolbarContainerColor = Color.Transparent
            ),
            content = content
        )
        return
    }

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
                    indication = null
                ) { onClick?.invoke() }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            content = content
        )
    }
}
