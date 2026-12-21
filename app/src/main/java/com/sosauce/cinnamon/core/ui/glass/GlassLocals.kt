package com.sosauce.cinnamon.core.ui.glass

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Backdrop of the whole app window (recorded by [GlassRoot]).
 * Used by dialogs and sheets, which are hosted outside of that recording.
 */
val LocalOverlayBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * True when the composition is inside [GlassRoot] (= a Miuix Scaffold popup host exists).
 * GlassDialog / GlassBottomSheet need it, otherwise we fall back to a plain window dialog.
 */
val LocalGlassRootAvailable = staticCompositionLocalOf { false }

@Composable
fun isGlassDark(): Boolean = MiuixTheme.colorScheme.background.luminance() < 0.5f

/**
 * App drawable icon tinted for glass surfaces.
 */
@Composable
fun GlassIcon(
    @DrawableRes icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MiuixTheme.colorScheme.onBackground
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}
