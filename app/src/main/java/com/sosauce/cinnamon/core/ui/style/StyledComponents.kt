@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.style

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.clickable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState as rememberM3PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh as MiuixPullToRefresh
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState as rememberMiuixPullToRefreshState
import com.sosauce.cinnamon.core.ui.glass.GlassPressableCard
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import androidx.compose.material3.Card as M3Card
import androidx.compose.material3.LinearProgressIndicator as M3LinearProgressIndicator
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.TextButton as M3TextButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField

/*
 * Small building blocks that exist in both component families. Screens call these instead of a
 * Miuix / Material component directly, so a style switch changes every one of them.
 */

// ---------------------------------------------------------------------------------------------
// Press feedback
// ---------------------------------------------------------------------------------------------

/** Liquid "squish" on press in the ZeroUI style, nothing in Material 3 (it uses ripples). */
@Composable
fun Modifier.stylePress(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true
): Modifier = if (isMaterial()) this else this.glassPress(interactionSource, enabled = enabled)

// ---------------------------------------------------------------------------------------------
// Top bar scroll behavior
// ---------------------------------------------------------------------------------------------

/**
 * Collapsing behavior of the main top bars, backed by the Miuix or the Material implementation.
 * Bind [nestedScrollConnection] on the page list, pass the object to `MainGlassTopBar`.
 */
@Stable
class MainTopBarScrollBehavior internal constructor(
    val miuix: ScrollBehavior?,
    val material: TopAppBarScrollBehavior?
) {
    val nestedScrollConnection: NestedScrollConnection
        get() = material?.nestedScrollConnection
            ?: requireNotNull(miuix).nestedScrollConnection
}

@Composable
fun rememberMainTopBarScrollBehavior(): MainTopBarScrollBehavior =
    if (isMaterial()) {
        MainTopBarScrollBehavior(
            miuix = null,
            material = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        )
    } else {
        MainTopBarScrollBehavior(miuix = MiuixScrollBehavior(), material = null)
    }

// ---------------------------------------------------------------------------------------------
// Cards
// ---------------------------------------------------------------------------------------------

/** Miuix card (ZeroUI) / Material 3 filled card. */
@Composable
fun StyledCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    color: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isMaterial()) {
        val shape = RoundedCornerShape(cornerRadius)
        val colors = CardDefaults.cardColors(
            containerColor = if (color.isSpecified) color else MaterialTheme.colorScheme.surfaceContainer
        )
        if (onClick != null) {
            M3Card(
                onClick = onClick,
                modifier = modifier,
                shape = shape,
                colors = colors,
                content = content
            )
        } else {
            M3Card(
                modifier = modifier,
                shape = shape,
                colors = colors,
                content = content
            )
        }
        return
    }

    when {
        onClick != null -> MiuixCard(
            onClick = onClick,
            pressFeedbackType = PressFeedbackType.Tilt,
            showIndication = true,
            cornerRadius = cornerRadius,
            // a clickable card used to drop its requested colour and fall back to the default
            // surface, so every tile asked to paint itself surfaceContainerHigh / primaryContainer
            // came out the same as the page behind it
            colors = if (color.isSpecified) MiuixCardDefaults.defaultColors(color = color)
                     else MiuixCardDefaults.defaultColors(),
            modifier = modifier,
            content = content
        )

        color.isSpecified -> MiuixCard(
            modifier = modifier,
            cornerRadius = cornerRadius,
            colors = MiuixCardDefaults.defaultColors(color = color),
            content = content
        )

        else -> MiuixCard(
            modifier = modifier,
            cornerRadius = cornerRadius,
            content = content
        )
    }
}

/**
 * Clickable option row of a dialog (SIM, number…): a glass card that sinks and brightens while
 * pressed / a Material 3 tonal surface with a ripple.
 */
@Composable
fun StyledOptionCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable () -> Unit
) {
    if (isMaterial()) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest
        ) {
            Box(Modifier.padding(insideMargin)) { content() }
        }
    } else {
        GlassPressableCard(
            onClick = onClick,
            modifier = modifier,
            cornerRadius = 16.dp
        ) {
            Box(Modifier.padding(insideMargin)) { content() }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Dialog buttons
// ---------------------------------------------------------------------------------------------

enum class DialogButtonKind { Normal, Primary, Destructive }

/** Button of a CinnamonGlassDialog: GlassDialogButton / Material text or filled button. */
@Composable
fun StyledDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: DialogButtonKind = DialogButtonKind.Normal
) {
    if (isMaterial()) {
        when (kind) {
            DialogButtonKind.Primary -> M3Button(
                onClick = onClick,
                modifier = modifier,
                shapes = ButtonDefaults.shapes()
            ) { Text(text) }

            DialogButtonKind.Destructive -> M3TextButton(
                onClick = onClick,
                modifier = modifier,
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) { Text(text) }

            DialogButtonKind.Normal -> M3TextButton(
                onClick = onClick,
                modifier = modifier,
                shapes = ButtonDefaults.shapes()
            ) { Text(text) }
        }
        return
    }

    if (kind == DialogButtonKind.Destructive) {
        GlassDialogButton(
            onClick = onClick,
            modifier = modifier,
            role = GlassDialogButtonRole.Destructive
        ) {
            MiuixText(text = text, style = MiuixTheme.textStyles.button)
        }
    } else {
        GlassDialogButton(
            onClick = onClick,
            modifier = modifier
        ) {
            MiuixText(text = text, style = MiuixTheme.textStyles.button)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Inputs & progress
// ---------------------------------------------------------------------------------------------

/** Linear progress, indeterminate when [progress] is null. */
@Composable
fun StyledLinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null
) {
    if (isMaterial()) {
        if (progress == null) {
            M3LinearProgressIndicator(modifier = modifier)
        } else {
            M3LinearProgressIndicator(progress = { progress }, modifier = modifier)
        }
    } else {
        if (progress == null) {
            MiuixLinearProgressIndicator(modifier = modifier)
        } else {
            MiuixLinearProgressIndicator(progress = progress, modifier = modifier)
        }
    }
}

@Composable
fun StyledCheckbox(
    state: ToggleableState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    if (isMaterial()) {
        TriStateCheckbox(
            state = state,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled
        )
    } else {
        MiuixCheckbox(
            state = state,
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
        )
    }
}

/** Single text field with a text label (backup file names…). */
@Composable
fun StyledLabelTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    inputTransformation: InputTransformation? = null
) {
    if (isMaterial()) {
        com.sosauce.cinnamon.core.ui.miuix.TextField(
            state = state,
            label = { Text(label) },
            lineLimits = lineLimits,
            inputTransformation = inputTransformation,
            enabled = enabled,
            modifier = modifier
        )
    } else {
        MiuixTextField(
            state = state,
            label = label,
            lineLimits = lineLimits,
            inputTransformation = inputTransformation,
            enabled = enabled,
            modifier = modifier
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Sheets & rows
// ---------------------------------------------------------------------------------------------

/** HyperOS WindowBottomSheet / Material ModalBottomSheet. */
@Composable
fun StyledBottomSheet(
    show: Boolean,
    title: String,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isMaterial()) {
        if (!show) return
        ModalBottomSheet(onDismissRequest = onDismissRequest) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )
                content()
            }
        }
    } else {
        WindowBottomSheet(
            show = show,
            title = title,
            onDismissRequest = onDismissRequest
        ) {
            Column { content() }
        }
    }
}

/** Title / summary row with an optional start icon (Miuix BasicComponent / Material ListItem). */
@Composable
fun StyledListRow(
    title: String,
    summary: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    if (isMaterial()) {
        ListItem(
            headlineContent = { Text(title) },
            supportingContent = if (summary != null) {
                { Text(summary) }
            } else null,
            leadingContent = startAction,
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
    } else {
        BasicComponent(
            title = title,
            summary = summary,
            startAction = startAction,
            onClick = onClick
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Pull to refresh
// ---------------------------------------------------------------------------------------------

/**
 * Pull-to-refresh container:
 * - Material 3 Expressive: upstream [PullToRefreshBox] + expressive [PullToRefreshDefaults.LoadingIndicator].
 * - ZeroUI: HyperOS Miuix [MiuixPullToRefresh], which displaces the screen content on pull and
 *   uses a lighter trigger threshold (0.16f).
 */
@Composable
fun StyledPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    scrollBehavior: MainTopBarScrollBehavior? = null,
    content: @Composable () -> Unit
) {
    if (isMaterial()) {
        val state = rememberM3PullToRefreshState()
        PullToRefreshBox(
            modifier = modifier,
            isRefreshing = isRefreshing,
            state = state,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = state,
                    isRefreshing = isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            },
            onRefresh = onRefresh
        ) {
            content()
        }
        return
    }

    val pullToRefreshState = rememberMiuixPullToRefreshState(refreshThreshold = 0.16f)
    val refreshTexts = listOf(
        stringResource(R.string.pull_to_refresh_pull),
        stringResource(R.string.pull_to_refresh_release),
        stringResource(R.string.pull_to_refresh_refreshing),
        stringResource(R.string.pull_to_refresh_complete)
    )
    MiuixPullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        pullToRefreshState = pullToRefreshState,
        contentPadding = contentPadding,
        topAppBarScrollBehavior = scrollBehavior?.miuix,
        refreshTexts = refreshTexts,
        content = content
    )
}
