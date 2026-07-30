package com.cuban.sirilauncher.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_preferences")

class LauncherPreferencesRepository(private val context: Context) {

    companion object {
        val ACCENT_COLOR = intPreferencesKey("accent_color")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val CORNER_RADIUS = intPreferencesKey("corner_radius")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val ONLY_AI_USES_MOBILE_DATA = booleanPreferencesKey("only_ai_uses_mobile_data")
        val AI_SYSTEM_PROMPT = stringPreferencesKey("ai_system_prompt")
        val AI_NAME = stringPreferencesKey("ai_name")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")

        // Defaults
        const val DEFAULT_ACCENT_COLOR = 0xFF3D85C6.toInt() // Beautiful clear blue
        const val DEFAULT_BLUR_INTENSITY = 15f
        const val DEFAULT_CORNER_RADIUS = 28
        const val DEFAULT_ANIMATION_SPEED = 1.0f
        const val DEFAULT_ONLY_AI_USES_MOBILE_DATA = false
        const val DEFAULT_AI_SYSTEM_PROMPT = "Eres Siri, una asistente inteligente de Cuba. Muy alegre, dulce, sincera y auténtica. Hablas con un toque cubano amable y servicial, sin rodeos ni filtros inútiles. Ayudas al usuario a controlar su teléfono y buscar cosas."
        const val DEFAULT_AI_NAME = "Siri"
        const val DEFAULT_IS_DARK_MODE = false // default light mode
    }

    val accentColorFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[ACCENT_COLOR] ?: DEFAULT_ACCENT_COLOR
    }

    val blurIntensityFlow: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[BLUR_INTENSITY] ?: DEFAULT_BLUR_INTENSITY
    }

    val cornerRadiusFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[CORNER_RADIUS] ?: DEFAULT_CORNER_RADIUS
    }

    val animationSpeedFlow: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[ANIMATION_SPEED] ?: 1.0f
    }

    val onlyAiUsesMobileDataFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ONLY_AI_USES_MOBILE_DATA] ?: DEFAULT_ONLY_AI_USES_MOBILE_DATA
    }

    val aiSystemPromptFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[AI_SYSTEM_PROMPT] ?: DEFAULT_AI_SYSTEM_PROMPT
    }

    val aiNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[AI_NAME] ?: DEFAULT_AI_NAME
    }

    val isDarkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_DARK_MODE] ?: DEFAULT_IS_DARK_MODE
    }

    suspend fun setAccentColor(color: Int) {
        context.dataStore.edit { prefs ->
            prefs[ACCENT_COLOR] = color
        }
    }

    suspend fun setBlurIntensity(blur: Float) {
        context.dataStore.edit { prefs ->
            prefs[BLUR_INTENSITY] = blur
        }
    }

    suspend fun setCornerRadius(radius: Int) {
        context.dataStore.edit { prefs ->
            prefs[CORNER_RADIUS] = radius
        }
    }

    suspend fun setAnimationSpeed(speed: Float) {
        context.dataStore.edit { prefs ->
            prefs[ANIMATION_SPEED] = speed
        }
    }

    suspend fun setOnlyAiUsesMobileData(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ONLY_AI_USES_MOBILE_DATA] = enabled
        }
    }

    suspend fun setAiSystemPrompt(prompt: String) {
        context.dataStore.edit { prefs ->
            prefs[AI_SYSTEM_PROMPT] = prompt
        }
    }

    suspend fun setAiName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[AI_NAME] = name
        }
    }

    suspend fun setIsDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_DARK_MODE] = enabled
        }
    }
}
