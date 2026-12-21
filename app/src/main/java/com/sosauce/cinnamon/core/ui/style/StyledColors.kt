@file:Suppress("unused")

package com.sosauce.cinnamon.core.ui.style

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * The color roles a screen needs, resolved for the active style.
 *
 * Under Material 3 they come from the Material scheme, under ZeroUI from the Miuix (HyperOS) one,
 * whose names differ (`onSurfaceVariantSummary` instead of `onSurfaceVariant`…). Take this instead of
 * `MaterialTheme.colorScheme`: the Miuix widgets of [core.ui.miuix] honour the colors they are
 * handed, so passing an M3 color to one of them paints M3 chrome while the style is ZeroUI.
 */
@Stable
class StyleColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    /**
     * Miuix exposes no plain tertiary role (only its container), so under ZeroUI the accent tier
     * falls back to the secondary one.
     */
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurfaceVariant: Color,
    val outline: Color
)

@Composable
@ReadOnlyComposable
fun styleColors(): StyleColors {
    if (isMaterial()) {
        val c = MaterialTheme.colorScheme
        return StyleColors(
            primary = c.primary,
            onPrimary = c.onPrimary,
            primaryContainer = c.primaryContainer,
            onPrimaryContainer = c.onPrimaryContainer,
            secondary = c.secondary,
            onSecondary = c.onSecondary,
            secondaryContainer = c.secondaryContainer,
            onSecondaryContainer = c.onSecondaryContainer,
            tertiary = c.tertiary,
            onTertiary = c.onTertiary,
            tertiaryContainer = c.tertiaryContainer,
            onTertiaryContainer = c.onTertiaryContainer,
            error = c.error,
            onError = c.onError,
            errorContainer = c.errorContainer,
            onErrorContainer = c.onErrorContainer,
            background = c.background,
            onBackground = c.onBackground,
            surface = c.surface,
            onSurface = c.onSurface,
            surfaceContainer = c.surfaceContainer,
            surfaceContainerHigh = c.surfaceContainerHigh,
            surfaceContainerHighest = c.surfaceContainerHighest,
            onSurfaceVariant = c.onSurfaceVariant,
            outline = c.outline
        )
    }
    val c = MiuixTheme.colorScheme
    return StyleColors(
        primary = c.primary,
        onPrimary = c.onPrimary,
        primaryContainer = c.primaryContainer,
        onPrimaryContainer = c.onPrimaryContainer,
        secondary = c.secondary,
        onSecondary = c.onSecondary,
        secondaryContainer = c.secondaryContainer,
        onSecondaryContainer = c.onSecondaryContainer,
        tertiary = c.secondary,
        onTertiary = c.onSecondary,
        tertiaryContainer = c.tertiaryContainer,
        onTertiaryContainer = c.onTertiaryContainer,
        error = c.error,
        onError = c.onError,
        errorContainer = c.errorContainer,
        onErrorContainer = c.onErrorContainer,
        background = c.background,
        onBackground = c.onBackground,
        surface = c.surface,
        onSurface = c.onSurface,
        surfaceContainer = c.surfaceContainer,
        surfaceContainerHigh = c.surfaceContainerHigh,
        surfaceContainerHighest = c.surfaceContainerHighest,
        onSurfaceVariant = c.onSurfaceVariantSummary,
        outline = c.outline
    )
}

/** The destructive role of the active style, for the few places that only need one color. */
@Composable
@ReadOnlyComposable
fun styleError(): Color = styleColors().error
