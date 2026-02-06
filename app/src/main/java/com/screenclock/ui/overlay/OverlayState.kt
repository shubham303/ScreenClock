package com.screenclock.ui.overlay

import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme

/**
 * Data class representing the current state of the overlay.
 * This class is used for unit testing the overlay logic without Android dependencies.
 */
class OverlayState {

    /** Whether the overlay is currently visible */
    var isShowing: Boolean = false
        private set

    /** Current displayed duration in milliseconds */
    var currentDurationMs: Long = 0L
        private set

    /** Current X position of the overlay */
    var positionX: Int = 0
        private set

    /** Current Y position of the overlay */
    var positionY: Int = 0
        private set

    /** Current overlay size setting */
    var size: OverlaySize = OverlaySize.MEDIUM
        private set

    /** Current opacity (0.25 to 1.0) */
    var opacity: Float = 0.75f
        private set

    /** Current theme setting */
    var theme: OverlayTheme = OverlayTheme.DARK
        private set

    /**
     * Show the overlay.
     */
    fun show() {
        isShowing = true
    }

    /**
     * Hide the overlay.
     */
    fun hide() {
        isShowing = false
    }

    /**
     * Update the displayed time.
     *
     * @param durationMs The duration to display in milliseconds
     */
    fun updateTime(durationMs: Long) {
        currentDurationMs = durationMs
    }

    /**
     * Update the overlay position.
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     */
    fun updatePosition(x: Int, y: Int) {
        positionX = x
        positionY = y
    }

    /**
     * Update the overlay appearance.
     *
     * @param size The overlay size
     * @param opacity The opacity (will be clamped to valid range)
     * @param theme The theme setting
     */
    fun updateAppearance(size: OverlaySize, opacity: Float, theme: OverlayTheme) {
        this.size = size
        this.opacity = OverlayViewHelper.validateOpacity(opacity)
        this.theme = theme
    }

    /**
     * Reset all state to defaults.
     */
    fun reset() {
        isShowing = false
        currentDurationMs = 0L
        positionX = 0
        positionY = 0
        size = OverlaySize.MEDIUM
        opacity = 0.75f
        theme = OverlayTheme.DARK
    }
}
