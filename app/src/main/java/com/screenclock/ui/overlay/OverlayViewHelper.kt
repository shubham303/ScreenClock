package com.screenclock.ui.overlay

import com.screenclock.data.model.OverlaySize

/**
 * Helper object for overlay view calculations.
 * Provides utilities for size scaling and opacity validation.
 */
object OverlayViewHelper {

    /** Minimum allowed opacity (25%) */
    const val MIN_OPACITY = 0.25f

    /** Maximum allowed opacity (100%) */
    const val MAX_OPACITY = 1.0f

    /** Base text size in SP for MEDIUM size */
    const val BASE_TEXT_SIZE_SP = 16f

    /** Base horizontal padding in DP */
    const val BASE_HORIZONTAL_PADDING_DP = 16f

    /** Base vertical padding in DP */
    const val BASE_VERTICAL_PADDING_DP = 8f

    /** Base corner radius in DP for pill shape */
    const val BASE_CORNER_RADIUS_DP = 24f

    /**
     * Calculate a scaled dimension based on overlay size.
     *
     * @param baseDimension The base dimension (for MEDIUM size)
     * @param size The overlay size setting
     * @return The scaled dimension
     */
    fun calculateScaledDimension(baseDimension: Float, size: OverlaySize): Float {
        return baseDimension * size.scaleFactor
    }

    /**
     * Validate and clamp opacity to valid range [0.25, 1.0].
     *
     * @param opacity The opacity value to validate
     * @return The clamped opacity value
     */
    fun validateOpacity(opacity: Float): Float {
        return opacity.coerceIn(MIN_OPACITY, MAX_OPACITY)
    }

    /**
     * Convert opacity (0.0-1.0) to alpha (0-255).
     *
     * @param opacity The opacity value (0.0 to 1.0)
     * @return The alpha value (0 to 255)
     */
    fun opacityToAlpha(opacity: Float): Int {
        val validatedOpacity = validateOpacity(opacity)
        return (validatedOpacity * 255).toInt()
    }

    /**
     * Get the scaled text size based on overlay size.
     *
     * @param size The overlay size setting
     * @return The scaled text size in SP
     */
    fun getScaledTextSize(size: OverlaySize): Float {
        return calculateScaledDimension(BASE_TEXT_SIZE_SP, size)
    }

    /**
     * Get the scaled horizontal padding based on overlay size.
     *
     * @param size The overlay size setting
     * @return The scaled padding in DP
     */
    fun getScaledHorizontalPadding(size: OverlaySize): Float {
        return calculateScaledDimension(BASE_HORIZONTAL_PADDING_DP, size)
    }

    /**
     * Get the scaled vertical padding based on overlay size.
     *
     * @param size The overlay size setting
     * @return The scaled padding in DP
     */
    fun getScaledVerticalPadding(size: OverlaySize): Float {
        return calculateScaledDimension(BASE_VERTICAL_PADDING_DP, size)
    }

    /**
     * Get the scaled corner radius based on overlay size.
     *
     * @param size The overlay size setting
     * @return The scaled corner radius in DP
     */
    fun getScaledCornerRadius(size: OverlaySize): Float {
        return calculateScaledDimension(BASE_CORNER_RADIUS_DP, size)
    }
}
