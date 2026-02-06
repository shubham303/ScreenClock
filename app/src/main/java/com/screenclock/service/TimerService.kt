package com.screenclock.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.app.KeyguardManager
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.screenclock.R
import com.screenclock.ScreenClockApplication
import com.screenclock.data.model.NotificationStyle
import com.screenclock.data.model.UserPreferences
import com.screenclock.data.repository.PreferencesRepository
import com.screenclock.data.repository.SessionRepository
import com.screenclock.receiver.ScreenStateReceiver
import com.screenclock.ui.overlay.OverlayManager
import com.screenclock.util.TimeUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Foreground service that manages screen time tracking.
 * Handles session management, timer updates, and notification display.
 */
class TimerService : Service() {

    // Binder for local binding
    private val binder = LocalBinder()

    // Coroutine scope for background operations
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // Handler for timer updates
    private val handler = Handler(Looper.getMainLooper())

    // Timer state
    private var isTimerRunning = false
    private var sessionStartTime: Long = 0L

    // Current session duration state flow
    private val _currentSessionDuration = MutableStateFlow(0L)
    val currentSessionDuration: StateFlow<Long> = _currentSessionDuration.asStateFlow()

    // Today's total duration state flow
    private val _todayTotalDuration = MutableStateFlow(0L)
    val todayTotalDuration: StateFlow<Long> = _todayTotalDuration.asStateFlow()

    // Timer is active state
    private val _isTimerActive = MutableStateFlow(false)
    val isTimerActive: StateFlow<Boolean> = _isTimerActive.asStateFlow()

    // Repositories
    private lateinit var sessionRepository: SessionRepository
    private lateinit var preferencesRepository: PreferencesRepository

    // Screen state receiver
    private var screenStateReceiver: ScreenStateReceiver? = null

    // Overlay manager
    private var overlayManager: OverlayManager? = null

    // Current preferences
    private var currentPreferences: UserPreferences = UserPreferences()

    // Timer update callback
    private val timerUpdateRunnable = object : Runnable {
        override fun run() {
            if (isTimerRunning) {
                updateTimerState()
                handler.postDelayed(this, UPDATE_INTERVAL_MS)
            }
        }
    }

    // Callback interface for overlay updates
    interface TimerUpdateCallback {
        fun onTimerUpdate(sessionDuration: Long, todayTotal: Long)
    }

    private var timerUpdateCallback: TimerUpdateCallback? = null

    inner class LocalBinder : Binder() {
        fun getService(): TimerService = this@TimerService
    }

    override fun onCreate() {
        super.onCreate()

        // Initialize repositories
        val database = ScreenClockApplication.getInstance().database
        sessionRepository = SessionRepository(database.sessionDao(), database.dailySummaryDao())
        preferencesRepository = PreferencesRepository(this)

        // Observe preferences
        serviceScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                currentPreferences = prefs
                // Update overlay appearance when preferences change
                overlayManager?.updateAppearance(
                    prefs.overlaySize,
                    prefs.overlayOpacity,
                    prefs.overlayTheme
                )
            }
        }

        // Initialize overlay manager
        overlayManager = OverlayManager(
            context = this,
            onOpenMainApp = {
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            },
            onPositionSaved = { x, y ->
                serviceScope.launch {
                    preferencesRepository.updateOverlayPosition(x, y)
                }
            },
            getSessionInfo = {
                "Today: ${TimeUtils.formatDuration(_todayTotalDuration.value)}"
            }
        )

        // Register screen state receiver
        registerScreenStateReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: action=${intent?.action}")
        when (intent?.action) {
            ACTION_START_TIMER -> {
                Log.d(TAG, "Received ACTION_START_TIMER")
                startTimer()
            }
            ACTION_PAUSE_TIMER -> {
                Log.d(TAG, "Received ACTION_PAUSE_TIMER")
                pauseTimer()
            }
            ACTION_STOP_SERVICE -> {
                stopSelf()
            }
            else -> {
                Log.d(TAG, "Service started without action")
                // Service started without specific action, start foreground
                startForeground(
                    ScreenClockApplication.NOTIFICATION_ID,
                    createNotification(0L)
                )

                // Check if screen is on and device is unlocked, auto-start timer
                val deviceActive = isDeviceActive()
                Log.d(TAG, "Device active: $deviceActive")
                if (deviceActive) {
                    startTimer()
                }
            }
        }

        // Use START_STICKY to restart if killed
        return START_STICKY
    }

    /**
     * Check if the device is currently active (screen on + unlocked).
     */
    private fun isDeviceActive(): Boolean {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
        return powerManager.isInteractive && !keyguardManager.isKeyguardLocked
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onDestroy() {
        super.onDestroy()

        // Stop timer if running
        if (isTimerRunning) {
            pauseTimer()
        }

        // Hide and cleanup overlay
        overlayManager?.hide()
        overlayManager = null

        // Unregister receiver
        unregisterScreenStateReceiver()

        // Cancel coroutine scope
        serviceScope.cancel()

        // Remove callbacks
        handler.removeCallbacks(timerUpdateRunnable)
    }

    /**
     * Start the timer for a new session.
     */
    fun startTimer() {
        Log.d(TAG, "startTimer called, isTimerRunning=$isTimerRunning")
        if (isTimerRunning) return

        serviceScope.launch {
            // Get today's COMPLETED sessions total before starting new session
            // This ensures we only count saved sessions, not any stale active session
            val todayAccumulated = sessionRepository.getCompletedSessionsTotalForToday()
            Log.d(TAG, "Today's completed sessions total: $todayAccumulated ms")

            // Start a new session in the database with current time as start time
            sessionRepository.startSession()

            // Set sessionStartTime to current time for the new session
            // This ensures the timer starts fresh from 0 for this session
            sessionStartTime = TimeUtils.getCurrentTimeMs()
            Log.d(TAG, "New session started, sessionStartTime=$sessionStartTime")

            isTimerRunning = true
            _isTimerActive.value = true

            // Start the foreground service with notification
            startForeground(
                ScreenClockApplication.NOTIFICATION_ID,
                createNotification(todayAccumulated)
            )

            // Show overlay if enabled with today's accumulated time
            Log.d(TAG, "Overlay enabled: ${currentPreferences.overlayEnabled}")
            if (currentPreferences.overlayEnabled) {
                Log.d(TAG, "Showing overlay with initial time: $todayAccumulated ms")
                overlayManager?.updateTime(todayAccumulated)
                overlayManager?.show()
            }

            // Start timer updates
            handler.post(timerUpdateRunnable)
        }
    }

    /**
     * Pause the timer and end the current session.
     */
    fun pauseTimer() {
        Log.d(TAG, "pauseTimer called, isTimerRunning=$isTimerRunning")
        if (!isTimerRunning) {
            Log.d(TAG, "Timer not running, skipping pause")
            return
        }

        serviceScope.launch {
            Log.d(TAG, "Ending session and hiding overlay")
            // End the current session
            sessionRepository.endSession()

            isTimerRunning = false
            _isTimerActive.value = false

            // Hide overlay
            overlayManager?.hide()

            // Stop timer updates
            handler.removeCallbacks(timerUpdateRunnable)

            // Update notification to show paused state
            updateNotification(false)
            Log.d(TAG, "Timer paused successfully")
        }
    }

    /**
     * Get the current session duration in milliseconds.
     */
    fun getCurrentSessionDuration(): Long {
        return if (isTimerRunning) {
            TimeUtils.getCurrentTimeMs() - sessionStartTime
        } else {
            0L
        }
    }

    /**
     * Set callback for timer updates (used by overlay).
     */
    fun setTimerUpdateCallback(callback: TimerUpdateCallback?) {
        timerUpdateCallback = callback
    }

    /**
     * Update the timer state and notify observers.
     */
    private fun updateTimerState() {
        val sessionDuration = getCurrentSessionDuration()
        _currentSessionDuration.value = sessionDuration

        serviceScope.launch {
            // Get today's COMPLETED sessions total from database (excluding active session)
            // to avoid double-counting the current session
            val completedSessionsTotal = sessionRepository.getCompletedSessionsTotalForToday()
            // Add current session duration to get the real today's total
            val todayTotal = completedSessionsTotal + sessionDuration
            _todayTotalDuration.value = todayTotal

            // Update overlay with today's total (not just current session)
            overlayManager?.updateTime(todayTotal)

            // Update notification
            updateNotification(true)

            // Notify callback
            timerUpdateCallback?.onTimerUpdate(sessionDuration, todayTotal)
        }
    }

    /**
     * Create the foreground notification.
     */
    private fun createNotification(duration: Long): Notification {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationText = if (currentPreferences.notificationStyle == NotificationStyle.DETAILED) {
            getString(R.string.notification_text, TimeUtils.formatDuration(duration))
        } else {
            getString(R.string.notification_text_minimal)
        }

        return NotificationCompat.Builder(this, ScreenClockApplication.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(notificationText)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    /**
     * Update the notification with current timer state.
     */
    private fun updateNotification(isRunning: Boolean) {
        val duration = if (isRunning) getCurrentSessionDuration() else 0L
        val notification = createNotification(duration)

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.notify(ScreenClockApplication.NOTIFICATION_ID, notification)
    }

    /**
     * Register the screen state receiver.
     */
    private fun registerScreenStateReceiver() {
        if (screenStateReceiver == null) {
            screenStateReceiver = ScreenStateReceiver()
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            registerReceiver(screenStateReceiver, filter)
        }
    }

    /**
     * Unregister the screen state receiver.
     */
    private fun unregisterScreenStateReceiver() {
        screenStateReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: IllegalArgumentException) {
                // Receiver not registered
            }
            screenStateReceiver = null
        }
    }

    /**
     * Clean up old sessions based on retention policy.
     */
    fun cleanupOldSessions() {
        serviceScope.launch {
            val preferences = preferencesRepository.preferences.first()
            sessionRepository.deleteOldSessions(preferences.sessionRetentionDays)
        }
    }

    companion object {
        private const val TAG = "TimerService"

        const val ACTION_START_TIMER = "com.screenclock.action.START_TIMER"
        const val ACTION_PAUSE_TIMER = "com.screenclock.action.PAUSE_TIMER"
        const val ACTION_STOP_SERVICE = "com.screenclock.action.STOP_SERVICE"

        private const val UPDATE_INTERVAL_MS = 1000L // Update every second
    }
}
