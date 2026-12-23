@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.miuix

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.semantics.Role
import com.sosauce.cinnamon.core.ui.style.isMaterial
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.CompositionLocalProvider
import com.kyant.backdrop.backdrops.layerBackdrop as pageLayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop as rememberPageLayerBackdrop
import com.sosauce.cinnamon.core.ui.components.buttons.CuteNavigationButtonSize
import com.sosauce.cinnamon.core.ui.components.buttons.CuteNavigationButtonSurface
import com.sosauce.cinnamon.core.ui.glass.liquid.LocalLiquidBackdrop
import com.sosauce.cinnamon.core.ui.glass.liquid.isLiquidGlassSupported
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.ArrowRight
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/*
 * HyperOS preference building blocks, implemented with Miuix
 * (SmallTitle + Card + SwitchPreference / ArrowPreference / BasicComponent).
 * They replace the former NekoBites Material settings components with the same call shape.
 */

/** Back arrow used in every Miuix top app bar of the app. */
@Composable
fun MiuixBackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(R.drawable.back),
            contentDescription = stringResource(R.string.back),
            tint = MiuixTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * A full HyperOS page: Miuix [Scaffold] + collapsing large title [TopAppBar] + scrollable column.
 *
 * The page content is recorded (Kyant backdrop, Android 13+): the title bar is no longer a solid
 * fill but a blur of the rows scrolling under it, and the back arrow is a floating liquid glass
 * button in the bottom-left corner (where the other screens have theirs), refracting the same
 * recording. Below Android 13 the bar keeps its opaque fill and the button its opaque fallback.
 */
@Composable
fun MiuixPage(
    title: String,
    onNavigateUp: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior = MiuixScrollBehavior(rememberTopAppBarState()),
    content: @Composable ColumnScope.() -> Unit
) {
    if (isMaterial()) {
        MaterialPage(
            title = title,
            onNavigateUp = onNavigateUp,
            modifier = modifier,
            actions = actions,
            content = content
        )
        return
    }
    val background = MiuixTheme.colorScheme.surface
    val pageBackdrop = if (isLiquidGlassSupported()) rememberPageLayerBackdrop() else null

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = background,
            topBar = {
                // Same gradient band ("shadow") as the main tabs: rows fade out under it
                // instead of meeting a hard blurred edge when the title collapses.
                GlassTopAppBar(
                    title = title,
                    scrollBehavior = scrollBehavior,
                    titleBlurRadius = 0.dp,
                    actions = actions
                )
            }
        ) { paddingValues ->
            // Only the content is recorded (with its opaque background), the bar and the back
            // button are drawn outside of it, so the glass never samples itself.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (pageBackdrop != null) Modifier.pageLayerBackdrop(pageBackdrop) else Modifier)
                    .background(background)
            ) {
                PageColumn(
                    topPadding = paddingValues.calculateTopPadding(),
                    hasBackButton = onNavigateUp != null,
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    content = content
                )
            }
        }
        onNavigateUp?.let { navigateUp ->
            CompositionLocalProvider(LocalLiquidBackdrop provides pageBackdrop) {
                PageBackButton(onNavigateUp = navigateUp)
            }
        }
    }
}

/** Material 3 page: large collapsing top app bar + scrollable column, back button bottom-left. */
@Composable
private fun MaterialPage(
    title: String,
    onNavigateUp: (() -> Unit)?,
    modifier: Modifier,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Box(modifier = modifier.fillMaxSize()) {
        androidx.compose.material3.Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                LargeTopAppBar(
                    title = { Text(text = title) },
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            }
        ) { paddingValues ->
            PageColumn(
                topPadding = paddingValues.calculateTopPadding(),
                hasBackButton = onNavigateUp != null,
                content = content
            )
        }
        onNavigateUp?.let { PageBackButton(onNavigateUp = it) }
    }
}

@Composable
private fun PageColumn(
    topPadding: Dp,
    hasBackButton: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = topPadding)
            .navigationBarsPadding()
            // the last row can scroll above the floating back button
            .padding(
                bottom = if (hasBackButton) {
                    CuteNavigationButtonSize + PageBackButtonBottomPadding + 16.dp
                } else 16.dp
            ),
        content = content
    )
}

/** Floating back button of a settings page, bottom-left like on every other screen. */
@Composable
private fun BoxScope.PageBackButton(onNavigateUp: () -> Unit) {
    CuteNavigationButtonSurface(
        onNavigateUp = onNavigateUp,
        modifier = Modifier
            .align(Alignment.BottomStart)
            .navigationBarsPadding()
            .padding(start = 15.dp, bottom = PageBackButtonBottomPadding)
    )
}

private val PageBackButtonBottomPadding = 12.dp

/** Material 3 trailing chevron of clickable rows. */
@Composable
private fun MaterialChevron() {
    Icon(
        painter = painterResource(R.drawable.arrow_right),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp)
    )
}

@Composable
private fun materialListColors() = ListItemDefaults.colors(containerColor = Color.Transparent)

@Composable
fun MiuixPreferenceIcon(
    @DrawableRes icon: Int,
    tint: Color = MiuixTheme.colorScheme.onBackground
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        tint = tint,
        modifier = Modifier
            .padding(end = 8.dp)
            .size(24.dp)
    )
}

@Composable
fun MiuixArrow(modifier: Modifier = Modifier) {
    Image(
        imageVector = MiuixIcons.Basic.ArrowRight,
        contentDescription = null,
        colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurfaceVariantActions),
        modifier = modifier.size(width = 10.dp, height = 16.dp)
    )
}

private fun iconAction(@DrawableRes icon: Int?): (@Composable () -> Unit)? =
    icon?.let { res -> @Composable { MiuixPreferenceIcon(res) } }

private val ArrowEndAction: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
    MiuixArrow(Modifier.padding(end = 16.dp))
}

/** Small grey section title followed by a rounded card containing the preferences. */
@Composable
fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsGroup(
            title = title,
            modifier = modifier,
            content = content
        )
        return
    }
    Column(modifier = modifier.fillMaxWidth()) {
        SmallTitle(text = title)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
            content = content
        )
    }
}

/** Miuix card without a title, for content that doesn't need a section header. */
@Composable
fun SettingsCardGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isMaterial()) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp)
        ) {
            Column(content = content)
        }
        return
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        content = content
    )
}

@Composable
fun SettingsSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String? = null,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsSwitch(
            title = title,
            checked = checked,
            onCheckedChange = onCheckedChange,
            description = description,
            icon = icon,
            enabled = enabled
        )
        return
    }
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        summary = description,
        startAction = iconAction(icon),
        enabled = enabled
    )
}

@Composable
fun SettingsClickable(
    title: String,
    onClick: () -> Unit,
    description: String? = null,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
    iconTint: Color? = null
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsClickable(
            title = title,
            onClick = onClick,
            description = description,
            icon = icon,
            enabled = enabled
        )
        return
    }
    ArrowPreference(
        title = title,
        summary = description,
        startAction = if (icon != null && iconTint != null) {
            { MiuixPreferenceIcon(icon, tint = iconTint) }
        } else iconAction(icon),
        onClick = onClick,
        enabled = enabled
    )
}

/** A free-form clickable row of a settings card. */
@Composable
fun SettingsItem(
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsItem(
            onClick = onClick,
            content = content
        )
        return
    }
    BasicComponent(
        onClick = onClick,
        insideMargin = PaddingValues(0.dp),
        endActions = if (onClick != null) ArrowEndAction else null,
        content = content
    )
}

@Composable
fun SettingsRow(
    title: String,
    description: String? = null,
    @DrawableRes icon: Int? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsRow(
            title = title,
            description = description,
            icon = icon,
            trailing = trailing
        )
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        icon?.let { MiuixPreferenceIcon(it) }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground
            )
            description?.let {
                Text(
                    text = it,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }
        trailing?.let {
            Spacer(Modifier.width(8.dp))
            it()
        }
    }
}

/** Title / summary row followed by an horizontal list of [SelectableTile]s. */
@Composable
fun SettingsPicker(
    title: String,
    description: String? = null,
    content: LazyListScope.() -> Unit
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsPicker(
            title = title,
            description = description,
            tiles = content
        )
        return
    }
    Column(Modifier.fillMaxWidth()) {
        BasicComponent(
            title = title,
            summary = description,
            insideMargin = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/** Selectable tile: NekoBites expressive tile under Material 3, HyperOS rounded tile under ZeroUI. */
@Composable
fun SelectableTile(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    width: Dp = 72.dp,
    containerColor: Color? = null,
    content: @Composable () -> Unit
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SelectableTile(
            selected = selected,
            onClick = onClick,
            label = label,
            width = width,
            containerColor = containerColor ?: MaterialTheme.colorScheme.surfaceContainerHighest,
            content = { content() }
        )
        return
    }
    val colors = MiuixTheme.colorScheme
    val resolvedContainer = containerColor ?: colors.secondaryContainer
    val tileHeight = 64.dp
    val corner by animateDpAsState(
        targetValue = if (selected) tileHeight / 2 else 18.dp,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "selectableTileCorner"
    )
    val ringColor by animateColorAsState(
        targetValue = if (selected) colors.primary else Color.Transparent,
        label = "selectableTileRing"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.onSurfaceVariantSummary,
        label = "selectableTileLabel"
    )
    val tileShape = RoundedCornerShape(corner)
    val ringShape = RoundedCornerShape(corner + 5.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(width)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.5.dp,
                    color = ringColor,
                    shape = ringShape
                )
                .padding(4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tileHeight)
                    .clip(tileShape)
                    .background(resolvedContainer)
                    .clickable(onClick = onClick)
            ) {
                ProvideMiuixContentColor(colors.onSurface) { content() }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SettingsEmptyState(
    @DrawableRes icon: Int,
    text: String
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsEmptyState(
            icon = icon,
            text = text
        )
        return
    }
    BasicComponent(
        title = text,
        titleColor = BasicComponentDefaults.titleColor(
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        ),
        startAction = {
            MiuixPreferenceIcon(icon, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary)
        }
    )
}

@Composable
fun SettingsIconBadge(
    @DrawableRes icon: Int,
    containerColor: Color = MiuixTheme.colorScheme.tertiaryContainer,
    contentColor: Color = MiuixTheme.colorScheme.onTertiaryContainer,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsIconBadge(
            icon = icon,
            containerColor = containerColor,
            contentColor = contentColor,
            shape = shape
        )
        return
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .background(containerColor, shape)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

/** Plain vertical container used by pages that build their own scrolling. */
@Composable
fun SettingsPage(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isMaterial()) {
        com.sosauce.nekobites.components.settings.SettingsPage(
            contentPadding = contentPadding,
            modifier = modifier,
            content = content
        )
        return
    }
    Column(
        modifier = modifier.padding(contentPadding),
        content = content
    )
}
