package com.screenclock.ui.overlay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for OverlayTouchHandler.
 * Tests gesture detection logic: tap, long press, and drag.
 */
class OverlayTouchHandlerTest {

    private lateinit var gestureState: GestureState

    @Before
    fun setUp() {
        gestureState = GestureState()
    }

    // ========== Gesture Detection Tests ==========

    @Test
    fun `initial state is IDLE`() {
        assertEquals(GestureType.IDLE, gestureState.currentGesture)
    }

    @Test
    fun `touch down starts potential gesture`() {
        gestureState.onTouchDown(100f, 200f, System.currentTimeMillis())
        assertTrue(gestureState.isTouching)
        assertEquals(100f, gestureState.initialX, 0.001f)
        assertEquals(200f, gestureState.initialY, 0.001f)
    }

    @Test
    fun `small movement within threshold is not drag`() {
        val startTime = System.currentTimeMillis()
        gestureState.onTouchDown(100f, 100f, startTime)

        // Small movement (less than drag threshold of 10px)
        val isDrag = gestureState.shouldStartDrag(105f, 103f)
        assertFalse(isDrag)
    }

    @Test
    fun `large movement beyond threshold starts drag`() {
        val startTime = System.currentTimeMillis()
        gestureState.onTouchDown(100f, 100f, startTime)

        // Large movement (more than drag threshold)
        val isDrag = gestureState.shouldStartDrag(120f, 120f)
        assertTrue(isDrag)
    }

    @Test
    fun `quick release without movement is tap`() {
        val startTime = System.currentTimeMillis()
        gestureState.onTouchDown(100f, 100f, startTime)

        // Quick release (under 200ms)
        val gesture = gestureState.determineGesture(102f, 102f, startTime + 100)
        assertEquals(GestureType.TAP, gesture)
    }

    @Test
    fun `long hold without movement is long press`() {
        val startTime = System.currentTimeMillis()
        gestureState.onTouchDown(100f, 100f, startTime)

        // Long hold (over 500ms)
        val gesture = gestureState.determineGesture(102f, 102f, startTime + 600)
        assertEquals(GestureType.LONG_PRESS, gesture)
    }

    @Test
    fun `movement during touch is drag`() {
        val startTime = System.currentTimeMillis()
        gestureState.onTouchDown(100f, 100f, startTime)
        gestureState.startDrag()

        assertEquals(GestureType.DRAG, gestureState.currentGesture)
    }

    @Test
    fun `touch up resets touching state`() {
        gestureState.onTouchDown(100f, 100f, System.currentTimeMillis())
        gestureState.onTouchUp()

        assertFalse(gestureState.isTouching)
    }

    @Test
    fun `reset clears all state`() {
        gestureState.onTouchDown(100f, 100f, System.currentTimeMillis())
        gestureState.startDrag()
        gestureState.reset()

        assertFalse(gestureState.isTouching)
        assertEquals(GestureType.IDLE, gestureState.currentGesture)
        assertEquals(0f, gestureState.initialX, 0.001f)
        assertEquals(0f, gestureState.initialY, 0.001f)
    }

    // ========== Drag Calculation Tests ==========

    @Test
    fun `calculateDragDelta returns correct delta`() {
        gestureState.onTouchDown(100f, 100f, System.currentTimeMillis())

        val (deltaX, deltaY) = gestureState.calculateDragDelta(150f, 180f)
        assertEquals(50f, deltaX, 0.001f)
        assertEquals(80f, deltaY, 0.001f)
    }

    @Test
    fun `calculateDragDelta handles negative movement`() {
        gestureState.onTouchDown(100f, 100f, System.currentTimeMillis())

        val (deltaX, deltaY) = gestureState.calculateDragDelta(50f, 30f)
        assertEquals(-50f, deltaX, 0.001f)
        assertEquals(-70f, deltaY, 0.001f)
    }

    // ========== Screen Bounds Constraint Tests ==========

    @Test
    fun `constrainPosition keeps position within bounds`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val viewWidth = 200
        val viewHeight = 100

        val (x, y) = PositionConstraints.constrain(
            x = 500,
            y = 500,
            viewWidth = viewWidth,
            viewHeight = viewHeight,
            screenWidth = screenWidth,
            screenHeight = screenHeight
        )

        assertEquals(500, x)
        assertEquals(500, y)
    }

    @Test
    fun `constrainPosition clamps negative x to zero`() {
        val (x, _) = PositionConstraints.constrain(
            x = -50,
            y = 500,
            viewWidth = 200,
            viewHeight = 100,
            screenWidth = 1080,
            screenHeight = 1920
        )

        assertEquals(0, x)
    }

    @Test
    fun `constrainPosition clamps negative y to zero`() {
        val (_, y) = PositionConstraints.constrain(
            x = 500,
            y = -50,
            viewWidth = 200,
            viewHeight = 100,
            screenWidth = 1080,
            screenHeight = 1920
        )

        assertEquals(0, y)
    }

    @Test
    fun `constrainPosition clamps x exceeding screen width`() {
        val screenWidth = 1080
        val viewWidth = 200

        val (x, _) = PositionConstraints.constrain(
            x = 1000,
            y = 500,
            viewWidth = viewWidth,
            viewHeight = 100,
            screenWidth = screenWidth,
            screenHeight = 1920
        )

        assertEquals(screenWidth - viewWidth, x)
    }

    @Test
    fun `constrainPosition clamps y exceeding screen height`() {
        val screenHeight = 1920
        val viewHeight = 100

        val (_, y) = PositionConstraints.constrain(
            x = 500,
            y = 1900,
            viewWidth = 200,
            viewHeight = viewHeight,
            screenWidth = 1080,
            screenHeight = screenHeight
        )

        assertEquals(screenHeight - viewHeight, y)
    }

    @Test
    fun `constrainPosition handles edge case at exact boundary`() {
        val screenWidth = 1080
        val screenHeight = 1920
        val viewWidth = 200
        val viewHeight = 100

        val (x, y) = PositionConstraints.constrain(
            x = screenWidth - viewWidth,
            y = screenHeight - viewHeight,
            viewWidth = viewWidth,
            viewHeight = viewHeight,
            screenWidth = screenWidth,
            screenHeight = screenHeight
        )

        assertEquals(screenWidth - viewWidth, x)
        assertEquals(screenHeight - viewHeight, y)
    }
}
