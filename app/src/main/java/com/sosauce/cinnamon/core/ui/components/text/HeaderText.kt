package com.sosauce.cinnamon.core.ui.components.text

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.core.ui.style.styleColors

@Composable
fun HeaderText(
    text: String
) {
    Text(
        text = text,
        color = styleColors().primary,
        modifier = Modifier.padding(horizontal = 34.dp, vertical = 8.dp)
    )
}