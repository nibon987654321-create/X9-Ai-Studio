package x9.phantom.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class AnimationIntensity {
    HIGH,
    BALANCED,
    LOW
}

data class AppSettings(
    val isDarkTheme: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.HIGH,
    val floatingParticlesEnabled: Boolean = true
)

private val Context.x9SettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "x9_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
        val FLOATING_PARTICLES = booleanPreferencesKey("floating_particles")
    }

    val settingsFlow: Flow<AppSettings> = context.x9SettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            val intensityRaw = prefs[Keys.ANIMATION_INTENSITY] ?: AnimationIntensity.HIGH.name
            val intensity = runCatching { AnimationIntensity.valueOf(intensityRaw) }
                .getOrDefault(AnimationIntensity.HIGH)
            AppSettings(
                isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                animationIntensity = intensity,
                floatingParticlesEnabled = prefs[Keys.FLOATING_PARTICLES] ?: true
            )
        }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.x9SettingsDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.x9SettingsDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.x9SettingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setAnimationIntensity(intensity: AnimationIntensity) {
        context.x9SettingsDataStore.edit { it[Keys.ANIMATION_INTENSITY] = intensity.name }
    }

    suspend fun setFloatingParticles(enabled: Boolean) {
        context.x9SettingsDataStore.edit { it[Keys.FLOATING_PARTICLES] = enabled }
    }
}
