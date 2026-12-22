@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.incall.presentation.components

import androidx.compose.material3.IconButtonDefaults
import com.sosauce.cinnamon.core.ui.miuix.FilledIconButton
import android.telecom.CallAudioState
import androidx.compose.ui.text.style.TextOverflow
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import com.sosauce.cinnamon.core.ui.miuix.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.utils.selfAlignHorizontally
import androidx.compose.ui.tooling.preview.Preview
import com.sosauce.cinnamon.core.ui.CinnamonTheme
import com.sosauce.cinnamon.features.incall.AudioRoute
import com.sosauce.cinnamon.features.incall.presentation.CallAction
import com.sosauce.cinnamon.features.incall.presentation.CallUiState
import com.sosauce.cinnamon.features.incall.presentation.CallingState
import com.sosauce.cinnamon.features.incall.presentation.OtherCall
import com.sosauce.cinnamon.features.incall.presentation.DialerPaneContent
import com.sosauce.nekobites.animations.bouncySpec
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.styleColors

@Composable
fun CallBottomBar(
    onCallAction: (CallAction) -> Unit,
    scratchpad: TextFieldState,
    callUiState: CallingState,
    addCallOpen: Boolean,
    onAddCallOpenChange: (Boolean) -> Unit
) {

    val interactionSources = List(4) { remember { MutableInteractionSource() } }
    var paneContent by remember { mutableStateOf(DialerPaneContent.NOTHING) }

    val isEnded = callUiState.callState == CallUiState.ENDED
    val isHolding = callUiState.isHolding
    val isMuted = callUiState.isMuted
    val haptics = LocalHapticFeedback.current

    val actions = listOf(
        CallAction(
            onClick = { onCallAction(CallAction.ToggleMute(!isMuted)) },
            isActive = isMuted,
            icon = if (isMuted) R.drawable.mic_off else R.drawable.mic_off,
            label = if (isMuted) R.string.unmute else R.string.mute
        ),
        CallAction(
            onClick = {
                val routes = callUiState.availableAudioRoutes
                if (routes.size == 2) {
                    routes.firstOrNull { it.type != callUiState.currentAudioRoute.type }
                        ?.let { onCallAction(CallAction.SwitchAudioTarget(it)) }
                } else {
                    paneContent = if (paneContent == DialerPaneContent.AUDIO_SWITCHER) {
                        DialerPaneContent.NOTHING
                    } else DialerPaneContent.AUDIO_SWITCHER
                }
            },
            isActive = callUiState.currentAudioRoute.type != CallAudioState.ROUTE_EARPIECE || paneContent == DialerPaneContent.AUDIO_SWITCHER,
            icon = callUiState.currentAudioRoute.type.routeToIcon(true ),
            label = R.string.audio
        ),
        CallAction(
            onClick = { onCallAction(CallAction.ToggleHold) },
            isActive = isHolding,
            icon = R.drawable.pause_filled,
            label = R.string.hold
        ),
        CallAction(
            onClick = {
                paneContent = if (paneContent != DialerPaneContent.DIALPAD) {
                    DialerPaneContent.DIALPAD
                } else {
                    DialerPaneContent.NOTHING
                }
            },
            isActive = paneContent == DialerPaneContent.DIALPAD,
            icon = R.drawable.dialpad,
            label = R.string.dialpad
        )

    )




    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .imePadding()
            .selfAlignHorizontally()
            .fillMaxWidth(0.95f)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = !isEnded,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            ToggleButton(
                checked = paneContent == DialerPaneContent.SCRATCHPAD,
                onCheckedChange = {
                    paneContent = if (paneContent != DialerPaneContent.SCRATCHPAD) {
                        DialerPaneContent.SCRATCHPAD
                    } else {
                        DialerPaneContent.NOTHING
                    }
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.draw),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.SmallIconSize)
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(
                    text = stringResource(R.string.notes),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
        }
        AnimatedContent(
            targetState = if (isEnded) DialerPaneContent.NOTHING else paneContent,
            transitionSpec = {
                (slideInVertically(bouncySpec()) { it / 2 } + fadeIn() + scaleIn(
                    bouncySpec(),
                    initialScale = 0.96f
                )) togetherWith
                        (slideOutVertically(bouncySpec()) { it / 2 } + fadeOut() + scaleOut(
                            bouncySpec(),
                            targetScale = 0.96f
                        ))
            }
        ) { target ->
            when (target) {
                DialerPaneContent.NOTHING -> Unit
                DialerPaneContent.DIALPAD, DialerPaneContent.AUDIO_SWITCHER, DialerPaneContent.SCRATCHPAD -> {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = styleColors().surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(Modifier.padding(12.dp)) {
                            when (target) {
                                DialerPaneContent.DIALPAD -> Dialpad(
                                    onSendTone = { onCallAction(CallAction.StartTone(it)) },
                                )

                                DialerPaneContent.AUDIO_SWITCHER -> AudioSwitcher(
                                    onCallAction = onCallAction,
                                    routes = callUiState.availableAudioRoutes,
                                    currentRoute = callUiState.currentAudioRoute,
                                    onDismiss = { paneContent = DialerPaneContent.NOTHING }
                                )

                                DialerPaneContent.SCRATCHPAD -> Scratchpad(scratchpad)
                            }
                        }
                    }
                }
            }
        }
        val material = isMaterial()
        Surface(
            shape = RoundedCornerShape(if (material) 32.dp else 28.dp),
            color = styleColors().surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(if (material) 10.dp else 14.dp),
                modifier = Modifier.padding(
                    vertical = if (material) 10.dp else 18.dp,
                    horizontal = if (material) 10.dp else 8.dp
                )
            ) {
                AnimatedVisibility(
                    visible = !isEnded && (callUiState.canAddCall || callUiState.canSwapCalls || callUiState.canMergeConference)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (callUiState.canAddCall) {
                            ToggleButton(
                                checked = addCallOpen,
                                onCheckedChange = onAddCallOpenChange,
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = styleColors().surfaceContainerHighest,
                                    contentColor = styleColors().onSurface,
                                    checkedContainerColor = styleColors().primary,
                                    checkedContentColor = styleColors().onPrimary
                                ),
                                contentPadding = ButtonDefaults.ContentPadding,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.add_call),
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.MediumIconSize)
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(
                                    text = stringResource(R.string.add_call),
                                    style = MaterialTheme.typography.labelLargeEmphasized
                                )
                            }
                        }
                        if (callUiState.canSwapCalls) {
                            Button(
                                onClick = { onCallAction(CallAction.SwapCalls) },
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = styleColors().surfaceContainerHighest,
                                    contentColor = styleColors().onSurface
                                ),
                                contentPadding = ButtonDefaults.ContentPadding,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.swap_calls),
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.MediumIconSize)
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(
                                    text = stringResource(R.string.swap),
                                    style = MaterialTheme.typography.labelLargeEmphasized
                                )
                            }
                        }
                        if (callUiState.canMergeConference) {
                            Button(
                                onClick = { onCallAction(CallAction.MergeCalls) },
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = styleColors().surfaceContainerHighest,
                                    contentColor = styleColors().onSurface
                                ),
                                contentPadding = ButtonDefaults.ContentPadding,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.merge),
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.MediumIconSize)
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(
                                    text = stringResource(R.string.merge),
                                    style = MaterialTheme.typography.labelLargeEmphasized
                                )
                            }
                        }
                    }
                }

                if (isMaterial()) {
                    ButtonGroup(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        overflowIndicator = {}
                    ) {
                        actions.fastForEachIndexed { index, action ->
                            customItem(
                                buttonGroupContent = {
                                    ToggleButton(
                                        checked = action.isActive,
                                        onCheckedChange = { checked ->
                                            haptics.performHapticFeedback(
                                                if (checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
                                            )
                                            action.onClick()
                                        },
                                        enabled = !isEnded && action.enabled,
                                        interactionSource = interactionSources[index],
                                        shapes = when (index) {
                                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                            actions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                        },
                                        colors = ToggleButtonDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            checkedContainerColor = MaterialTheme.colorScheme.primary,
                                            checkedContentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        contentPadding = PaddingValues(4.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(76.dp)
                                            .animateWidth(interactionSources[index])
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            AnimatedContent(
                                                targetState = action.icon,
                                                transitionSpec = {
                                                    slideInVertically { it } + fadeIn() togetherWith
                                                            slideOutVertically { it } + fadeOut()
                                                }
                                            ) {
                                                Icon(
                                                    painter = painterResource(it),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    }
                                },
                                menuContent = {}
                            )
                        }
                    }

                    androidx.compose.material3.Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.Reject)
                            onCallAction(CallAction.HangUp)
                        },
                        enabled = !isEnded,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.hang_up_filled),
                            contentDescription = null,
                            modifier = Modifier.size(ButtonDefaults.MediumIconSize)
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        AnimatedContent(
                            targetState = isEnded,
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { ended ->
                            Text(
                                text = stringResource(if (ended) R.string.call_ended else R.string.hang_up),
                                style = MaterialTheme.typography.titleMediumEmphasized
                            )
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        actions.fastForEachIndexed { index, action ->
                            val miuixColors = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                FilledIconButton(
                                    onClick = { action.onClick() },
                                    enabled = !isEnded && action.enabled,
                                    interactionSource = interactionSources[index],
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = if (action.isActive) miuixColors.primary else miuixColors.secondaryContainer,
                                        contentColor = if (action.isActive) miuixColors.onPrimary else miuixColors.onSurface,
                                        disabledContainerColor = miuixColors.disabledSecondary,
                                        disabledContentColor = miuixColors.disabledOnSecondary
                                    ),
                                    modifier = Modifier.size(60.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(action.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(action.label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = miuixColors.onSurfaceVariantSummary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    FilledIconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.Reject)
                            onCallAction(CallAction.HangUp)
                        },
                        enabled = !isEnded,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = styleColors().error,
                            contentColor = styleColors().onError,
                            disabledContainerColor = styleColors().surfaceContainerHighest,
                            disabledContentColor = styleColors().onSurfaceVariant
                        ),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 6.dp)
                            .size(72.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.hang_up_filled),
                            contentDescription = stringResource(if (isEnded) R.string.call_ended else R.string.hang_up),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class CallAction(
    val onClick: () -> Unit,
    val isActive: Boolean,
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
    val enabled: Boolean = true
)

@Composable
private fun Scratchpad(state: TextFieldState) {
    val focusRequester = remember { FocusRequester() }

    SideEffect { focusRequester.requestFocus() }

    TextField(
        state = state,
        placeholder = {
            Text(
                text = stringResource(R.string.scratchpad_placeholder),
                style = MaterialTheme.typography.bodyLargeEmphasized
            )
        },
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 6),
        textStyle = MaterialTheme.typography.bodyLargeEmphasized,
        shape = RoundedCornerShape(24.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
    )
}

@Preview(showBackground = true)
@Composable
private fun CallBottomBarPreviewMergeableCall() {
    CinnamonTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CallBottomBar(
                onCallAction = {},
                scratchpad = TextFieldState(),
                addCallOpen = false,
                onAddCallOpenChange = {},
                callUiState = CallingState(
                    callState = CallUiState.ONGOING,
                    number = "+1 555 0100",
                    displayName = "Ava Thompson",
                    timeSpentInCall = 127,
                    availableAudioRoutes = listOf(
                        AudioRoute(name = "Earpiece", type = CallAudioState.ROUTE_EARPIECE),
                        AudioRoute(name = "Speaker", type = CallAudioState.ROUTE_SPEAKER)
                    ),
                    currentAudioRoute = AudioRoute(
                        name = "Earpiece",
                        type = CallAudioState.ROUTE_EARPIECE
                    ),
                    otherCall = OtherCall(
                        number = "+1 555 0199",
                        displayName = "Bob Smith",
                        isHolding = true,
                        timeSpentInCall = 45
                    ),
                    canAddCall = false,
                    canSwapCalls = true,
                    canMergeConference = true
                )
            )
        }
    }
}
