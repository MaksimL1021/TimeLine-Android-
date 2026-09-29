package com.pixelplanner.ui.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pixelplanner.ui.theme.ThemeMode

/**
 * Holds the user's theme choice, backed by SharedPreferences so it survives restarts.
 * Local-only; no network or account involved.
 */
class ThemeController(context: Context) {
    private val prefs = context.getSharedPreferences("pixel_planner_settings", Context.MODE_PRIVATE)

    var themeMode: ThemeMode by mutableStateOf(load())
        private set

    private fun load(): ThemeMode =
        runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.AUTO.name)!!) }
            .getOrDefault(ThemeMode.AUTO)

    fun selectTheme(mode: ThemeMode) {
        themeMode = mode
        prefs.edit().putString(KEY_THEME, mode.name).apply()
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
    }
}
