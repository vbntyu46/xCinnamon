@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.core.ui.components.searchbars

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.barsContentTransform
import com.sosauce.cinnamon.core.ui.components.MainTabsNavigationBar
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.ui.glass.GlassSearchCapsule
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidIconButton
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.utils.SharedTransitionKeys
import com.sosauce.cinnamon.core.utils.selfAlignHorizontally
import com.sosauce.nekobites.animations.AnimatedFab
import top.yukonga.miuix.kmp.theme.MiuixTheme

val MainTabs: List<Screen> = listOf(Screen.Conversations, Screen.Contacts, Screen.Calls, Screen.Dialer())

/**
 * Primary action of a main tab, shown above the search bar.
 */
data class GlassFab(
    @DrawableRes val icon: Int,
    val contentDescription: String? = null,
    val visible: Boolean = true,
    val onClick: () -> Unit
)

/**
 * Bottom chrome of the main tabs:
 * - Material 3 Expressive: upstream floating [CuteSearchbar2] with morphing [ScreenSelection]
 *   pill navbar, [SortingDropdownMenu], and NekoBites [AnimatedFab].
 * - ZeroUI: floating glass [GlassSearchCapsule], liquid [MainTabsNavigationBar], and glass FAB.
 */
@Composable
fun MainSearchbar(
    textFieldState: TextFieldState,
    isInSelectionMode: Boolean,
    selectedBar: @Composable () -> Unit,
    onNavigate: (Screen) -> Unit,
    fab: GlassFab? = null,
    sortingMenu: (@Composable () -> Unit)? = null,
    sharedTransitionScope: SharedTransitionScope? = null
) {
    val material = isMaterial()
    val navAnimatedScope = if (material && sharedTransitionScope != null) {
        LocalNavAnimatedContentScope.current
    } else null

    AnimatedContent(
        targetState = isInSelectionMode,
        transitionSpec = { barsContentTransform },
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxWidth()
    ) { inSelectionMode ->
        if (inSelectionMode) {
            selectedBar()
        } else if (material) {
            val barModifier = if (sharedTransitionScope != null && navAnimatedScope != null) {
                with(sharedTransitionScope) {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState(SharedTransitionKeys.MAIN_SEARCHBAR),
                        animatedVisibilityScope = navAnimatedScope
                    )
                }
            } else Modifier

            val fabRowModifier = if (sharedTransitionScope != null && navAnimatedScope != null) {
                with(sharedTransitionScope) {
                    Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState(SharedTransitionKeys.MAIN_SEARCHBAR_FAB),
                        animatedVisibilityScope = navAnimatedScope
                    )
                }
            } else Modifier

            CuteSearchbar2(
                modifier = Modifier.selfAlignHorizontally(),
                barModifier = barModifier,
                fabRowModifier = fabRowModifier,
                textFieldState = textFieldState,
                sortingMenu = sortingMenu,
                fab = fab?.let { action ->
                    {
                        AnimatedVisibility(
                            visible = action.visible,
                            enter = slideInVertically { it },
                            exit = slideOutVertically { it }
                        ) {
                            AnimatedFab(
                                onClick = action.onClick,
                                icon = action.icon
                            )
                        }
                    }
                },
                onNavigate = onNavigate
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                if (fab != null) {
                    AnimatedVisibility(
                        visible = fab.visible,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut(),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        LiquidIconButton(
                            onClick = fab.onClick,
                            size = 60.dp,
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 20.dp, top = 4.dp, bottom = 6.dp)
                        ) {
                            GlassIcon(
                                icon = fab.icon,
                                contentDescription = fab.contentDescription,
                                tint = MiuixTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
                GlassSearchCapsule(textFieldState = textFieldState)
                MainTabsNavigationBar(onNavigate = onNavigate)
            }
        }
    }
}
