package com.screenclock.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.screenclock.data.model.NotificationStyle
import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme
import com.screenclock.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "screenclock_preferences"
)

/**
 * Repository for managing user preferences using DataStore.
 */
class PreferencesRepository(private val context: Context) {

    // Preference keys
    private object PreferenceKeys {
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val OVERLAY_SIZE = stringPreferencesKey("overlay_size")
        val OVERLAY_OPACITY = floatPreferencesKey("overlay_opacity")
        val OVERLAY_THEME = stringPreferencesKey("overlay_theme")
        val DAILY_GOAL_MS = longPreferencesKey("daily_goal_ms")
        val DAY_RESET_HOUR = intPreferencesKey("day_reset_hour")
        val NOTIFICATION_STYLE = stringPreferencesKey("notification_style")
        val SESSION_RETENTION_DAYS = intPreferencesKey("session_retention_days")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val OVERLAY_X = intPreferencesKey("overlay_x")
        val OVERLAY_Y = intPreferencesKey("overlay_y")
    }

    /**
     * Flow of user preferences.
     * Emits whenever any preference changes.
     */
    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            overlayEnabled = prefs[PreferenceKeys.OVERLAY_ENABLED] ?: true,
            overlaySize = prefs[PreferenceKeys.OVERLAY_SIZE]?.let {
                try {
                    OverlaySize.valueOf(it)
                } catch (e: IllegalArgumentException) {
                    OverlaySize.MEDIUM
                }
            } ?: OverlaySize.MEDIUM,
            overlayOpacity = prefs[PreferenceKeys.OVERLAY_OPACITY] ?: 0.75f,
            overlayTheme = prefs[PreferenceKeys.OVERLAY_THEME]?.let {
                try {
                    OverlayTheme.valueOf(it)
                } catch (e: IllegalArgumentException) {
                    OverlayTheme.DARK
                }
            } ?: OverlayTheme.DARK,
            dailyGoalMs = prefs[PreferenceKeys.DAILY_GOAL_MS],
            dayResetHour = prefs[PreferenceKeys.DAY_RESET_HOUR] ?: 0,
            notificationStyle = prefs[PreferenceKeys.NOTIFICATION_STYLE]?.let {
                try {
                    NotificationStyle.valueOf(it)
                } catch (e: IllegalArgumentException) {
                    NotificationStyle.MINIMAL
                }
            } ?: NotificationStyle.MINIMAL,
            sessionRetentionDays = prefs[PreferenceKeys.SESSION_RETENTION_DAYS] ?: 90,
            hasCompletedOnboarding = prefs[PreferenceKeys.HAS_COMPLETED_ONBOARDING] ?: false,
            overlayX = prefs[PreferenceKeys.OVERLAY_X] ?: 0,
            overlayY = prefs[PreferenceKeys.OVERLAY_Y] ?: 100
        )
    }

    /**
     * Update all user preferences.
     *
     * @param preferences The new preferences to save
     */
    suspend fun updatePreferences(preferences: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[PreferenceKeys.OVERLAY_ENABLED] = preferences.overlayEnabled
            prefs[PreferenceKeys.OVERLAY_SIZE] = preferences.overlaySize.name
            prefs[PreferenceKeys.OVERLAY_OPACITY] = preferences.overlayOpacity
            prefs[PreferenceKeys.OVERLAY_THEME] = preferences.overlayTheme.name
            preferences.dailyGoalMs?.let {
                prefs[PreferenceKeys.DAILY_GOAL_MS] = it
            } ?: prefs.remove(PreferenceKeys.DAILY_GOAL_MS)
            prefs[PreferenceKeys.DAY_RESET_HOUR] = preferences.dayResetHour
            prefs[PreferenceKeys.NOTIFICATION_STYLE] = preferences.notificationStyle.name
            prefs[PreferenceKeys.SESSION_RETENTION_DAYS] = preferences.sessionRetentionDays
            prefs[PreferenceKeys.HAS_COMPLETED_ONBOARDING] = preferences.hasCompletedOnboarding
            prefs[PreferenceKeys.OVERLAY_X] = preferences.overlayX
            prefs[PreferenceKeys.OVERLAY_Y] = preferences.overlayY
        }
    }

    /**
     * Update only the overlay position.
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     */
    suspend fun updateOverlayPosition(x: Int, y: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.OVERLAY_X] = x
            preferences[PreferenceKeys.OVERLAY_Y] = y
        }
    }

    /**
     * Update overlay enabled state.
     *
     * @param enabled Whether the overlay should be enabled
     */
    suspend fun setOverlayEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.OVERLAY_ENABLED] = enabled
        }
    }

    /**
     * Update overlay size.
     *
     * @param size The new overlay size
     */
    suspend fun setOverlaySize(size: OverlaySize) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.OVERLAY_SIZE] = size.name
        }
    }

    /**
     * Update overlay opacity.
     *
     * @param opacity The new opacity value (0.0 to 1.0)
     */
    suspend fun setOverlayOpacity(opacity: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.OVERLAY_OPACITY] = opacity.coerceIn(0f, 1f)
        }
    }

    /**
     * Update overlay theme.
     *
     * @param theme The new overlay theme
     */
    suspend fun setOverlayTheme(theme: OverlayTheme) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.OVERLAY_THEME] = theme.name
        }
    }

    /**
     * Update daily goal.
     *
     * @param goalMs The daily goal in milliseconds, or null to clear the goal
     */
    suspend fun setDailyGoal(goalMs: Long?) {
        context.dataStore.edit { preferences ->
            if (goalMs != null) {
                preferences[PreferenceKeys.DAILY_GOAL_MS] = goalMs
            } else {
                preferences.remove(PreferenceKeys.DAILY_GOAL_MS)
            }
        }
    }

    /**
     * Update day reset hour.
     *
     * @param hour The hour (0-23) at which the day resets
     */
    suspend fun setDayResetHour(hour: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.DAY_RESET_HOUR] = hour.coerceIn(0, 23)
        }
    }

    /**
     * Update notification style.
     *
     * @param style The new notification style
     */
    suspend fun setNotificationStyle(style: NotificationStyle) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.NOTIFICATION_STYLE] = style.name
        }
    }

    /**
     * Update session retention days.
     *
     * @param days Number of days to retain session data
     */
    suspend fun setSessionRetentionDays(days: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.SESSION_RETENTION_DAYS] = days.coerceAtLeast(1)
        }
    }

    /**
     * Mark onboarding as completed.
     */
    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.HAS_COMPLETED_ONBOARDING] = true
        }
    }

    /**
     * Clear all preferences (useful for testing or reset).
     */
    suspend fun clearAllPreferences() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    // Alias methods for SettingsViewModel compatibility
    suspend fun updateOverlayEnabled(enabled: Boolean) = setOverlayEnabled(enabled)
    suspend fun updateOverlaySize(size: OverlaySize) = setOverlaySize(size)
    suspend fun updateOverlayOpacity(opacity: Float) = setOverlayOpacity(opacity)
    suspend fun updateOverlayTheme(theme: OverlayTheme) = setOverlayTheme(theme)
    suspend fun updateDailyGoal(goalMs: Long?) = setDailyGoal(goalMs)
    suspend fun updateDayResetHour(hour: Int) = setDayResetHour(hour)
    suspend fun updateNotificationStyle(style: NotificationStyle) = setNotificationStyle(style)
    suspend fun updateSessionRetentionDays(days: Int) = setSessionRetentionDays(days)
    suspend fun updateHasCompletedOnboarding(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.HAS_COMPLETED_ONBOARDING] = completed
        }
    }
}
