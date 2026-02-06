package com.screenclock.ui.overlay

import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.never
import org.mockito.kotlin.any

/**
 * Unit tests for OverlayManager.
 * Tests the overlay management logic separate from Android framework components.
 */
class OverlayManagerTest {

    private lateinit var overlayState: OverlayState

    @Before
    fun setUp() {
        overlayState = OverlayState()
    }

    // ========== Visibility State Tests ==========

    @Test
    fun `initial state is not showing`() {
        assertFalse(overlayState.isShowing)
    }

    @Test
    fun `show sets isShowing to true`() {
        overlayState.show()
        assertTrue(overlayState.isShowing)
    }

    @Test
    fun `hide sets isShowing to false`() {
        overlayState.show()
        overlayState.hide()
        assertFalse(overlayState.isShowing)
    }

    @Test
    fun `multiple show calls maintain showing state`() {
        overlayState.show()
        overlayState.show()
        assertTrue(overlayState.isShowing)
    }

    @Test
    fun `multiple hide calls maintain hidden state`() {
        overlayState.hide()
        overlayState.hide()
        assertFalse(overlayState.isShowing)
    }

    // ========== Time Update Tests ==========

    @Test
    fun `initial duration is zero`() {
        assertEquals(0L, overlayState.currentDurationMs)
    }

    @Test
    fun `updateTime updates current duration`() {
        overlayState.updateTime(5000L)
        assertEquals(5000L, overlayState.currentDurationMs)
    }

    @Test
    fun `updateTime with new value replaces old value`() {
        overlayState.updateTime(5000L)
        overlayState.updateTime(10000L)
        assertEquals(10000L, overlayState.currentDurationMs)
    }

    @Test
    fun `updateTime accepts zero`() {
        overlayState.updateTime(5000L)
        overlayState.updateTime(0L)
        assertEquals(0L, overlayState.currentDurationMs)
    }

    @Test
    fun `updateTime accepts large values`() {
        val largeValue = 24 * 60 * 60 * 1000L // 24 hours in ms
        overlayState.updateTime(largeValue)
        assertEquals(largeValue, overlayState.currentDurationMs)
    }

    // ========== Position Update Tests ==========

    @Test
    fun `initial position is origin`() {
        assertEquals(0, overlayState.positionX)
        assertEquals(0, overlayState.positionY)
    }

    @Test
    fun `updatePosition updates x and y coordinates`() {
        overlayState.updatePosition(100, 200)
        assertEquals(100, overlayState.positionX)
        assertEquals(200, overlayState.positionY)
    }

    @Test
    fun `updatePosition accepts negative coordinates`() {
        overlayState.updatePosition(-50, -100)
        assertEquals(-50, overlayState.positionX)
        assertEquals(-100, overlayState.positionY)
    }

    @Test
    fun `updatePosition replaces previous position`() {
        overlayState.updatePosition(100, 200)
        overlayState.updatePosition(300, 400)
        assertEquals(300, overlayState.positionX)
        assertEquals(400, overlayState.positionY)
    }

    // ========== Appearance Update Tests ==========

    @Test
    fun `initial appearance has default values`() {
        assertEquals(OverlaySize.MEDIUM, overlayState.size)
        assertEquals(0.75f, overlayState.opacity, 0.001f)
        assertEquals(OverlayTheme.DARK, overlayState.theme)
    }

    @Test
    fun `updateAppearance updates size`() {
        overlayState.updateAppearance(OverlaySize.LARGE, 0.75f, OverlayTheme.DARK)
        assertEquals(OverlaySize.LARGE, overlayState.size)
    }

    @Test
    fun `updateAppearance updates opacity`() {
        overlayState.updateAppearance(OverlaySize.MEDIUM, 0.5f, OverlayTheme.DARK)
        assertEquals(0.5f, overlayState.opacity, 0.001f)
    }

    @Test
    fun `updateAppearance updates theme`() {
        overlayState.updateAppearance(OverlaySize.MEDIUM, 0.75f, OverlayTheme.LIGHT)
        assertEquals(OverlayTheme.LIGHT, overlayState.theme)
    }

    @Test
    fun `updateAppearance clamps opacity below minimum`() {
        overlayState.updateAppearance(OverlaySize.MEDIUM, 0.1f, OverlayTheme.DARK)
        assertEquals(0.25f, overlayState.opacity, 0.001f)
    }

    @Test
    fun `updateAppearance clamps opacity above maximum`() {
        overlayState.updateAppearance(OverlaySize.MEDIUM, 1.5f, OverlayTheme.DARK)
        assertEquals(1.0f, overlayState.opacity, 0.001f)
    }

    @Test
    fun `updateAppearance with SMALL size`() {
        overlayState.updateAppearance(OverlaySize.SMALL, 0.75f, OverlayTheme.DARK)
        assertEquals(OverlaySize.SMALL, overlayState.size)
    }

    @Test
    fun `updateAppearance with AUTO theme`() {
        overlayState.updateAppearance(OverlaySize.MEDIUM, 0.75f, OverlayTheme.AUTO)
        assertEquals(OverlayTheme.AUTO, overlayState.theme)
    }

    // ========== Combined State Tests ==========

    @Test
    fun `state changes are independent`() {
        overlayState.show()
        overlayState.updateTime(5000L)
        overlayState.updatePosition(100, 200)
        overlayState.updateAppearance(OverlaySize.LARGE, 0.5f, OverlayTheme.LIGHT)

        assertTrue(overlayState.isShowing)
        assertEquals(5000L, overlayState.currentDurationMs)
        assertEquals(100, overlayState.positionX)
        assertEquals(200, overlayState.positionY)
        assertEquals(OverlaySize.LARGE, overlayState.size)
        assertEquals(0.5f, overlayState.opacity, 0.001f)
        assertEquals(OverlayTheme.LIGHT, overlayState.theme)
    }

    @Test
    fun `hide does not reset other state`() {
        overlayState.show()
        overlayState.updateTime(5000L)
        overlayState.updatePosition(100, 200)
        overlayState.hide()

        assertFalse(overlayState.isShowing)
        assertEquals(5000L, overlayState.currentDurationMs)
        assertEquals(100, overlayState.positionX)
        assertEquals(200, overlayState.positionY)
    }
}
