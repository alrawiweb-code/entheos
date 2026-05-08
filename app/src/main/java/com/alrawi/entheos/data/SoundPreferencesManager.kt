package com.alrawi.entheos.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.soundPrefs: DataStore<Preferences> by preferencesDataStore(
    name = "sound_preferences"
)

/**
 * Persists user sound preferences across sessions via DataStore.
 *
 * Stores the selected ambient sound, timer ending sound,
 * and ambient volume so they are remembered between app launches.
 */
@Singleton
class SoundPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_AMBIENT_ENABLED = booleanPreferencesKey("ambient_enabled")
        private val KEY_AMBIENT = stringPreferencesKey("selected_ambient")
        private val KEY_TIMER_SOUND = stringPreferencesKey("selected_timer_sound")
        private val KEY_AMBIENT_VOLUME = floatPreferencesKey("ambient_volume")
        private val KEY_CHIME_CONFIG = stringPreferencesKey("chime_config")
        private val KEY_CHIME_VOLUME = floatPreferencesKey("chime_volume")
    }

    /** Emits the persisted [AudioConfig] fields as they change. */
    val soundPreferences: Flow<SoundPrefs> = context.soundPrefs.data.map { prefs ->
        SoundPrefs(
            ambientEnabled = prefs[KEY_AMBIENT_ENABLED] ?: true,
            ambient = AmbientSound.fromId(prefs[KEY_AMBIENT] ?: AmbientSound.GENTLE_RAIN.id),
            timerSound = TimerSound.fromId(prefs[KEY_TIMER_SOUND] ?: TimerSound.TIBETAN_BOWL_STRIKE.id),
            ambientVolume = prefs[KEY_AMBIENT_VOLUME] ?: 0.7f,
            chimeConfig = try {
                ChimeConfig.valueOf(prefs[KEY_CHIME_CONFIG] ?: ChimeConfig.OFF.name)
            } catch (e: IllegalArgumentException) {
                ChimeConfig.OFF
            },
            chimeVolume = prefs[KEY_CHIME_VOLUME] ?: 0.8f
        )
    }

    suspend fun saveAmbientEnabled(enabled: Boolean) {
        context.soundPrefs.edit { it[KEY_AMBIENT_ENABLED] = enabled }
    }

    suspend fun saveAmbient(ambient: AmbientSound) {
        context.soundPrefs.edit { it[KEY_AMBIENT] = ambient.id }
    }

    suspend fun saveTimerSound(timerSound: TimerSound) {
        context.soundPrefs.edit { it[KEY_TIMER_SOUND] = timerSound.id }
    }

    suspend fun saveAmbientVolume(volume: Float) {
        context.soundPrefs.edit { it[KEY_AMBIENT_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun saveChimeConfig(config: ChimeConfig) {
        context.soundPrefs.edit { it[KEY_CHIME_CONFIG] = config.name }
    }

    suspend fun saveChimeVolume(volume: Float) {
        context.soundPrefs.edit { it[KEY_CHIME_VOLUME] = volume.coerceIn(0f, 1f) }
    }
}

/**
 * Snapshot of persisted sound preferences.
 */
data class SoundPrefs(
    val ambientEnabled: Boolean = true,
    val ambient: AmbientSound = AmbientSound.GENTLE_RAIN,
    val timerSound: TimerSound = TimerSound.TIBETAN_BOWL_STRIKE,
    val ambientVolume: Float = 0.7f,
    val chimeConfig: ChimeConfig = ChimeConfig.OFF,
    val chimeVolume: Float = 0.8f,
)
