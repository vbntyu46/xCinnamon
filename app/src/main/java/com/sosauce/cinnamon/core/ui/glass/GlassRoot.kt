package com.sosauce.cinnamon.core.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.sosauce.cinnamon.core.ui.style.isMaterial
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold

/**
 * Root of the app UI (wrap MainActivity content with it, inside CinnamonTheme).
 *
 * - The outer Miuix Scaffold owns the popup host used by GlassDialog / GlassBottomSheet
 *   (they render with renderInRootScaffold = true),
 * - everything inside, including the page bars, is recorded into [LocalOverlayBackdrop],
 *   so dialogs and sheets blur the real screen while their scrim stays outside the recording.
 */
@Stable
class GlassRootState {
    /** Number of glass dialogs / sheets currently on screen (incl. their exit animation). */
    var activeOverlays by mutableIntStateOf(0)
}

val LocalGlassRootState = staticCompositionLocalOf<GlassRootState?> { null }

@Composable
fun GlassRoot(content: @Composable () -> Unit) {
    val rootBackdrop = rememberLayerBackdrop()
    val rootState = remember { GlassRootState() }
    val background = MaterialTheme.colorScheme.background
    // Recording the whole window every frame is expensive: only do it while a dialog / sheet
    // actually samples it. Pages keep their own (always-on) recording for bars.
    val recordRoot = rootState.activeOverlays > 0

    if (isMaterial()) {
        // Material 3: no glass overlays, dialogs and sheets are regular Material windows.
        CompositionLocalProvider(
            LocalOverlayBackdrop provides null,
            LocalGlassRootAvailable provides false,
            LocalGlassRootState provides rootState
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background)
            ) {
                content()
            }
        }
        return
    }

    MiuixScaffold(
        containerColor = background,
        // Do not consume insets: every screen handles its own system bars.
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        CompositionLocalProvider(
            LocalOverlayBackdrop provides rootBackdrop,
            LocalGlassRootAvailable provides true,
            LocalGlassRootState provides rootState
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (recordRoot) Modifier.layerBackdrop(rootBackdrop) else Modifier)
                    .background(background)
            ) {
                content()
            }
        }
    }
}

/**
 * `CinnamonTheme { GlassRoot { content } }` in one call.
 * Use it in every Activity's setContent instead of `CinnamonTheme { ... }`.
 */
@Composable
fun CinnamonGlassApp(content: @Composable () -> Unit) {
    com.sosauce.cinnamon.core.ui.CinnamonTheme {
        GlassRoot(content = content)
    }
}
