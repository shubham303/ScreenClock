package com.screenclock.ui.overlay

import com.screenclock.data.model.OverlayTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for OverlayThemeHelper.
 * Tests correct color values returned for each theme and dark mode combination.
 */
class OverlayThemeHelperTest {

    private lateinit var themeHelper: OverlayThemeHelper

    @Before
    fun setUp() {
        themeHelper = OverlayThemeHelper()
    }

    // ========== Background Color Tests ==========

    @Test
    fun `getBackgroundColor returns dark background for DARK theme`() {
        val color = themeHelper.getBackgroundColor(OverlayTheme.DARK, isDarkMode = false)
        assertEquals(OverlayThemeHelper.DARK_BACKGROUND_COLOR, color)
    }

    @Test
    fun `getBackgroundColor returns dark background for DARK theme even in dark mode`() {
        val color = themeHelper.getBackgroundColor(OverlayTheme.DARK, isDarkMode = true)
        assertEquals(OverlayThemeHelper.DARK_BACKGROUND_COLOR, color)
    }

    @Test
    fun `getBackgroundColor returns light background for LIGHT theme`() {
        val color = themeHelper.getBackgroundColor(OverlayTheme.LIGHT, isDarkMode = false)
        assertEquals(OverlayThemeHelper.LIGHT_BACKGROUND_COLOR, color)
    }

    @Test
    fun `getBackgroundColor returns light background for LIGHT theme even in dark mode`() {
        val color = themeHelper.getBackgroundColor(OverlayTheme.LIGHT, isDarkMode = true)
        assertEquals(OverlayThemeHelper.LIGHT_BACKGROUND_COLOR, color)
    }

    @Test
    fun `getBackgroundColor returns dark background for AUTO theme when system is dark`() {
        val color = themeHelper.getBackgroundColor(OverlayTheme.AUTO, isDarkMode = true)
        assertEquals(OverlayThemeHelper.DARK_BACKGROUND_COLOR, color)
    }

    @Test
    fun `getBackgroundColor returns light background for AUTO theme when system is light`() {
        val color = themeHelper.getBackgroundColor(OverlayTheme.AUTO, isDarkMode = false)
        assertEquals(OverlayThemeHelper.LIGHT_BACKGROUND_COLOR, color)
    }

    // ========== Text Color Tests ==========

    @Test
    fun `getTextColor returns white text for DARK theme`() {
        val color = themeHelper.getTextColor(OverlayTheme.DARK, isDarkMode = false)
        assertEquals(OverlayThemeHelper.DARK_TEXT_COLOR, color)
    }

    @Test
    fun `getTextColor returns white text for DARK theme even in dark mode`() {
        val color = themeHelper.getTextColor(OverlayTheme.DARK, isDarkMode = true)
        assertEquals(OverlayThemeHelper.DARK_TEXT_COLOR, color)
    }

    @Test
    fun `getTextColor returns black text for LIGHT theme`() {
        val color = themeHelper.getTextColor(OverlayTheme.LIGHT, isDarkMode = false)
        assertEquals(OverlayThemeHelper.LIGHT_TEXT_COLOR, color)
    }

    @Test
    fun `getTextColor returns black text for LIGHT theme even in dark mode`() {
        val color = themeHelper.getTextColor(OverlayTheme.LIGHT, isDarkMode = true)
        assertEquals(OverlayThemeHelper.LIGHT_TEXT_COLOR, color)
    }

    @Test
    fun `getTextColor returns white text for AUTO theme when system is dark`() {
        val color = themeHelper.getTextColor(OverlayTheme.AUTO, isDarkMode = true)
        assertEquals(OverlayThemeHelper.DARK_TEXT_COLOR, color)
    }

    @Test
    fun `getTextColor returns black text for AUTO theme when system is light`() {
        val color = themeHelper.getTextColor(OverlayTheme.AUTO, isDarkMode = false)
        assertEquals(OverlayThemeHelper.LIGHT_TEXT_COLOR, color)
    }

    // ========== Edge Case Tests ==========

    @Test
    fun `background and text colors have proper contrast for DARK theme`() {
        val bgColor = themeHelper.getBackgroundColor(OverlayTheme.DARK, isDarkMode = false)
        val textColor = themeHelper.getTextColor(OverlayTheme.DARK, isDarkMode = false)
        // Dark background should have light text
        assertEquals(OverlayThemeHelper.DARK_BACKGROUND_COLOR, bgColor)
        assertEquals(OverlayThemeHelper.DARK_TEXT_COLOR, textColor)
    }

    @Test
    fun `background and text colors have proper contrast for LIGHT theme`() {
        val bgColor = themeHelper.getBackgroundColor(OverlayTheme.LIGHT, isDarkMode = false)
        val textColor = themeHelper.getTextColor(OverlayTheme.LIGHT, isDarkMode = false)
        // Light background should have dark text
        assertEquals(OverlayThemeHelper.LIGHT_BACKGROUND_COLOR, bgColor)
        assertEquals(OverlayThemeHelper.LIGHT_TEXT_COLOR, textColor)
    }
}
