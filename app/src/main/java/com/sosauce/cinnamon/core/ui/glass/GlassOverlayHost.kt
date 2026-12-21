package com.sosauce.cinnamon.core.ui.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier

/**
 * GlassPopup / GlassTransformPopup must be placed last in a full-page Box (see Miuix docs).
 * Buttons that open menus live deep inside bars, so they register their popup here and
 * [GlassScaffold] draws every registered overlay on top of the page.
 */
@Stable
class GlassOverlayHostState {
    internal val overlays = mutableStateMapOf<Any, @Composable BoxScope.() -> Unit>()
}

val LocalGlassOverlayHost = compositionLocalOf<GlassOverlayHostState?> { null }

/**
 * Renders [content] in the page-level overlay layer of the nearest [GlassScaffold].
 */
@Composable
fun GlassOverlay(content: @Composable BoxScope.() -> Unit) {
    val host = LocalGlassOverlayHost.current
    if (host == null) {
        Box(Modifier.fillMaxSize()) { content() }
        return
    }
    val overlayKey = remember { Any() }
    val latest = rememberUpdatedState(content)
    DisposableEffect(host, overlayKey) {
        host.overlays[overlayKey] = { latest.value.invoke(this) }
        onDispose { host.overlays.remove(overlayKey) }
    }
}

@Composable
internal fun BoxScope.GlassOverlayLayer(state: GlassOverlayHostState) {
    state.overlays.forEach { (overlayKey, overlay) ->
        key(overlayKey) { overlay() }
    }
}
