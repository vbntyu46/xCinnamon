@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.shapes.Capsule
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.datastore.rememberNavbarIndicatorStrength
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidBottomTab
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidBottomTabs
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidCapsule
import com.sosauce.cinnamon.core.ui.glass.liquid.LocalLiquidBackdrop
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.styleColors
import com.sosauce.cinnamon.core.utils.LocalScreen
import com.sosauce.nekobites.helpers.rememberInteractionSource
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class MainTab(
    val screen: Screen,
    @StringRes val name: Int,
    @DrawableRes val unselectedIcon: Int,
    @DrawableRes val selectedIcon: Int
)

private val mainTabs = listOf(
    MainTab(Screen.Conversations, R.string.messages, R.drawable.message_rounded, R.drawable.messages_filled),
    MainTab(Screen.Contacts, R.string.contacts, R.drawable.contacts, R.drawable.contacts_filled),
    MainTab(Screen.Calls, R.string.calls, R.drawable.call_log, R.drawable.call_log_filled),
    MainTab(Screen.Dialer(), R.string.dialer, R.drawable.dialpad, R.drawable.dialpad)
)

/**
 * Floating Liquid Glass tab bar (Kyant backdrop, same look as CZero / ZeroUI):
 * refracting capsule + a liquid lens indicator you can drag between tabs.
 *
 * @param trailingAction independent action next to the capsule (e.g. the page FAB).
 */
@Composable
fun MainTabsNavigationBar(
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val currentScreen = LocalScreen.current
    val haptic = LocalHapticFeedback.current
    val backdrop = LocalLiquidBackdrop.current

    // compared by type, the dialer can be opened with a prefilled number
    val selectedIndex = remember(currentScreen) {
        mainTabs.indexOfFirst { it.screen::class == currentScreen::class }.coerceAtLeast(0)
    }
    val latestScreen by rememberUpdatedState(currentScreen)
    val latestOnNavigate by rememberUpdatedState(onNavigate)
    val navigateTo: (Int) -> Unit = remember {
        { index ->
            val target = mainTabs[index].screen
            if (target::class != latestScreen::class) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                latestOnNavigate(target)
            }
        }
    }

    if (isMaterial()) {
        // Material 3 Expressive floating morphing tab strip
        Column(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            if (trailingAction != null) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    trailingAction()
                }
            }
            ScreenSelection(
                onNavigate = onNavigate,
                dismiss = {}
            )
        }
        return
    }

    if (backdrop == null) {
        // Android < 13: no RuntimeShader, nothing can refract, so the capsule is drawn opaque
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            LiquidCapsule(
                backdrop = null,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                mainTabs.forEachIndexed { index, tab ->
                    MainTabItem(
                        tab = tab,
                        selected = index == selectedIndex,
                        onClick = { navigateTo(index) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            trailingAction?.invoke()
        }
        return
    }

    val navbarIndicatorStrength by rememberNavbarIndicatorStrength()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        LiquidBottomTabs(
            selectedTabIndex = { selectedIndex },
            onTabSelected = navigateTo,
            backdrop = backdrop,
            tabsCount = mainTabs.size,
            activeColor = MiuixTheme.colorScheme.primary,
            indicatorStrength = navbarIndicatorStrength,
            modifier = Modifier.weight(1f)
        ) {
            mainTabs.forEachIndexed { index, tab ->
                LiquidBottomTab(onClick = { navigateTo(index) }) {
                    MainTabContent(tab = tab, selected = index == selectedIndex)
                }
            }
        }
        trailingAction?.invoke()
    }
}

/** Icon and label of a main tab, drawn the same in the liquid and the opaque bar. */
@Composable
private fun MainTabContent(tab: MainTab, selected: Boolean) {
    val colors = styleColors()
    val color = if (selected) colors.primary else colors.onSurface

    Icon(
        painter = painterResource(if (selected) tab.selectedIcon else tab.unselectedIcon),
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(24.dp)
    )
    Text(
        text = stringResource(tab.name),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/** One tab of the opaque fallback bar. */
@Composable
private fun MainTabItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = styleColors()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .clip(Capsule())
            .background(if (selected) colors.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        MainTabContent(tab = tab, selected = selected)
    }
}

/**
 * Material 3 Expressive morphing pill tab strip from upstream Cinnamon:
 * active and pressed tabs expand their weight and morph their corner radius using the expressive
 * spatial motion scheme.
 */
@Composable
fun ScreenSelection(
    onNavigate: (Screen) -> Unit,
    dismiss: () -> Unit
) {
    val currentScreen = LocalScreen.current
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(TextFieldDefaults.MinHeight)
    ) {
        mainTabs.forEach { tab ->
            val selected = currentScreen::class == tab.screen::class
            val interactionSource = rememberInteractionSource()
            val isPressed by interactionSource.collectIsPressedAsState()
            val weight by animateFloatAsState(
                targetValue = when {
                    selected -> 2.2f
                    isPressed -> 1.5f
                    else -> 1f
                },
                animationSpec = motion.fastSpatialSpec()
            )
            val corner by animateDpAsState(
                targetValue = when {
                    isPressed -> 12.dp
                    selected -> 50.dp
                    else -> 18.dp
                },
                animationSpec = motion.fastSpatialSpec()
            )
            val containerColor by animateColorAsState(
                if (selected) colors.primary else colors.surfaceContainerHighest
            )
            val contentColor by animateColorAsState(
                if (selected) colors.onPrimary else colors.onSurfaceVariant
            )

            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    dismiss()
                    if (!selected) {
                        onNavigate(tab.screen)
                    }
                },
                shape = RoundedCornerShape(corner),
                color = containerColor,
                contentColor = contentColor,
                interactionSource = interactionSource,
                modifier = Modifier
                    .weight(weight)
                    .fillMaxHeight()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = stringResource(tab.name)
                    )
                    if (selected) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(tab.name),
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
