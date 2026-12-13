package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.models.AppColorPalette
import com.example.data.models.FontScaleOption
import com.example.data.models.TasbihSoundOption
import com.example.data.models.ThemeMode
import com.example.data.models.VibrationIntensity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tasbih_settings")

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: AppColorPalette = AppColorPalette.EMERALD,
    val fontScale: FontScaleOption = FontScaleOption.MEDIUM,
    val vibrationEnabled: Boolean = true,
    val vibrationIntensity: VibrationIntensity = VibrationIntensity.MEDIUM,
    val soundEnabled: Boolean = false,
    val soundOption: TasbihSoundOption = TasbihSoundOption.WOOD,
    val dailyGoal: Int = 100,
    val currentTasbihDhikrId: Int = 102,
    val currentTasbihCount: Int = 0,
    val currentTasbihTarget: Int = 33,
    val activeSmartListId: Long = -1L,
    val userName: String = ""
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val VIBRATION_INTENSITY = stringPreferencesKey("vibration_intensity")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_OPTION = stringPreferencesKey("sound_option")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val CURRENT_DHIKR_ID = intPreferencesKey("current_tasbih_dhikr_id")
        val CURRENT_COUNT = intPreferencesKey("current_tasbih_count")
        val CURRENT_TARGET = intPreferencesKey("current_tasbih_target")
        val ACTIVE_SMART_LIST_ID = longPreferencesKey("active_smart_list_id")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.id),
            colorPalette = AppColorPalette.fromId(prefs[Keys.COLOR_PALETTE] ?: AppColorPalette.EMERALD.id),
            fontScale = FontScaleOption.fromId(prefs[Keys.FONT_SCALE] ?: FontScaleOption.MEDIUM.id),
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            vibrationIntensity = VibrationIntensity.fromId(prefs[Keys.VIBRATION_INTENSITY] ?: VibrationIntensity.MEDIUM.id),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            soundOption = TasbihSoundOption.fromId(prefs[Keys.SOUND_OPTION] ?: TasbihSoundOption.WOOD.id),
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 100,
            currentTasbihDhikrId = prefs[Keys.CURRENT_DHIKR_ID] ?: 102,
            currentTasbihCount = prefs[Keys.CURRENT_COUNT] ?: 0,
            currentTasbihTarget = prefs[Keys.CURRENT_TARGET] ?: 33,
            activeSmartListId = prefs[Keys.ACTIVE_SMART_LIST_ID] ?: -1L,
            userName = prefs[Keys.USER_NAME] ?: ""
        )
    }

    suspend fun getSnapshot(): UserSettings = settingsFlow.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setColorPalette(palette: AppColorPalette) {
        context.dataStore.edit { it[Keys.COLOR_PALETTE] = palette.id }
    }

    suspend fun setFontScale(option: FontScaleOption) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = option.id }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setVibrationIntensity(intensity: VibrationIntensity) {
        context.dataStore.edit { it[Keys.VIBRATION_INTENSITY] = intensity.id }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundOption(option: TasbihSoundOption) {
        context.dataStore.edit { it[Keys.SOUND_OPTION] = option.id }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(10, 100_000) }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun saveTasbihSession(
        dhikrId: Int,
        count: Int,
        target: Int,
        activeSmartListId: Long = -1L
    ) {
        context.dataStore.edit {
            it[Keys.CURRENT_DHIKR_ID] = dhikrId
            it[Keys.CURRENT_COUNT] = count.coerceAtLeast(0)
            it[Keys.CURRENT_TARGET] = target.coerceAtLeast(1)
            it[Keys.ACTIVE_SMART_LIST_ID] = activeSmartListId
        }
    }

    suspend fun updateCurrentCount(count: Int) {
        context.dataStore.edit { it[Keys.CURRENT_COUNT] = count.coerceAtLeast(0) }
    }

    suspend fun updateCurrentTarget(target: Int) {
        context.dataStore.edit { it[Keys.CURRENT_TARGET] = target.coerceAtLeast(1) }
    }

    suspend fun setActiveSmartListId(listId: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_SMART_LIST_ID] = listId }
    }

    suspend fun resetSessionAndDefaults() {
        context.dataStore.edit {
            it[Keys.CURRENT_DHIKR_ID] = 102
            it[Keys.CURRENT_COUNT] = 0
            it[Keys.CURRENT_TARGET] = 33
            it[Keys.ACTIVE_SMART_LIST_ID] = -1L
            it[Keys.DAILY_GOAL] = 100
            it[Keys.VIBRATION_INTENSITY] = VibrationIntensity.MEDIUM.id
            it[Keys.SOUND_OPTION] = TasbihSoundOption.WOOD.id
        }
    }
}
