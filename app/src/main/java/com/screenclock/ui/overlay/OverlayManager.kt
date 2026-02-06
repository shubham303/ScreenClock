package com.screenclock.ui.overlay

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme
import com.screenclock.util.TimeUtils

/**
 * Manager class for the floating timer overlay.
 * Handles showing, hiding, positioning, and updating the overlay.
 */
class OverlayManager(
    private val context: Context,
    private val onOpenMainApp: () -> Unit,
    private val onPositionSaved: (x: Int, y: Int) -> Unit,
    private val getSessionInfo: () -> String
) {

    private val windowManager: WindowManager =
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: TimerOverlayView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private val state = OverlayState()
    private val handler = Handler(Looper.getMainLooper())

    // Timer update interval
    private var timerRunnable: Runnable? = null
    private var sessionStartTime: Long = 0L
    private var previousDuration: Long = 0L

    /**
     * Check if the overlay permission is granted.
     *
     * @return true if permission is granted
     */
    fun hasOverlayPermission(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    /**
     * Request the overlay permission by opening settings.
     */
    fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            android.net.Uri.parse("package:${context.packageName}")
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Show the overlay.
     * Requires overlay permission to be granted.
     */
    fun show() {
        Log.d(TAG, "show() called")

        if (!hasOverlayPermission()) {
            Log.w(TAG, "No overlay permission, cannot show")
            return
        }

        if (state.isShowing) {
            Log.d(TAG, "Already showing, skipping")
            return
        }

        Log.d(TAG, "Creating overlay view")
        // Create overlay view
        overlayView = TimerOverlayView(context).apply {
            updateAppearance(state.size, state.opacity, state.theme)
            updateTime(state.currentDurationMs)
        }

        // Create layout params
        layoutParams = createLayoutParams().apply {
            x = state.positionX
            y = state.positionY
        }
        Log.d(TAG, "Layout params: x=${state.positionX}, y=${state.positionY}")

        // Set up touch listener
        val touchListener = OverlayTouchListener(
            context = context,
            windowManager = windowManager,
            layoutParams = layoutParams!!,
            onPositionChanged = { x, y ->
                state.updatePosition(x, y)
                onPositionSaved(x, y)
            },
            onTap = {
                onOpenMainApp()
            },
            getCurrentSessionInfo = getSessionInfo
        )
        overlayView?.setOnTouchListener(touchListener)

        // Add to window
        try {
            Log.d(TAG, "Adding view to WindowManager")
            windowManager.addView(overlayView, layoutParams)
            state.show()
            Log.d(TAG, "Overlay shown successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to add overlay view: ${e.message}", e)
        }
    }

    /**
     * Hide and remove the overlay.
     */
    fun hide() {
        if (!state.isShowing) {
            return
        }

        stopTimerUpdates()

        try {
            overlayView?.let {
                windowManager.removeView(it)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        overlayView = null
        layoutParams = null
        state.hide()
    }

    /**
     * Update the displayed time.
     *
     * @param durationMs The duration to display in milliseconds
     */
    fun updateTime(durationMs: Long) {
        state.updateTime(durationMs)
        overlayView?.updateTime(durationMs)
    }

    /**
     * Start the timer from the current time with accumulated previous duration.
     *
     * @param previousDurationMs Previously accumulated duration to add
     */
    fun startTimer(previousDurationMs: Long = 0L) {
        sessionStartTime = System.currentTimeMillis()
        previousDuration = previousDurationMs
        startTimerUpdates()
    }

    /**
     * Pause the timer updates.
     *
     * @return The current total duration
     */
    fun pauseTimer(): Long {
        stopTimerUpdates()
        return state.currentDurationMs
    }

    /**
     * Reset the timer to zero.
     */
    fun resetTimer() {
        stopTimerUpdates()
        sessionStartTime = 0L
        previousDuration = 0L
        updateTime(0L)
    }

    private fun startTimerUpdates() {
        stopTimerUpdates()

        timerRunnable = object : Runnable {
            override fun run() {
                if (state.isShowing) {
                    val elapsed = System.currentTimeMillis() - sessionStartTime
                    val totalDuration = previousDuration + elapsed
                    updateTime(totalDuration)
                    handler.postDelayed(this, 1000) // Update every second
                }
            }
        }
        handler.post(timerRunnable!!)
    }

    private fun stopTimerUpdates() {
        timerRunnable?.let {
            handler.removeCallbacks(it)
        }
        timerRunnable = null
    }

    /**
     * Update the overlay position.
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     */
    fun updatePosition(x: Int, y: Int) {
        state.updatePosition(x, y)

        if (state.isShowing && layoutParams != null) {
            layoutParams?.x = x
            layoutParams?.y = y

            try {
                windowManager.updateViewLayout(overlayView, layoutParams)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Update the overlay appearance.
     *
     * @param size The overlay size
     * @param opacity The opacity (0.25 to 1.0)
     * @param theme The theme setting
     */
    fun updateAppearance(size: OverlaySize, opacity: Float, theme: OverlayTheme) {
        state.updateAppearance(size, opacity, theme)
        overlayView?.updateAppearance(size, state.opacity, theme)
    }

    /**
     * Check if the overlay is currently showing.
     *
     * @return true if overlay is visible
     */
    fun isShowing(): Boolean = state.isShowing

    /**
     * Get the current overlay position.
     *
     * @return Pair of (x, y) coordinates
     */
    fun getPosition(): Pair<Int, Int> = Pair(state.positionX, state.positionY)

    /**
     * Handle configuration changes (e.g., dark mode toggle).
     */
    fun onConfigurationChanged(newConfig: Configuration) {
        // Refresh theme if using AUTO
        if (state.theme == OverlayTheme.AUTO) {
            overlayView?.refreshTheme()
        }
    }

    /**
     * Set the initial position from saved preferences.
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     */
    fun setInitialPosition(x: Int, y: Int) {
        state.updatePosition(x, y)
    }

    /**
     * Set the initial appearance from saved preferences.
     *
     * @param size The overlay size
     * @param opacity The opacity
     * @param theme The theme
     */
    fun setInitialAppearance(size: OverlaySize, opacity: Float, theme: OverlayTheme) {
        state.updateAppearance(size, opacity, theme)
    }

    /**
     * Clean up resources when the manager is no longer needed.
     */
    fun destroy() {
        hide()
        handler.removeCallbacksAndMessages(null)
    }

    private fun createLayoutParams(): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
    }

    companion object {
        private const val TAG = "OverlayManager"
    }
}
