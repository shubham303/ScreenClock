package com.screenclock.ui.overlay

import com.screenclock.data.model.OverlaySize
import com.screenclock.util.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for TimerOverlayView functionality.
 * Tests time formatting, size scaling, and opacity calculations.
 */
class TimerOverlayViewTest {

    // ========== Time Formatting Tests ==========

    @Test
    fun `formatTime returns MM_SS for durations under one hour`() {
        // 5 minutes 30 seconds = 330,000 ms
        val durationMs = 5 * 60 * 1000L + 30 * 1000L
        val formatted = TimeUtils.formatDuration(durationMs)
        assertEquals("5:30", formatted)
    }

    @Test
    fun `formatTime returns HH_MM_SS for durations one hour or more`() {
        // 1 hour 30 minutes 45 seconds
        val durationMs = 1 * 60 * 60 * 1000L + 30 * 60 * 1000L + 45 * 1000L
        val formatted = TimeUtils.formatDuration(durationMs)
        assertEquals("1:30:45", formatted)
    }

    @Test
    fun `formatTime returns 0_00 for zero duration`() {
        val durationMs = 0L
        val formatted = TimeUtils.formatDuration(durationMs)
        assertEquals("0:00", formatted)
    }

    @Test
    fun `formatTime returns correct format for exactly one hour`() {
        val durationMs = 60 * 60 * 1000L
        val formatted = TimeUtils.formatDuration(durationMs)
        assertEquals("1:00:00", formatted)
    }

    @Test
    fun `formatTime returns correct format for 59 minutes 59 seconds`() {
        val durationMs = 59 * 60 * 1000L + 59 * 1000L
        val formatted = TimeUtils.formatDuration(durationMs)
        assertEquals("59:59", formatted)
    }

    @Test
    fun `formatTime pads minutes with zeros when less than 10`() {
        val durationMs = 1 * 60 * 60 * 1000L + 5 * 60 * 1000L + 5 * 1000L
        val formatted = TimeUtils.formatDuration(durationMs)
        assertEquals("1:05:05", formatted)
    }

    @Test
    fun `formatTime handles large durations correctly`() {
        // 10 hours 30 minutes 15 seconds
        val durationMs = 10 * 60 * 60 * 1000L + 30 * 60 * 1000L + 15 * 1000L
        val formatted = TimeUtils.formatDuration(durationMs)
        assertEquals("10:30:15", formatted)
    }

    // ========== Size Scaling Tests ==========

    @Test
    fun `SMALL overlay size has scale factor of 0_75`() {
        assertEquals(0.75f, OverlaySize.SMALL.scaleFactor, 0.001f)
    }

    @Test
    fun `MEDIUM overlay size has scale factor of 1_0`() {
        assertEquals(1.0f, OverlaySize.MEDIUM.scaleFactor, 0.001f)
    }

    @Test
    fun `LARGE overlay size has scale factor of 1_25`() {
        assertEquals(1.25f, OverlaySize.LARGE.scaleFactor, 0.001f)
    }

    @Test
    fun `calculateScaledDimension returns correct value for SMALL size`() {
        val baseDimension = 100f
        val scaled = OverlayViewHelper.calculateScaledDimension(baseDimension, OverlaySize.SMALL)
        assertEquals(75f, scaled, 0.001f)
    }

    @Test
    fun `calculateScaledDimension returns correct value for MEDIUM size`() {
        val baseDimension = 100f
        val scaled = OverlayViewHelper.calculateScaledDimension(baseDimension, OverlaySize.MEDIUM)
        assertEquals(100f, scaled, 0.001f)
    }

    @Test
    fun `calculateScaledDimension returns correct value for LARGE size`() {
        val baseDimension = 100f
        val scaled = OverlayViewHelper.calculateScaledDimension(baseDimension, OverlaySize.LARGE)
        assertEquals(125f, scaled, 0.001f)
    }

    @Test
    fun `calculateScaledTextSize returns correct value for base text size`() {
        val baseTextSize = 16f
        val scaledSmall = OverlayViewHelper.calculateScaledDimension(baseTextSize, OverlaySize.SMALL)
        val scaledMedium = OverlayViewHelper.calculateScaledDimension(baseTextSize, OverlaySize.MEDIUM)
        val scaledLarge = OverlayViewHelper.calculateScaledDimension(baseTextSize, OverlaySize.LARGE)

        assertEquals(12f, scaledSmall, 0.001f)
        assertEquals(16f, scaledMedium, 0.001f)
        assertEquals(20f, scaledLarge, 0.001f)
    }

    // ========== Opacity Tests ==========

    @Test
    fun `opacity 1_0 is valid maximum opacity`() {
        val opacity = 1.0f
        val validated = OverlayViewHelper.validateOpacity(opacity)
        assertEquals(1.0f, validated, 0.001f)
    }

    @Test
    fun `opacity 0_25 is valid minimum opacity`() {
        val opacity = 0.25f
        val validated = OverlayViewHelper.validateOpacity(opacity)
        assertEquals(0.25f, validated, 0.001f)
    }

    @Test
    fun `opacity below minimum is clamped to 0_25`() {
        val opacity = 0.1f
        val validated = OverlayViewHelper.validateOpacity(opacity)
        assertEquals(0.25f, validated, 0.001f)
    }

    @Test
    fun `opacity above maximum is clamped to 1_0`() {
        val opacity = 1.5f
        val validated = OverlayViewHelper.validateOpacity(opacity)
        assertEquals(1.0f, validated, 0.001f)
    }

    @Test
    fun `opacity 0_75 is within valid range`() {
        val opacity = 0.75f
        val validated = OverlayViewHelper.validateOpacity(opacity)
        assertEquals(0.75f, validated, 0.001f)
    }

    @Test
    fun `opacity 0_5 is within valid range`() {
        val opacity = 0.5f
        val validated = OverlayViewHelper.validateOpacity(opacity)
        assertEquals(0.5f, validated, 0.001f)
    }

    @Test
    fun `negative opacity is clamped to minimum`() {
        val opacity = -0.5f
        val validated = OverlayViewHelper.validateOpacity(opacity)
        assertEquals(0.25f, validated, 0.001f)
    }

    // ========== Alpha Conversion Tests ==========

    @Test
    fun `opacity to alpha conversion for 1_0 returns 255`() {
        val alpha = OverlayViewHelper.opacityToAlpha(1.0f)
        assertEquals(255, alpha)
    }

    @Test
    fun `opacity to alpha conversion for 0_5 returns 127`() {
        val alpha = OverlayViewHelper.opacityToAlpha(0.5f)
        assertTrue(alpha in 126..128) // Allow small rounding difference
    }

    @Test
    fun `opacity to alpha conversion for 0_25 returns approximately 64`() {
        val alpha = OverlayViewHelper.opacityToAlpha(0.25f)
        assertTrue(alpha in 63..64)
    }

    @Test
    fun `opacity to alpha conversion for 0_75 returns approximately 191`() {
        val alpha = OverlayViewHelper.opacityToAlpha(0.75f)
        assertTrue(alpha in 190..192)
    }
}
