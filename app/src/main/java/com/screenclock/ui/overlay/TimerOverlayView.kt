package com.screenclock.ui.overlay

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.screenclock.R
import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme
import com.screenclock.util.TimeUtils

/**
 * Custom view for the floating timer overlay.
 * Displays the current session time in a pill-shaped badge.
 */
class TimerOverlayView(context: Context) : FrameLayout(context) {

    private val timeTextView: TextView
    private val cardView: CardView
    private val themeHelper = OverlayThemeHelper()

    private var currentSize: OverlaySize = OverlaySize.MEDIUM
    private var currentOpacity: Float = 0.75f
    private var currentTheme: OverlayTheme = OverlayTheme.DARK

    init {
        // Inflate the layout
        val inflater = LayoutInflater.from(context)
        inflater.inflate(R.layout.overlay_timer, this, true)

        cardView = findViewById(R.id.overlay_card)
        timeTextView = findViewById(R.id.time_text)

        // Apply default appearance
        applyAppearance()
    }

    /**
     * Update the displayed time.
     *
     * @param durationMs The duration to display in milliseconds
     */
    fun updateTime(durationMs: Long) {
        timeTextView.text = TimeUtils.formatDuration(durationMs)
    }

    /**
     * Update the overlay appearance settings.
     *
     * @param size The overlay size
     * @param opacity The opacity (0.25 to 1.0)
     * @param theme The theme setting
     */
    fun updateAppearance(size: OverlaySize, opacity: Float, theme: OverlayTheme) {
        currentSize = size
        currentOpacity = OverlayViewHelper.validateOpacity(opacity)
        currentTheme = theme
        applyAppearance()
    }

    private fun applyAppearance() {
        applySize()
        applyTheme()
        applyOpacity()
    }

    private fun applySize() {
        // Scale text size
        val scaledTextSize = OverlayViewHelper.getScaledTextSize(currentSize)
        timeTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, scaledTextSize)

        // Scale padding
        val horizontalPadding = dpToPx(OverlayViewHelper.getScaledHorizontalPadding(currentSize))
        val verticalPadding = dpToPx(OverlayViewHelper.getScaledVerticalPadding(currentSize))
        timeTextView.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding)

        // Scale corner radius
        val cornerRadius = dpToPx(OverlayViewHelper.getScaledCornerRadius(currentSize)).toFloat()
        cardView.radius = cornerRadius
    }

    private fun applyTheme() {
        val isDarkMode = themeHelper.isSystemInDarkMode(context)
        val backgroundColor = themeHelper.getBackgroundColor(currentTheme, isDarkMode)
        val textColor = themeHelper.getTextColor(currentTheme, isDarkMode)

        cardView.setCardBackgroundColor(backgroundColor)
        timeTextView.setTextColor(textColor)
    }

    private fun applyOpacity() {
        // Apply opacity to the entire view
        alpha = currentOpacity
    }

    /**
     * Get the current theme for external use.
     */
    fun getCurrentTheme(): OverlayTheme = currentTheme

    /**
     * Refresh theme colors (e.g., when system dark mode changes).
     */
    fun refreshTheme() {
        applyTheme()
    }

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        ).toInt()
    }

    companion object {
        /**
         * Create a new TimerOverlayView with the given appearance settings.
         */
        fun create(
            context: Context,
            size: OverlaySize = OverlaySize.MEDIUM,
            opacity: Float = 0.75f,
            theme: OverlayTheme = OverlayTheme.DARK
        ): TimerOverlayView {
            return TimerOverlayView(context).apply {
                updateAppearance(size, opacity, theme)
            }
        }
    }
}
