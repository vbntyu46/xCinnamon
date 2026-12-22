@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components.searchbars

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.glass.GlassSearchCapsule
import com.sosauce.cinnamon.core.ui.style.isMaterial

/**
 * Optional FAB row + floating search bar:
 * - Material 3 Expressive: upstream floating [Surface] + pill [TextField].
 * - ZeroUI: floating [GlassSearchCapsule].
 */
@Composable
fun SimpleSearchbar(
    modifier: Modifier = Modifier,
    textFieldState: TextFieldState = rememberTextFieldState(),
    navigationButton: @Composable (() -> Unit)? = null,
    fab: @Composable (() -> Unit)? = null,
    @DrawableRes leadingIcon: Int? = null,
    @StringRes placeholder: Int = R.string.search_here
) {
    if (isMaterial()) {
        Column(
            modifier = modifier
                .navigationBarsPadding()
                .fillMaxWidth(0.85f)
                .imePadding()
        ) {
            if (navigationButton != null || fab != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    navigationButton?.invoke()
                    Spacer(Modifier.weight(1f))
                    fab?.invoke()
                }
            }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = 6.dp
            ) {
                TextField(
                    state = textFieldState,
                    modifier = Modifier
                        .padding(6.dp)
                        .fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    leadingIcon = leadingIcon?.let {
                        {
                            Icon(
                                painter = painterResource(it),
                                contentDescription = null
                            )
                        }
                    },
                    placeholder = {
                        Text(
                            text = stringResource(placeholder),
                            maxLines = 1
                        )
                    },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    shape = FloatingToolbarDefaults.ContainerShape
                )
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (navigationButton != null || fab != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navigationButton?.invoke()
                Spacer(Modifier.weight(1f))
                fab?.invoke()
            }
        }
        GlassSearchCapsule(
            textFieldState = textFieldState,
            placeholder = stringResource(placeholder),
            leadingIcon = leadingIcon ?: R.drawable.search,
            outsidePadding = PaddingValues(start = 24.dp, end = 24.dp, top = 6.dp, bottom = 10.dp)
        )
    }
}
