package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppThemeMode(val label: String, val description: String) {
    DARK_PREMIUM(
        label = "Dark Premium Minimalist",
        description = "Tema gelap khas AM GENERATOR (#101014)"
    ),
    AMOLED_DEEP(
        label = "Deep Obsidian",
        description = "Kontras gelap lebih pekat untuk layar OLED"
    ),
    SYSTEM(
        label = "Ikuti Sistem",
        description = "Mengikuti preferensi tampilan perangkat"
    );

    companion object {
        fun fromRaw(raw: String?): AppThemeMode =
            entries.firstOrNull { it.name == raw } ?: DARK_PREMIUM
    }
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "am_generator_settings"
)

class SettingsPreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")

    val themeMode: Flow<AppThemeMode> = context.settingsDataStore.data.map { prefs ->
        AppThemeMode.fromRaw(prefs[themeKey])
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[themeKey] = mode.name
        }
    }
}
