package com.screenclock.ui.overlay

/**
 * Enum representing types of gestures that can be detected.
 */
enum class GestureType {
    IDLE,
    TAP,
    LONG_PRESS,
    DRAG
}

/**
 * Class representing the state of gesture detection.
 * Used for unit testing touch handling logic.
 */
class GestureState {

    companion object {
        /** Threshold in pixels to consider a movement as drag start */
        const val DRAG_THRESHOLD_PX = 10f

        /** Time in ms to consider a touch as a tap (under this = tap) */
        const val TAP_TIMEOUT_MS = 200L

        /** Time in ms to consider a touch as long press */
        const val LONG_PRESS_TIMEOUT_MS = 500L
    }

    /** Whether the user is currently touching */
    var isTouching: Boolean = false
        private set

    /** Current detected gesture */
    var currentGesture: GestureType = GestureType.IDLE
        private set

    /** Initial X position when touch started */
    var initialX: Float = 0f
        private set

    /** Initial Y position when touch started */
    var initialY: Float = 0f
        private set

    /** Timestamp when touch started */
    private var touchStartTime: Long = 0L

    /**
     * Called when touch down event occurs.
     *
     * @param x The X coordinate of the touch
     * @param y The Y coordinate of the touch
     * @param timestamp The time of the touch event
     */
    fun onTouchDown(x: Float, y: Float, timestamp: Long) {
        isTouching = true
        initialX = x
        initialY = y
        touchStartTime = timestamp
        currentGesture = GestureType.IDLE
    }

    /**
     * Called when touch up event occurs.
     */
    fun onTouchUp() {
        isTouching = false
    }

    /**
     * Check if the movement should start a drag gesture.
     *
     * @param currentX The current X position
     * @param currentY The current Y position
     * @return true if drag should start
     */
    fun shouldStartDrag(currentX: Float, currentY: Float): Boolean {
        val deltaX = kotlin.math.abs(currentX - initialX)
        val deltaY = kotlin.math.abs(currentY - initialY)
        val distance = kotlin.math.sqrt(deltaX * deltaX + deltaY * deltaY)
        return distance > DRAG_THRESHOLD_PX
    }

    /**
     * Mark the current gesture as a drag.
     */
    fun startDrag() {
        currentGesture = GestureType.DRAG
    }

    /**
     * Determine the gesture type based on current state.
     *
     * @param currentX The current X position
     * @param currentY The current Y position
     * @param currentTime The current timestamp
     * @return The determined gesture type
     */
    fun determineGesture(currentX: Float, currentY: Float, currentTime: Long): GestureType {
        // If already dragging, return drag
        if (currentGesture == GestureType.DRAG) {
            return GestureType.DRAG
        }

        // Check if movement exceeds drag threshold
        if (shouldStartDrag(currentX, currentY)) {
            return GestureType.DRAG
        }

        // Calculate touch duration
        val duration = currentTime - touchStartTime

        // Check gesture based on duration
        return when {
            duration >= LONG_PRESS_TIMEOUT_MS -> GestureType.LONG_PRESS
            duration < TAP_TIMEOUT_MS -> GestureType.TAP
            else -> GestureType.TAP // Default to tap for mid-range durations
        }
    }

    /**
     * Calculate the delta from initial position to current position.
     *
     * @param currentX The current X position
     * @param currentY The current Y position
     * @return Pair of (deltaX, deltaY)
     */
    fun calculateDragDelta(currentX: Float, currentY: Float): Pair<Float, Float> {
        return Pair(currentX - initialX, currentY - initialY)
    }

    /**
     * Reset the gesture state.
     */
    fun reset() {
        isTouching = false
        currentGesture = GestureType.IDLE
        initialX = 0f
        initialY = 0f
        touchStartTime = 0L
    }
}

/**
 * Object providing position constraint utilities.
 */
object PositionConstraints {

    /**
     * Constrain the position within screen bounds.
     *
     * @param x The X position to constrain
     * @param y The Y position to constrain
     * @param viewWidth The width of the overlay view
     * @param viewHeight The height of the overlay view
     * @param screenWidth The screen width
     * @param screenHeight The screen height
     * @return Pair of constrained (x, y)
     */
    fun constrain(
        x: Int,
        y: Int,
        viewWidth: Int,
        viewHeight: Int,
        screenWidth: Int,
        screenHeight: Int
    ): Pair<Int, Int> {
        val constrainedX = x.coerceIn(0, screenWidth - viewWidth)
        val constrainedY = y.coerceIn(0, screenHeight - viewHeight)
        return Pair(constrainedX, constrainedY)
    }
}
