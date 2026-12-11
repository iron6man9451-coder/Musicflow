package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AudioQuality
import com.example.model.EqualizerPreset
import com.example.model.UserPreferences
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "musicflow_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_CUSTOM_BANDS = stringPreferencesKey("eq_custom_bands")
        val LISTENER_NAME = stringPreferencesKey("listener_name")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
            ThemeMode.entries.firstOrNull { it.name == raw }
        } ?: ThemeMode.DARK

        val accentPalette = prefs[Keys.ACCENT_PALETTE]?.let { raw ->
            AccentPalette.entries.firstOrNull { it.name == raw }
        } ?: AccentPalette.CHAMPAGNE_GOLD

        val audioQuality = prefs[Keys.AUDIO_QUALITY]?.let { raw ->
            AudioQuality.entries.firstOrNull { it.name == raw }
        } ?: AudioQuality.HIGH

        val eqPreset = prefs[Keys.EQ_PRESET]?.let { raw ->
            EqualizerPreset.entries.firstOrNull { it.name == raw }
        } ?: EqualizerPreset.FLAT

        val customBands = prefs[Keys.EQ_CUSTOM_BANDS]
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.size == 5 }
            ?: listOf(0, 0, 0, 0, 0)

        UserPreferences(
            themeMode = themeMode,
            accentPalette = accentPalette,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            audioQuality = audioQuality,
            dataSaverMode = prefs[Keys.DATA_SAVER] ?: false,
            equalizerEnabled = prefs[Keys.EQ_ENABLED] ?: false,
            equalizerPreset = eqPreset,
            customBandLevelsMb = customBands,
            listenerName = prefs[Keys.LISTENER_NAME] ?: "MusicFlow Listener"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.dataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAudioQuality(quality: AudioQuality) {
        context.dataStore.edit { it[Keys.AUDIO_QUALITY] = quality.name }
    }

    suspend fun setDataSaverMode(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.DATA_SAVER] = enabled
            if (enabled) {
                it[Keys.AUDIO_QUALITY] = AudioQuality.DATA_SAVER.name
            }
        }
    }

    suspend fun setEqualizerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EQ_ENABLED] = enabled }
    }

    suspend fun setEqualizerPreset(preset: EqualizerPreset) {
        context.dataStore.edit {
            it[Keys.EQ_PRESET] = preset.name
            it[Keys.EQ_CUSTOM_BANDS] = preset.bandLevelsMb.joinToString(",")
        }
    }

    suspend fun setCustomEqualizerBands(bandsMb: List<Int>) {
        context.dataStore.edit {
            it[Keys.EQ_CUSTOM_BANDS] = bandsMb.joinToString(",")
        }
    }

    suspend fun setListenerName(name: String) {
        context.dataStore.edit { it[Keys.LISTENER_NAME] = name.trim().ifEmpty { "MusicFlow Listener" } }
    }
}
