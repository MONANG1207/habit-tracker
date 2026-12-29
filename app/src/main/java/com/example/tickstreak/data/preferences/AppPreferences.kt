package com.example.tickstreak.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.tickstreak.ui.theme.AppColors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tickstreak_prefs")

enum class HomeLayoutMode {
    CARD,
    LIST,
}

data class UserSettings(
    val accentColorArgb: Int = 0xFFFFD60A.toInt(),
    val fontScale: Float = 1.0f,
    val defaultLayout: HomeLayoutMode = HomeLayoutMode.CARD,
    val showHeatmap: Boolean = true,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val hapticsEnabled: Boolean = true,
    val use24HourTime: Boolean = false,
)

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val ACCENT_COLOR = intPreferencesKey("accent_color_argb")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DEFAULT_LAYOUT = stringPreferencesKey("default_layout")
        val SHOW_HEATMAP = booleanPreferencesKey("show_heatmap")
        val WEEK_START_DAY = intPreferencesKey("week_start_day")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val USE_24H_TIME = booleanPreferencesKey("use_24h_time")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            accentColorArgb = prefs[Keys.ACCENT_COLOR] ?: 0xFFFFD60A.toInt(),
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            defaultLayout = prefs[Keys.DEFAULT_LAYOUT]?.let {
                runCatching { HomeLayoutMode.valueOf(it) }.getOrNull()
            } ?: HomeLayoutMode.CARD,
            showHeatmap = prefs[Keys.SHOW_HEATMAP] ?: true,
            weekStartDay = prefs[Keys.WEEK_START_DAY]?.let {
                runCatching { DayOfWeek.of(it) }.getOrNull()
            } ?: DayOfWeek.MONDAY,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            use24HourTime = prefs[Keys.USE_24H_TIME] ?: false,
        )
    }

    suspend fun setAccentColor(argb: Int) {
        context.dataStore.edit { it[Keys.ACCENT_COLOR] = argb }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    }

    suspend fun setDefaultLayout(mode: HomeLayoutMode) {
        context.dataStore.edit { it[Keys.DEFAULT_LAYOUT] = mode.name }
    }

    suspend fun setShowHeatmap(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HEATMAP] = show }
    }

    suspend fun setWeekStartDay(day: DayOfWeek) {
        context.dataStore.edit { it[Keys.WEEK_START_DAY] = day.value }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setUse24HourTime(use24h: Boolean) {
        context.dataStore.edit { it[Keys.USE_24H_TIME] = use24h }
    }
}
