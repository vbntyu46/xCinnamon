package com.sosauce.cinnamon.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sosauce.cinnamon.BuildConfig
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.SettingsScreens
import com.sosauce.cinnamon.app.navigation.navigateBack
import com.sosauce.cinnamon.core.ui.components.AppIcon
import com.sosauce.cinnamon.core.ui.miuix.MiuixPage
import com.sosauce.cinnamon.core.ui.miuix.SettingsCardGroup
import com.sosauce.cinnamon.core.ui.navBackTransition
import com.sosauce.cinnamon.core.ui.navForwardTransition
import com.sosauce.cinnamon.core.utils.GITHUB_RELEASES
import com.sosauce.cinnamon.settings.components.SettingsNavigation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.sosauce.cinnamon.core.ui.miuix.SettingsClickable
import com.sosauce.cinnamon.core.ui.style.isMaterial
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Settings host. Every destination is a HyperOS page (Miuix Scaffold + collapsing large title).
 */
@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    onNavigateToGlobalChatTheme: () -> Unit
) {
    val backStack = rememberNavBackStack(SettingsScreens.Settings)
    val goBack: () -> Unit = {
        if (backStack.size == 1) onNavigateUp() else backStack.navigateBack()
    }

    NavDisplay(
        backStack = backStack,
        onBack = goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        transitionSpec = { navForwardTransition() },
        predictivePopTransitionSpec = { navBackTransition() },
        popTransitionSpec = { navBackTransition() },
        entryProvider = entryProvider {
            entry<SettingsScreens.Settings> {
                SettingsHome(
                    backStack = backStack,
                    onNavigateUp = goBack
                )
            }
            entry<SettingsScreens.Messages> {
                SettingsSubPage(stringResource(R.string.messages), goBack) { SettingsMessages() }
            }
            entry<SettingsScreens.Navigation> {
                SettingsSubPage(stringResource(R.string.navigation), goBack) { SettingsNavigation() }
            }
            entry<SettingsScreens.Contacts> {
                SettingsSubPage(stringResource(R.string.contacts), goBack) {
                    SettingsContacts(onNavigateToBlocked = { backStack.add(SettingsScreens.Blocked) })
                }
            }
            entry<SettingsScreens.Blocked> {
                SettingsSubPage(stringResource(R.string.blocked_contacts_numbers), goBack) { SettingsBlocked() }
            }
            entry<SettingsScreens.Phone> {
                SettingsSubPage(stringResource(R.string.phone), goBack) { SettingsPhone() }
            }
            entry<SettingsScreens.LookAndFeel> {
                SettingsSubPage(stringResource(R.string.look_and_feel), goBack) {
                    SettingsLookAndFeel(onNavigateToGlobalChatTheme)
                }
            }
            entry<SettingsScreens.Behavior> {
                SettingsSubPage(stringResource(R.string.navigation), goBack) { SettingsBehavior() }
            }
            entry<SettingsScreens.Permissions> {
                SettingsSubPage(stringResource(R.string.default_apps), goBack) { SettingsPermissions() }
            }
            entry<SettingsScreens.Backup> {
                SettingsSubPage(stringResource(R.string.backup_and_restore), goBack) { SettingsBackup() }
            }
            entry<SettingsScreens.Privacy> {
                SettingsSubPage(stringResource(R.string.privacy_security), goBack) { SettingsPrivacy() }
            }
        }
    )
}

@Composable
private fun SettingsSubPage(
    title: String,
    onNavigateUp: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    MiuixPage(
        title = title,
        onNavigateUp = onNavigateUp
    ) {
        Spacer(Modifier.height(4.dp))
        content()
    }
}

private data class SettingsHomeEntry(
    @param:DrawableRes val icon: Int,
    val name: String,
    val description: String,
    val onClick: () -> Unit
)

@Composable
private fun SettingsHome(
    backStack: NavBackStack<NavKey>,
    onNavigateUp: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val colors = MiuixTheme.colorScheme
    val material = isMaterial()

    val appearance = listOf(
        SettingsHomeEntry(
            icon = R.drawable.palette,
            name = stringResource(R.string.look_and_feel),
            description = stringResource(R.string.look_and_feel_desc),
            onClick = { backStack.add(SettingsScreens.LookAndFeel) }
        ),
        SettingsHomeEntry(
            icon = R.drawable.navigation,
            name = stringResource(R.string.navigation),
            description = stringResource(R.string.navigation_desc),
            onClick = { backStack.add(SettingsScreens.Navigation) }
        )
    )
    val features = listOf(
        SettingsHomeEntry(
            icon = R.drawable.message_rounded,
            name = stringResource(R.string.messages),
            description = stringResource(R.string.messages_settings_desc),
            onClick = { backStack.add(SettingsScreens.Messages) }
        ),
        SettingsHomeEntry(
            icon = R.drawable.contacts,
            name = stringResource(R.string.contacts),
            description = stringResource(R.string.contacts_settings_desc),
            onClick = { backStack.add(SettingsScreens.Contacts) }
        ),
        SettingsHomeEntry(
            icon = R.drawable.phone,
            name = stringResource(R.string.phone),
            description = stringResource(R.string.phone_settings_desc),
            onClick = { backStack.add(SettingsScreens.Phone) }
        )
    )
    val system = listOf(
        SettingsHomeEntry(
            icon = R.drawable.security,
            name = stringResource(R.string.privacy_security),
            description = stringResource(R.string.privacy_security_desc),
            onClick = { backStack.add(SettingsScreens.Privacy) }
        ),
        SettingsHomeEntry(
            icon = R.drawable.backup,
            name = stringResource(R.string.backup_and_restore),
            description = stringResource(R.string.backup_desc),
            onClick = { backStack.add(SettingsScreens.Backup) }
        )
    )

    MiuixPage(
        title = stringResource(R.string.settings),
        onNavigateUp = onNavigateUp
    ) {
        // About header, HyperOS "My device" like card
        SettingsCardGroup(modifier = Modifier.padding(top = 4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                AppIcon(size = 96.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Cinnamon",
                        style = if (material) MaterialTheme.typography.headlineSmall
                        else MiuixTheme.textStyles.title3,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                    Text(
                        text = "${stringResource(R.string.version)} ${BuildConfig.VERSION_NAME}",
                        style = if (material) MaterialTheme.typography.bodyMedium
                        else MiuixTheme.textStyles.body2,
                        color = colors.onSurfaceVariantSummary
                    )
                }
                Spacer(Modifier.width(16.dp))
            }
            SettingsClickable(
                title = "GitHub",
                description = stringResource(R.string.about),
                icon = R.drawable.github,
                onClick = { uriHandler.openUri(GITHUB_RELEASES) }
            )
        }

        SettingsCardGroup {
            SettingsClickable(
                title = stringResource(R.string.default_apps),
                description = stringResource(R.string.permissions_desc),
                icon = R.drawable.check,
                iconTint = colors.primary,
                onClick = { backStack.add(SettingsScreens.Permissions) }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            listOf(appearance, features, system).forEach { group ->
                SettingsCardGroup {
                    group.forEach { entry ->
                        SettingsClickable(
                            title = entry.name,
                            description = entry.description,
                            icon = entry.icon,
                            onClick = entry.onClick
                        )
                    }
                }
            }
        }
    }
}
