package com.sosauce.cinnamon.core.ui.style

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Unread counter of a conversation row.
 *
 * Material 3 keeps the M3 [Badge]; ZeroUI draws the HyperOS equivalent: a small round primary
 * bubble with the count in it. The raw M3 badge used here before painted Material chrome (its
 * container, its typography and its min-size tokens) while the style was ZeroUI.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyledUnreadBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    if (isMaterial()) {
        Badge(
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = modifier.defaultMinSize(25.dp, 25.dp)
        ) {
            Text(text = text)
        }
        return
    }
    val colors = styleColors()
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
            .background(colors.primary, CircleShape)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = colors.onPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
