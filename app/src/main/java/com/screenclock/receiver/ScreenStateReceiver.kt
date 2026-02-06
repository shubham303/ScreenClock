package com.screenclock.receiver

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import com.screenclock.service.TimerService

/**
 * Broadcast receiver for screen state changes.
 * Listens for SCREEN_ON, SCREEN_OFF, and USER_PRESENT broadcasts
 * to manage timer sessions.
 */
class ScreenStateReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "ScreenStateReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_ON -> {
                Log.d(TAG, "Screen turned ON")
                handleScreenOn(context)
            }
            Intent.ACTION_SCREEN_OFF -> {
                Log.d(TAG, "Screen turned OFF")
                handleScreenOff(context)
            }
            Intent.ACTION_USER_PRESENT -> {
                Log.d(TAG, "User present (device unlocked)")
                handleUserPresent(context)
            }
        }
    }

    /**
     * Handle screen on event.
     * If the device is not locked, start the timer.
     * If locked, wait for USER_PRESENT.
     */
    private fun handleScreenOn(context: Context) {
        // Check if device is locked
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager

        if (!keyguardManager.isKeyguardLocked) {
            // Device is unlocked, start timer
            startTimer(context)
        }
        // If locked, we wait for USER_PRESENT
    }

    /**
     * Handle screen off event.
     * Pause the timer regardless of lock state.
     */
    private fun handleScreenOff(context: Context) {
        Log.d(TAG, "handleScreenOff - calling pauseTimer")
        pauseTimer(context)
    }

    /**
     * Handle user present event (device unlocked).
     * Start the timer since user is now active.
     */
    private fun handleUserPresent(context: Context) {
        // User has unlocked the device, start timer
        startTimer(context)
    }

    /**
     * Start the timer via TimerService.
     */
    private fun startTimer(context: Context) {
        Log.d(TAG, "Starting timer...")
        val serviceIntent = Intent(context, TimerService::class.java).apply {
            action = TimerService.ACTION_START_TIMER
        }

        try {
            context.startForegroundService(serviceIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start timer service", e)
        }
    }

    /**
     * Pause the timer via TimerService.
     */
    private fun pauseTimer(context: Context) {
        Log.d(TAG, "Pausing timer...")
        val serviceIntent = Intent(context, TimerService::class.java).apply {
            action = TimerService.ACTION_PAUSE_TIMER
        }

        try {
            context.startService(serviceIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to pause timer service", e)
        }
    }

    /**
     * Check if the screen is currently on.
     */
    fun isScreenOn(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isInteractive
    }

    /**
     * Check if the device is currently unlocked.
     */
    fun isDeviceUnlocked(context: Context): Boolean {
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        return !keyguardManager.isKeyguardLocked
    }

    /**
     * Check if the device is in an active (screen on + unlocked) state.
     */
    fun isDeviceActive(context: Context): Boolean {
        return isScreenOn(context) && isDeviceUnlocked(context)
    }
}
