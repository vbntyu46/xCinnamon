package com.sosauce.cinnamon.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.datastore.rememberAppTheme
import com.sosauce.cinnamon.core.datastore.rememberCustomSeedColor
import com.sosauce.cinnamon.core.datastore.rememberIncomingCallFullscreen
import com.sosauce.cinnamon.core.datastore.rememberNavbarIndicatorStrength
import com.sosauce.cinnamon.core.datastore.rememberPaletteStyle
import com.sosauce.cinnamon.core.datastore.rememberSwipeToRespond
import com.sosauce.cinnamon.core.datastore.rememberUseSystemFont
import com.sosauce.cinnamon.core.ui.anyDarkColorScheme
import com.sosauce.cinnamon.core.ui.anyLightColorScheme
import com.sosauce.cinnamon.core.ui.components.buttons.WavySlider
import com.sosauce.cinnamon.core.utils.CutePaletteStyle
import com.sosauce.cinnamon.core.utils.CuteTheme
import com.sosauce.cinnamon.settings.components.PaletteTile
import com.sosauce.cinnamon.core.ui.miuix.IconButton
import com.sosauce.cinnamon.core.ui.miuix.SelectableTile
import com.sosauce.cinnamon.core.ui.miuix.SettingsGroup
import com.sosauce.cinnamon.core.ui.miuix.SettingsItem
import com.sosauce.cinnamon.core.ui.miuix.SettingsRow
import com.sosauce.cinnamon.core.ui.miuix.SettingsPicker
import com.sosauce.cinnamon.core.ui.miuix.SettingsSwitch
import com.sosauce.cinnamon.core.ui.miuix.AlertDialog
import com.sosauce.cinnamon.core.ui.miuix.TextButton
import com.sosauce.cinnamon.core.ui.style.LocalUiStyle
import com.sosauce.cinnamon.core.ui.style.UiStyle
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.restartUi
import com.sosauce.cinnamon.core.ui.style.saveUiStyle
import com.sosauce.nekobites.components.ColorPickerDialog
import kotlinx.coroutines.launch
import com.sosauce.cinnamon.core.ui.style.styleColors
import kotlin.math.roundToInt
@Composable
fun SettingsLookAndFeel(onNavigateToGlobalChatTheme: () -> Unit) {

    var theme by rememberAppTheme()
    var useSystemFont by rememberUseSystemFont()
    var paletteStyle by rememberPaletteStyle()
    var customSeedColorArgb by rememberCustomSeedColor()
    var showColorPicker by remember { mutableStateOf(false) }
    var navbarStrength by rememberNavbarIndicatorStrength()
    var incomingFullscreen by rememberIncomingCallFullscreen()
    var swipeToRespond by rememberSwipeToRespond()
    val isSystemDark = isSystemInDarkTheme()
    val anyDark = anyDarkColorScheme()
    val anyLight = anyLightColorScheme()

    val themes = listOf(
        ThemeOption(
            value = CuteTheme.SYSTEM,
            label = R.string.system,
            icon = R.drawable.system_theme,
            background = if (isSystemDark) anyDark.surfaceContainerHighest else anyLight.surfaceContainerHighest,
            iconColor = if (isSystemDark) anyDark.onSurface else anyLight.onSurface
        ),
        ThemeOption(
            value = CuteTheme.DARK,
            label = R.string.dark,
            icon = R.drawable.dark_mode,
            background = anyDark.surfaceContainerHighest,
            iconColor = anyDark.onSurface
        ),
        ThemeOption(
            value = CuteTheme.LIGHT,
            label = R.string.light,
            icon = R.drawable.light_mode,
            background = anyLight.surfaceContainerHighest,
            iconColor = anyLight.onSurface
        ),
        ThemeOption(
            value = CuteTheme.AMOLED,
            label = R.string.amoled,
            icon = R.drawable.amoled,
            background = Color.Black,
            iconColor = Color.White
        )
    )

    val palettes = listOf(
        CutePaletteStyle.TONAL_SPOT,
        CutePaletteStyle.EXPRESSIVE,
        CutePaletteStyle.VIBRANT,
        CutePaletteStyle.FIDELITY,
        CutePaletteStyle.NEUTRAL,
        CutePaletteStyle.MONOCHROME,
        CutePaletteStyle.FRUIT_SALAD
    )

    var pendingUiStyle by remember { mutableStateOf<UiStyle?>(null) }
    pendingUiStyle?.let { target ->
        InterfaceStyleSwitchDialog(
            target = target,
            onDismissRequest = { pendingUiStyle = null }
        )
    }

    if (showColorPicker) {
        ColorPickerDialog(
            onDismissRequest = { showColorPicker = false },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.colorize),
                    contentDescription = null
                )
            },
            title = { Text(stringResource(R.string.monet_accent_color)) },
            dismissButton = {
                TextButton(onClick = { showColorPicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            confirmButton = { newColor ->
                TextButton(
                    onClick = {
                        customSeedColorArgb = newColor.toArgb()
                        showColorPicker = false
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        )
    }

    SettingsGroup(title = stringResource(R.string.appearance)) {
        InterfaceStylePicker(onPick = { pendingUiStyle = it })
        if (!isMaterial()) {
            var sliderValue by remember(navbarStrength) { mutableFloatStateOf(navbarStrength) }
            SettingsItem {
                SettingsRow(
                    title = stringResource(R.string.navbar_slider_effect),
                    description = stringResource(R.string.navbar_slider_effect_desc)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = styleColors().primaryContainer,
                        contentColor = styleColors().onPrimaryContainer
                    ) {
                        Text(
                            text = "${(sliderValue * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                WavySlider(
                    value = sliderValue,
                    valueRange = 0f..2f,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = { navbarStrength = sliderValue },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )
            }
        }
        SettingsPicker(title = stringResource(R.string.theme)) {
            items(themes, key = { it.value }, contentType = { "theme" }) { option ->
                SelectableTile(
                    selected = theme == option.value,
                    onClick = { theme = option.value },
                    label = stringResource(option.label),
                    containerColor = option.background
                ) {
                    Icon(
                        painter = painterResource(option.icon),
                        contentDescription = null,
                        tint = option.iconColor
                    )
                }
            }
        }
        SettingsPicker(title = stringResource(R.string.palette)) {
            items(palettes, key = { it }, contentType = { "palette" }) { palette ->
                PaletteTile(
                    paletteStyle = palette,
                    selected = palette == paletteStyle,
                    onClick = { paletteStyle = palette }
                )
            }
        }
        SettingsItem(onClick = { showColorPicker = true }) {
            val activeColor = if (customSeedColorArgb != 0) Color(customSeedColorArgb) else styleColors().primary
            val description = if (customSeedColorArgb != 0) {
                String.format("#%06X", customSeedColorArgb and 0xFFFFFF)
            } else {
                stringResource(R.string.monet_accent_color_system)
            }
            SettingsRow(
                title = stringResource(R.string.monet_accent_color),
                description = description,
                icon = R.drawable.colorize
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (customSeedColorArgb != 0) {
                        IconButton(onClick = { customSeedColorArgb = 0 }) {
                            Icon(
                                painter = painterResource(R.drawable.restart_alt),
                                contentDescription = stringResource(R.string.monet_accent_color_reset),
                                tint = styleColors().onSurfaceVariant
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(activeColor, CircleShape)
                            .border(1.5.dp, styleColors().outline, CircleShape)
                    )
                }
            }
        }
        SettingsPicker(title = stringResource(R.string.font)) {
            item {
                FontTile(
                    selected = !useSystemFont,
                    onClick = { useSystemFont = false },
                    icon = R.drawable.match_case,
                    label = R.string.default_text
                )
            }
            item {
                FontTile(
                    selected = useSystemFont,
                    onClick = { useSystemFont = true },
                    icon = R.drawable.system_font,
                    label = R.string.system_font_option
                )
            }
        }
        SettingsItem(onClick = onNavigateToGlobalChatTheme) {
            SettingsRow(
                title = stringResource(R.string.global_chat_theme),
                description = stringResource(R.string.global_chat_theme_desc),
                icon = R.drawable.palette
            )
        }
    }

    SettingsGroup(title = stringResource(R.string.calls)) {
        SettingsSwitch(
            title = stringResource(R.string.incoming_call_fullscreen),
            description = stringResource(R.string.incoming_call_fullscreen_desc),
            checked = incomingFullscreen,
            onCheckedChange = { incomingFullscreen = !incomingFullscreen }
        )
        SettingsSwitch(
            title = stringResource(R.string.swipe_to_respond),
            checked = swipeToRespond,
            onCheckedChange = { swipeToRespond = !swipeToRespond }
        )
    }
}

/**
 * ZeroUI / Material 3 switch. Confirming saves the choice and recreates the Activity:
 * the whole interface is rebuilt with the other component family (full UI reset).
 */
@Composable
private fun InterfaceStylePicker(onPick: (UiStyle) -> Unit) {
    val current = LocalUiStyle.current
    SettingsPicker(
        title = stringResource(R.string.ui_style),
        description = stringResource(R.string.ui_style_desc)
    ) {
        items(UiStyle.entries, key = { it.key }) { style ->
            SelectableTile(
                selected = current == style,
                onClick = { if (style != current) onPick(style) },
                label = stringResource(style.label),
                width = 96.dp
            ) {
                UiStylePreview(style)
            }
        }
    }
}

@Composable
private fun InterfaceStyleSwitchDialog(
    target: UiStyle,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            Icon(
                painter = painterResource(R.drawable.palette_filled),
                contentDescription = null
            )
        },
        title = { Text(stringResource(R.string.ui_style_switch_title)) },
        text = {
            Text(stringResource(R.string.ui_style_switch_desc, stringResource(target.label)))
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    scope.launch {
                        // persisted first, the recreated Activity reads it before its first frame
                        context.saveUiStyle(target)
                        activity?.restartUi()
                    }
                }
            ) {
                Text(stringResource(R.string.ui_style_apply))
            }
        }
    )
}

/** Tiny mock of each style's bottom chrome, drawn inside the selectable tile. */
@Composable
private fun UiStylePreview(style: UiStyle) {
    val onSurface = styleColors().onSurface
    val primary = styleColors().primary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        when (style) {
            UiStyle.ZeroUI -> {
                // floating glass search capsule + glass tab capsule with a lens indicator
                Box(
                    Modifier
                        .size(width = 56.dp, height = 10.dp)
                        .background(onSurface.copy(alpha = 0.16f), CircleShape)
                )
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .size(width = 56.dp, height = 16.dp)
                        .background(onSurface.copy(alpha = 0.16f), CircleShape)
                ) {
                    Box(
                        Modifier
                            .padding(start = 3.dp)
                            .size(width = 18.dp, height = 10.dp)
                            .background(primary.copy(alpha = 0.55f), CircleShape)
                    )
                }
            }

            UiStyle.Material3 -> {
                // floating expressive search bar + morphing pill tab strip
                Box(
                    Modifier
                        .size(width = 56.dp, height = 10.dp)
                        .background(onSurface.copy(alpha = 0.16f), CircleShape)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.size(width = 58.dp, height = 14.dp)
                ) {
                    Box(
                        Modifier
                            .size(width = 22.dp, height = 10.dp)
                            .background(primary.copy(alpha = 0.65f), CircleShape)
                    )
                    Box(
                        Modifier
                            .size(width = 10.dp, height = 10.dp)
                            .background(onSurface.copy(alpha = 0.22f), RoundedCornerShape(4.dp))
                    )
                    Box(
                        Modifier
                            .size(width = 10.dp, height = 10.dp)
                            .background(onSurface.copy(alpha = 0.22f), RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun FontTile(
    selected: Boolean,
    onClick: () -> Unit,
    @DrawableRes icon: Int,
    @StringRes label: Int
) {
    SelectableTile(
        selected = selected,
        onClick = onClick,
        label = stringResource(label)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = styleColors().onSurface,
            modifier = Modifier.size(26.dp)
        )
    }
}

private data class ThemeOption(
    val value: String,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    val background: Color,
    val iconColor: Color
)
