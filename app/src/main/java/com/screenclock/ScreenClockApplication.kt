package com.screenclock

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.screenclock.data.database.ScreenClockDatabase
import com.screenclock.data.repository.ScreenTimeRepository
import com.screenclock.data.repository.ScreenTimeRepositoryImpl

class ScreenClockApplication : Application() {

    val database: ScreenClockDatabase by lazy {
        ScreenClockDatabase.getInstance(this)
    }

    val screenTimeRepository: ScreenTimeRepository by lazy {
        ScreenTimeRepositoryImpl(
            sessionDao = database.sessionDao(),
            dailySummaryDao = database.dailySummaryDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
        }

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "screenclock_timer_channel"
        const val NOTIFICATION_ID = 1001

        @Volatile
        private var instance: ScreenClockApplication? = null

        fun getInstance(): ScreenClockApplication {
            return instance ?: throw IllegalStateException("Application not initialized")
        }
    }
}
