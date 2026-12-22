package com.sosauce.cinnamon.core.datastore

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@Volatile
private var cachedPreferences: Preferences? = null

internal fun updateCachedPreferences(preferences: Preferences) {
    cachedPreferences = preferences
}

/**
 * @param initialValue fallback used only if DataStore cannot be read synchronously. Once any
 *   snapshot has been read, [rememberPreference] initializes directly from the latest cached
 *   [Preferences] so switches and pickers never animate from [defaultValue] to the saved value
 *   when re-entering a settings screen.
 */
@Composable
fun <T> rememberPreference(
    key: Preferences.Key<T>,
    defaultValue: T,
    initialValue: T = defaultValue,
): MutableState<T> {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val resolvedInitial = remember(key) {
        val prefs = cachedPreferences ?: runCatching {
            runBlocking { context.dataStore.data.first() }
        }.getOrNull()?.also { cachedPreferences = it }
        prefs?.let { it[key] ?: defaultValue } ?: initialValue
    }
    val state by remember(key) {
        context.dataStore.data
            .onEach { cachedPreferences = it }
            .map { it[key] ?: defaultValue }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(resolvedInitial)

    return remember(state) {
        object : MutableState<T> {
            override var value: T
                get() = state
                set(value) {
                    coroutineScope.launch {
                        val updated = context.dataStore.edit {
                            it[key] = value
                        }
                        cachedPreferences = updated
                    }
                }

            override fun component1() = value
            override fun component2(): (T) -> Unit = { value = it }
        }
    }
}


@Composable
fun rememberIsLandscape(): Boolean {
    val config = LocalConfiguration.current

    return remember(config.orientation) {
        config.orientation == Configuration.ORIENTATION_LANDSCAPE
    }
}