package com.screenclock.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.screenclock.data.model.NotificationStyle
import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme
import com.screenclock.data.model.UserPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for PreferencesRepository.
 * Note: Full integration testing requires AndroidTest with actual DataStore.
 * These tests verify the default values and data structure.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PreferencesRepositoryTest {

    // ===== Default Values Tests =====

    @Test
    fun `default UserPreferences has overlay enabled`() {
        val defaults = UserPreferences()
        assertTrue(defaults.overlayEnabled)
    }

    @Test
    fun `default UserPreferences has MEDIUM overlay size`() {
        val defaults = UserPreferences()
        assertEquals(OverlaySize.MEDIUM, defaults.overlaySize)
    }

    @Test
    fun `default UserPreferences has 0_75 opacity`() {
        val defaults = UserPreferences()
        assertEquals(0.75f, defaults.overlayOpacity)
    }

    @Test
    fun `default UserPreferences has DARK theme`() {
        val defaults = UserPreferences()
        assertEquals(OverlayTheme.DARK, defaults.overlayTheme)
    }

    @Test
    fun `default UserPreferences has null daily goal`() {
        val defaults = UserPreferences()
        assertNull(defaults.dailyGoalMs)
    }

    @Test
    fun `default UserPreferences has midnight reset hour`() {
        val defaults = UserPreferences()
        assertEquals(0, defaults.dayResetHour)
    }

    @Test
    fun `default UserPreferences has MINIMAL notification style`() {
        val defaults = UserPreferences()
        assertEquals(NotificationStyle.MINIMAL, defaults.notificationStyle)
    }

    @Test
    fun `default UserPreferences has 90 day retention`() {
        val defaults = UserPreferences()
        assertEquals(90, defaults.sessionRetentionDays)
    }

    @Test
    fun `default UserPreferences has not completed onboarding`() {
        val defaults = UserPreferences()
        assertFalse(defaults.hasCompletedOnboarding)
    }

    @Test
    fun `default UserPreferences has x position 0`() {
        val defaults = UserPreferences()
        assertEquals(0, defaults.overlayX)
    }

    @Test
    fun `default UserPreferences has y position 100`() {
        val defaults = UserPreferences()
        assertEquals(100, defaults.overlayY)
    }

    // ===== UserPreferences Creation Tests =====

    @Test
    fun `UserPreferences can be created with custom values`() {
        val prefs = UserPreferences(
            overlayEnabled = false,
            overlaySize = OverlaySize.LARGE,
            overlayOpacity = 0.5f,
            overlayTheme = OverlayTheme.LIGHT,
            dailyGoalMs = 3600000L, // 1 hour
            dayResetHour = 4,
            notificationStyle = NotificationStyle.DETAILED,
            sessionRetentionDays = 30,
            hasCompletedOnboarding = true,
            overlayX = 50,
            overlayY = 200
        )

        assertFalse(prefs.overlayEnabled)
        assertEquals(OverlaySize.LARGE, prefs.overlaySize)
        assertEquals(0.5f, prefs.overlayOpacity)
        assertEquals(OverlayTheme.LIGHT, prefs.overlayTheme)
        assertEquals(3600000L, prefs.dailyGoalMs)
        assertEquals(4, prefs.dayResetHour)
        assertEquals(NotificationStyle.DETAILED, prefs.notificationStyle)
        assertEquals(30, prefs.sessionRetentionDays)
        assertTrue(prefs.hasCompletedOnboarding)
        assertEquals(50, prefs.overlayX)
        assertEquals(200, prefs.overlayY)
    }

    @Test
    fun `UserPreferences copy works correctly`() {
        val original = UserPreferences()
        val modified = original.copy(
            overlayEnabled = false,
            overlaySize = OverlaySize.SMALL
        )

        // Modified values
        assertFalse(modified.overlayEnabled)
        assertEquals(OverlaySize.SMALL, modified.overlaySize)

        // Original values unchanged
        assertTrue(original.overlayEnabled)
        assertEquals(OverlaySize.MEDIUM, original.overlaySize)

        // Copied values preserved
        assertEquals(original.overlayOpacity, modified.overlayOpacity)
        assertEquals(original.overlayTheme, modified.overlayTheme)
    }

    // ===== Enum Tests =====

    @Test
    fun `OverlaySize SMALL has correct scale factor`() {
        assertEquals(0.75f, OverlaySize.SMALL.scaleFactor)
    }

    @Test
    fun `OverlaySize MEDIUM has correct scale factor`() {
        assertEquals(1.0f, OverlaySize.MEDIUM.scaleFactor)
    }

    @Test
    fun `OverlaySize LARGE has correct scale factor`() {
        assertEquals(1.25f, OverlaySize.LARGE.scaleFactor)
    }

    @Test
    fun `OverlayTheme has all expected values`() {
        val themes = OverlayTheme.values()
        assertEquals(3, themes.size)
        assertTrue(themes.contains(OverlayTheme.DARK))
        assertTrue(themes.contains(OverlayTheme.LIGHT))
        assertTrue(themes.contains(OverlayTheme.AUTO))
    }

    @Test
    fun `NotificationStyle has all expected values`() {
        val styles = NotificationStyle.values()
        assertEquals(2, styles.size)
        assertTrue(styles.contains(NotificationStyle.MINIMAL))
        assertTrue(styles.contains(NotificationStyle.DETAILED))
    }
}
