package com.sosauce.cinnamon.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.core.ui.miuix.ProvideMiuixContentColor
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.styleColors

/** Grouped card section: Material 3 Expressive [Card] or HyperOS grouped card. */
@Composable
fun CategoryCard(
    topDp: Dp,
    bottomDp: Dp,
    colors: CardColors = CardDefaults.cardColors(styleColors().surfaceContainer),
    content: @Composable (ColumnScope.() -> Unit)
) {
    if (isMaterial()) {
        Card(
            colors = colors,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            shape = RoundedCornerShape(
                topStart = topDp,
                topEnd = topDp,
                bottomStart = bottomDp,
                bottomEnd = bottomDp
            ),
            content = content
        )
        return
    }

    val shape = RoundedCornerShape(
        topStart = topDp.coerceAtMost(16.dp),
        topEnd = topDp.coerceAtMost(16.dp),
        bottomStart = bottomDp.coerceAtMost(16.dp),
        bottomEnd = bottomDp.coerceAtMost(16.dp)
    )
    ProvideMiuixContentColor(colors.contentColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(shape)
                .background(colors.containerColor),
            content = content
        )
    }
}
