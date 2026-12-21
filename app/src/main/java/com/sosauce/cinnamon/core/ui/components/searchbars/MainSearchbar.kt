package com.sosauce.cinnamon.core.ui.components.searchbars

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.barsContentTransform
import com.sosauce.cinnamon.core.ui.components.MainTabsNavigationBar
import com.sosauce.cinnamon.core.ui.glass.GlassIcon
import com.sosauce.cinnamon.core.ui.glass.GlassSearchCapsule
import com.sosauce.cinnamon.core.ui.glass.liquid.LiquidIconButton
import com.sosauce.cinnamon.core.ui.style.isMaterial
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
 *
 * ```
 *                                              ( + )   <- FAB, above the search bar
 *   ( 🔍  Search here …                      ✕ )        <- search capsule
 *   ( 💬  👥  🕘  ⌨ )                                   <- tab bar
 * ```
 * The FAB used to sit next to the tab bar, where it squeezed / overlapped the bottom navigation;
 * it now has its own row, aligned to the end, so the navigation bar always gets the full width.
 * In selection mode the whole block morphs into the selection toolbar ([selectedBar]).
 */
@Composable
fun MainSearchbar(
    textFieldState: TextFieldState,
    isInSelectionMode: Boolean,
    selectedBar: @Composable () -> Unit,
    onNavigate: (Screen) -> Unit,
    fab: GlassFab? = null
) {
    AnimatedContent(
        targetState = isInSelectionMode,
        transitionSpec = { barsContentTransform },
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxWidth()
    ) { inSelectionMode ->
        if (inSelectionMode) {
            selectedBar()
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
                        MainFab(
                            fab = fab,
                            modifier = Modifier.padding(end = 20.dp, top = 4.dp, bottom = 6.dp)
                        )
                    }
                }
                GlassSearchCapsule(textFieldState = textFieldState)
                MainTabsNavigationBar(onNavigate = onNavigate)
            }
        }
    }
}

@Composable
private fun MainFab(
    fab: GlassFab,
    modifier: Modifier = Modifier
) {
    if (isMaterial()) {
        FloatingActionButton(
            onClick = fab.onClick,
            modifier = modifier
        ) {
            Icon(
                painter = painterResource(fab.icon),
                contentDescription = fab.contentDescription
            )
        }
    } else {
        LiquidIconButton(
            onClick = fab.onClick,
            size = 60.dp,
            tint = MiuixTheme.colorScheme.primary,
            modifier = modifier
        ) {
            GlassIcon(
                icon = fab.icon,
                contentDescription = fab.contentDescription,
                tint = MiuixTheme.colorScheme.onPrimary
            )
        }
    }
}
