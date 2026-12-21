package com.sosauce.cinnamon.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.style.styleColors

/**
 * Red circle with a minus inside: the marker of a blocked number, laid over the avatar of blocked
 * entries in the call log and in the contact list.
 *
 * [ringColor] draws a thin halo around it so it stays readable on top of a contact photo.
 */
@Composable
fun BlockedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    ringColor: Color = styleColors().surface,
    contentDescription: String? = stringResource(R.string.blocked_number)
) {
    val colors = styleColors()

    Box(
        modifier = modifier
            .size(size)
            .background(ringColor, CircleShape)
            .padding(1.5.dp)
            .background(colors.error, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.minus),
            contentDescription = contentDescription,
            tint = colors.onError,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}
