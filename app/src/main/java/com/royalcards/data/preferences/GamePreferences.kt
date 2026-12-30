package com.royalcards.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore by preferencesDataStore(name = "royal_cards_preferences")

data class GameSettings(
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.85f,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val graphicsQuality: String = "BALANCED"
)

class GamePreferences(private val context: Context) {
    private object Keys {
        val music = floatPreferencesKey("music_volume")
        val sfx = floatPreferencesKey("sfx_volume")
        val haptics = booleanPreferencesKey("haptics_enabled")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
        val quality = stringPreferencesKey("graphics_quality")
    }

    val settings: Flow<GameSettings> = context.gameDataStore.data.map { p ->
        GameSettings(
            musicVolume = (p[Keys.music] ?: 0.65f).coerceIn(0f, 1f),
            sfxVolume = (p[Keys.sfx] ?: 0.85f).coerceIn(0f, 1f),
            hapticsEnabled = p[Keys.haptics] ?: true,
            reducedMotion = p[Keys.reducedMotion] ?: false,
            graphicsQuality = p[Keys.quality] ?: "BALANCED"
        )
    }

    suspend fun update(transform: (GameSettings) -> GameSettings) {
        context.gameDataStore.edit { p ->
            val current = GameSettings(
                p[Keys.music] ?: 0.65f, p[Keys.sfx] ?: 0.85f,
                p[Keys.haptics] ?: true, p[Keys.reducedMotion] ?: false,
                p[Keys.quality] ?: "BALANCED"
            )
            val next = transform(current)
            p[Keys.music] = next.musicVolume.coerceIn(0f, 1f)
            p[Keys.sfx] = next.sfxVolume.coerceIn(0f, 1f)
            p[Keys.haptics] = next.hapticsEnabled
            p[Keys.reducedMotion] = next.reducedMotion
            p[Keys.quality] = next.graphicsQuality
        }
    }
}
