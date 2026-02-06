package com.screenclock.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.screenclock.service.TimerService

/**
 * Broadcast receiver that starts the TimerService after device boot.
 * Ensures screen time tracking resumes after device restart.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootCompletedReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON" -> {
                Log.d(TAG, "Boot completed, starting TimerService")
                startTimerService(context)
            }
        }
    }

    /**
     * Start the TimerService after boot.
     * The service will register for screen state broadcasts and
     * handle starting/stopping the timer appropriately.
     */
    private fun startTimerService(context: Context) {
        try {
            val serviceIntent = Intent(context, TimerService::class.java)
            context.startForegroundService(serviceIntent)
            Log.d(TAG, "TimerService started successfully after boot")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start TimerService after boot", e)
        }
    }
}
