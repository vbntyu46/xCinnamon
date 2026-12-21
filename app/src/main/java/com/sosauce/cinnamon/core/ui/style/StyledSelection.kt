@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.style

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R

/** Duration of the selection badge appearing / disappearing, close to the HyperOS one. */
private const val SELECTION_MILLIS = 220

/**
 * Leading slot of a selectable row: the row's own content, replaced by a check badge while the row
 * is selected.
 *
 * ZeroUI draws the HyperOS round badge (primary fill, white check); Material 3 keeps the expressive
 * many-sided cookie shape. Replaces the `AnimatedSelectedIcon` of the nekobites library, which was
 * Material 3 only and painted M3 tokens on top of the Miuix chrome.
 */
@Composable
fun StyledSelectedIcon(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    content: @Composable () -> Unit
) {
    AnimatedContent(
        targetState = isSelected,
        transitionSpec = {
            (scaleIn(tween(SELECTION_MILLIS, easing = androidx.compose.animation.core.LinearEasing)) +
                    fadeIn(tween(SELECTION_MILLIS / 2)))
                .togetherWith(
                    scaleOut(tween(SELECTION_MILLIS)) + fadeOut(tween(SELECTION_MILLIS / 2))
                ) using SizeTransform(clip = false)
        },
        modifier = modifier.padding(start = 10.dp),
        label = "selectedIcon"
    ) { selected ->
        if (!selected) {
            content()
            return@AnimatedContent
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(selectionBadgeShape())
                .background(styleColors().primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = null,
                tint = styleColors().onPrimary,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

/** Circle in HyperOS, the expressive 9-sided cookie in Material 3. */
@Composable
private fun selectionBadgeShape(): Shape =
    if (isMaterial()) MaterialShapes.Cookie9Sided.toShape() else CircleShape
