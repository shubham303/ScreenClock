package com.screenclock.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings

/**
 * Helper class for managing battery optimization exemption.
 * ScreenClock needs to run continuously, so requesting exemption
 * from battery optimization helps ensure the service isn't killed.
 */
object BatteryOptimizationHelper {

    /**
     * Check if the app is exempted from battery optimizations.
     *
     * @param context Application context
     * @return true if the app is ignoring battery optimizations
     */
    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Create an intent to request battery optimization exemption.
     * This opens the system settings for battery optimization for this app.
     *
     * @param context Application context
     * @return Intent to open battery optimization settings
     */
    fun createBatteryOptimizationIntent(context: Context): Intent {
        return Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    }

    /**
     * Create an intent to open battery optimization settings.
     * This is a fallback if the direct request fails.
     *
     * @return Intent to open battery optimization settings
     */
    fun createBatterySettingsIntent(): Intent {
        return Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    }

    /**
     * Request battery optimization exemption.
     * Shows a dialog to the user asking them to allow the app
     * to run in the background without being optimized.
     *
     * @param context Activity context (needed to start activity)
     */
    fun requestBatteryOptimizationExemption(context: Context) {
        try {
            context.startActivity(createBatteryOptimizationIntent(context))
        } catch (e: Exception) {
            // Fallback to general battery settings if direct request fails
            try {
                context.startActivity(createBatterySettingsIntent())
            } catch (e2: Exception) {
                // If both fail, silently ignore - some devices don't support this
            }
        }
    }
}
