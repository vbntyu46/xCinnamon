/*
 * Interface style switch, following the ZeroUI architecture (https://github.com/Xocio/ZeroUI,
 * Copyright 2026 Xocio, Apache License 2.0): one page of code, every shared component
 * dispatches on the active style ("Components dispatch on the active style inside :kit").
 *
 * - UiStyle.ZeroUI    -> Miuix (HyperOS) components + Kyant Liquid Glass (ZeroUI's Miuix style)
 * - UiStyle.Material3 -> plain Material 3 (Expressive) components
 */
package com.sosauce.cinnamon.core.ui.style

import android.app.Activity
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.preferences.core.edit
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.datastore.PreferencesKeys
import com.sosauce.cinnamon.core.datastore.dataStore
import com.sosauce.cinnamon.core.datastore.updateCachedPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** Active component family of the whole app. */
enum class UiStyle(
    /** Stored value, never change it. */
    val key: String,
    @param:StringRes val label: Int
) {
    ZeroUI("zeroui", R.string.ui_style_zeroui),
    Material3("material3", R.string.ui_style_material3);

    companion object {
        val Default = ZeroUI

        fun fromKey(key: String?): UiStyle = entries.firstOrNull { it.key == key } ?: Default
    }
}

/** Style provided by CinnamonTheme. Static: changing it rebuilds the whole tree. */
val LocalUiStyle = staticCompositionLocalOf { UiStyle.Default }

/** True when the Material 3 component family is active (same helper name as ZeroUI). */
@Composable
@ReadOnlyComposable
fun isMaterial(): Boolean = LocalUiStyle.current == UiStyle.Material3

/**
 * Reads the stored style synchronously, so the first frame of an Activity is already drawn with
 * the right components (no flash of the other style).
 */
fun Context.readUiStyleBlocking(): UiStyle = runCatching {
    runBlocking {
        val prefs = dataStore.data.first()
        updateCachedPreferences(prefs)
        UiStyle.fromKey(prefs[PreferencesKeys.UI_STYLE])
    }
}.getOrDefault(UiStyle.Default)

suspend fun Context.saveUiStyle(style: UiStyle) {
    val updated = dataStore.edit { it[PreferencesKeys.UI_STYLE] = style.key }
    updateCachedPreferences(updated)
}

/**
 * Full UI reset: the activity is recreated, every composable (and every remembered state, popup,
 * dialog, backdrop recording…) is rebuilt from scratch with the new component family.
 * ViewModels survive, so lists, drafts and the back stack are kept.
 */
fun Activity.restartUi() {
    recreate()
}
