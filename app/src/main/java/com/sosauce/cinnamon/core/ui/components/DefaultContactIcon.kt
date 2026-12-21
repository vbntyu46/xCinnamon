@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.shape.CircleShape
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.style.styleColors

/** Pop the blocked marker in/out with a slight overshoot, HyperOS-style. */
private val blockedBadgeEnter = tween<Float>(260, easing = EaseOutBack)
private val blockedBadgeExit = tween<Float>(160, easing = FastOutSlowInEasing)


@Composable
fun DefaultContactIcon(
    modifier: Modifier = Modifier,
    firstLetter: Char?,
    size: Dp = 50.dp,
    color: Color = styleColors().primaryContainer,
    contactPfp: Uri? = null,
    shape: Shape = CircleShape,
    @DrawableRes icon: Int = R.drawable.person_filled,
    /**
     * Draws the blocked marker (red circle with a minus) over the avatar
     */
    isBlocked: Boolean = false
) {

    Box(
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    color = color,
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (firstLetter?.isLetter() == true) {
                Text(
                    text = firstLetter.uppercase(),
                    style = MaterialTheme.typography.titleLargeEmphasized.copy(
                        color = contentColorFor(color),
                        fontSize = (size / 2).value.sp
                    )
                )
            } else {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = contentColorFor(color),
                    modifier = Modifier.size(size / 2)
                )
            }
            AsyncImage(
                model = contactPfp,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
                contentScale = ContentScale.Crop
            )
        }

        // the marker grows in and shrinks away, so blocking or unblocking a number reads as an
        // action on the row instead of a colour that silently swapped
        AnimatedVisibility(
            visible = isBlocked,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = scaleIn(blockedBadgeEnter, initialScale = 0.3f) + fadeIn(blockedBadgeEnter),
            exit = scaleOut(blockedBadgeExit, targetScale = 0.3f) + fadeOut(tween(90))
        ) {
            BlockedBadge(
                size = (size * 0.44f).coerceAtMost(22.dp),
                ringColor = color
            )
        }
    }


}
