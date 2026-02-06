package com.screenclock.ui.overlay

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Toast

/**
 * Touch listener for handling overlay gestures.
 * Supports tap (opens main app), long press (shows tooltip), and drag (repositions).
 */
class OverlayTouchListener(
    private val context: Context,
    private val windowManager: WindowManager,
    private val layoutParams: WindowManager.LayoutParams,
    private val onPositionChanged: (x: Int, y: Int) -> Unit,
    private val onTap: () -> Unit,
    private val getCurrentSessionInfo: () -> String
) : View.OnTouchListener {

    private val gestureState = GestureState()
    private val handler = Handler(Looper.getMainLooper())

    private var initialLayoutX = 0
    private var initialLayoutY = 0

    // Long press detection
    private var longPressRunnable: Runnable? = null
    private var isLongPressTriggered = false

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            onTap()
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            if (gestureState.currentGesture != GestureType.DRAG) {
                isLongPressTriggered = true
                showSessionTooltip()
            }
        }
    })

    override fun onTouch(view: View, event: MotionEvent): Boolean {
        // Let gesture detector handle tap and long press
        gestureDetector.onTouchEvent(event)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                gestureState.onTouchDown(event.rawX, event.rawY, System.currentTimeMillis())
                initialLayoutX = layoutParams.x
                initialLayoutY = layoutParams.y
                isLongPressTriggered = false

                // Schedule long press detection
                longPressRunnable = Runnable {
                    if (gestureState.isTouching && gestureState.currentGesture != GestureType.DRAG) {
                        isLongPressTriggered = true
                        showSessionTooltip()
                    }
                }
                handler.postDelayed(longPressRunnable!!, GestureState.LONG_PRESS_TIMEOUT_MS)

                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (isLongPressTriggered) {
                    return true
                }

                // Check if we should start dragging
                if (gestureState.currentGesture != GestureType.DRAG &&
                    gestureState.shouldStartDrag(event.rawX, event.rawY)
                ) {
                    gestureState.startDrag()
                    // Cancel long press if we start dragging
                    longPressRunnable?.let { handler.removeCallbacks(it) }
                }

                // Handle drag
                if (gestureState.currentGesture == GestureType.DRAG) {
                    val (deltaX, deltaY) = gestureState.calculateDragDelta(event.rawX, event.rawY)

                    layoutParams.x = (initialLayoutX + deltaX).toInt()
                    layoutParams.y = (initialLayoutY + deltaY).toInt()

                    // Constrain to screen bounds
                    constrainToScreenBounds(view)

                    windowManager.updateViewLayout(view, layoutParams)
                }

                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                // Cancel scheduled long press
                longPressRunnable?.let { handler.removeCallbacks(it) }

                // If we were dragging, save the final position
                if (gestureState.currentGesture == GestureType.DRAG) {
                    onPositionChanged(layoutParams.x, layoutParams.y)
                }

                gestureState.onTouchUp()
                gestureState.reset()

                return true
            }
        }

        return false
    }

    private fun constrainToScreenBounds(view: View) {
        val displayMetrics = context.resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val screenHeight = displayMetrics.heightPixels

        val viewWidth = view.width.takeIf { it > 0 } ?: 200
        val viewHeight = view.height.takeIf { it > 0 } ?: 50

        val (constrainedX, constrainedY) = PositionConstraints.constrain(
            x = layoutParams.x,
            y = layoutParams.y,
            viewWidth = viewWidth,
            viewHeight = viewHeight,
            screenWidth = screenWidth,
            screenHeight = screenHeight
        )

        layoutParams.x = constrainedX
        layoutParams.y = constrainedY
    }

    private fun showSessionTooltip() {
        val sessionInfo = getCurrentSessionInfo()
        Toast.makeText(context, sessionInfo, Toast.LENGTH_LONG).show()
    }
}
