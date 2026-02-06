package com.screenclock.ui.overlay

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import com.screenclock.data.model.OverlayTheme

/**
 * Helper class for managing overlay theming.
 * Provides colors based on theme setting and system dark mode.
 */
class OverlayThemeHelper {

    companion object {
        // Dark theme colors (semi-transparent black background, white text)
        const val DARK_BACKGROUND_COLOR = 0xCC000000.toInt() // 80% opacity black
        const val DARK_TEXT_COLOR = 0xFFFFFFFF.toInt() // White

        // Light theme colors (semi-transparent light background, black text)
        const val LIGHT_BACKGROUND_COLOR = 0xCCF5F5F5.toInt() // 80% opacity light gray
        const val LIGHT_TEXT_COLOR = 0xFF000000.toInt() // Black
    }

    /**
     * Get the background color based on theme and system dark mode.
     *
     * @param theme The overlay theme setting
     * @param isDarkMode Whether the system is in dark mode
     * @return The background color as an Int
     */
    fun getBackgroundColor(theme: OverlayTheme, isDarkMode: Boolean): Int {
        return when (theme) {
            OverlayTheme.DARK -> DARK_BACKGROUND_COLOR
            OverlayTheme.LIGHT -> LIGHT_BACKGROUND_COLOR
            OverlayTheme.AUTO -> if (isDarkMode) DARK_BACKGROUND_COLOR else LIGHT_BACKGROUND_COLOR
        }
    }

    /**
     * Get the text color based on theme and system dark mode.
     *
     * @param theme The overlay theme setting
     * @param isDarkMode Whether the system is in dark mode
     * @return The text color as an Int
     */
    fun getTextColor(theme: OverlayTheme, isDarkMode: Boolean): Int {
        return when (theme) {
            OverlayTheme.DARK -> DARK_TEXT_COLOR
            OverlayTheme.LIGHT -> LIGHT_TEXT_COLOR
            OverlayTheme.AUTO -> if (isDarkMode) DARK_TEXT_COLOR else LIGHT_TEXT_COLOR
        }
    }

    /**
     * Check if the system is currently in dark mode.
     *
     * @param context The context to check configuration
     * @return true if system is in dark mode
     */
    fun isSystemInDarkMode(context: Context): Boolean {
        val nightModeFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }

    /**
     * Apply theme colors to overlay background and text.
     *
     * @param context The context for checking system dark mode
     * @param theme The overlay theme setting
     * @return Pair of (backgroundColor, textColor)
     */
    fun getThemeColors(context: Context, theme: OverlayTheme): Pair<Int, Int> {
        val isDarkMode = isSystemInDarkMode(context)
        return Pair(
            getBackgroundColor(theme, isDarkMode),
            getTextColor(theme, isDarkMode)
        )
    }
}
