@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components.pin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.glass.GlassPressableCard
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidButton
import com.sosauce.cinnamon.core.ui.glass.liquid.LocalLiquidBackdrop
import com.sosauce.cinnamon.core.ui.glass.liquid.blockStrayTouches
import com.sosauce.cinnamon.core.ui.glass.liquid.liquidGlass
import com.sosauce.cinnamon.core.ui.glass.liquid.liquidSurfaceTint
import com.sosauce.cinnamon.core.ui.miuix.Button
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.styleColors
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun CutePinDots(
    length: Int,
    maxLength: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.animateContentSize()
    ) {
        repeat(maxLength) { index ->
            AnimatedVisibility(
                visible = index < length,
                enter = scaleIn(),
                exit = scaleOut()
            ) {
                Box(
                    Modifier
                        .size(18.dp)
                        .background(
                            styleColors().primary,
                            if (isMaterial()) MaterialShapes.Cookie4Sided.toShape() else CircleShape
                        )
                )
            }
        }
    }
}

/**
 * Numeric keypad used to type a PIN: digits, delete and confirm.
 * - Material 3 Expressive: upstream M3E tonal buttons.
 * - ZeroUI: floating liquid glass panel with [GlassPressableCard] keys matching `GlassDialpad`.
 */
@Composable
fun CutePinPad(
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    canDelete: Boolean = true,
    canConfirm: Boolean = true
) {
    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9')
    )

    if (isMaterial()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
        ) {
            rows.fastForEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    row.fastForEach { digit ->
                        MaterialPinKey(
                            onClick = { onDigit(digit) },
                            enabled = enabled
                        ) {
                            Text(
                                text = digit.toString(),
                                style = MaterialTheme.typography.headlineSmallEmphasized
                            )
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MaterialPinKey(
                    onClick = onDelete,
                    enabled = enabled && canDelete
                ) {
                    Icon(
                        painter = painterResource(R.drawable.backspace),
                        contentDescription = stringResource(R.string.delete_digit)
                    )
                }
                MaterialPinKey(
                    onClick = { onDigit('0') },
                    enabled = enabled
                ) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.headlineSmallEmphasized
                    )
                }
                MaterialPinKey(
                    onClick = onConfirm,
                    enabled = enabled && canConfirm,
                    isPrimary = true
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check),
                        contentDescription = stringResource(R.string.confirm)
                    )
                }
            }
        }
        return
    }

    // ZeroUI: matches DialerScreen's GlassDialpad panel + GlassPressableCard keys
    val backdrop = LocalLiquidBackdrop.current
    val panelShape = RoundedCornerShape(32.dp)
    val panelTint = liquidSurfaceTint()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .widthIn(max = 400.dp)
            .fillMaxWidth()
            .liquidGlass(
                backdrop = backdrop,
                shape = { panelShape },
                fallbackColor = MiuixTheme.colorScheme.surfaceContainer,
                tint = panelTint,
                blurRadius = 16.dp,
                refractionHeight = 20.dp,
                refractionAmount = 28.dp
            )
            .clip(panelShape)
            .blockStrayTouches()
            .padding(12.dp)
    ) {
        rows.fastForEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.fastForEach { digit ->
                    GlassPinKey(
                        onClick = { onDigit(digit) },
                        enabled = enabled
                    ) {
                        Text(
                            text = digit.toString(),
                            style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            GlassPinKey(
                onClick = onDelete,
                enabled = enabled && canDelete
            ) {
                Icon(
                    painter = painterResource(R.drawable.backspace),
                    contentDescription = stringResource(R.string.delete_digit)
                )
            }
            GlassPinKey(
                onClick = { onDigit('0') },
                enabled = enabled
            ) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
            val confirmEnabled = enabled && canConfirm
            LiquidButton(
                onClick = onConfirm,
                enabled = confirmEnabled,
                tint = if (confirmEnabled) MiuixTheme.colorScheme.primary else Color.Unspecified,
                minHeight = 60.dp,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.check),
                    contentDescription = stringResource(R.string.confirm),
                    tint = if (confirmEnabled) {
                        MiuixTheme.colorScheme.onPrimary
                    } else {
                        MiuixTheme.colorScheme.onSurfaceContainerVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun RowScope.MaterialPinKey(
    onClick: () -> Unit,
    enabled: Boolean,
    isPrimary: Boolean = false,
    content: @Composable () -> Unit
) {
    val containerColor = if (isPrimary) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shapes = ButtonDefaults.shapes(),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColorFor(containerColor)
        ),
        contentPadding = ButtonDefaults.ContentPadding,
        modifier = Modifier
            .weight(1f)
            .height(64.dp)
    ) {
        content()
    }
}

@Composable
private fun RowScope.GlassPinKey(
    onClick: () -> Unit,
    enabled: Boolean,
    content: @Composable () -> Unit
) {
    GlassPressableCard(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .weight(1f)
            .height(60.dp),
        cornerRadius = 22.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) {
                    MiuixTheme.colorScheme.onSurfaceContainer
                } else {
                    MiuixTheme.colorScheme.onSurfaceContainerVariant
                }
            ) {
                content()
            }
        }
    }
}
