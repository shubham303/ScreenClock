package com.screenclock.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.IBinder
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.screenclock.ScreenClockApplication
import com.screenclock.data.repository.PreferencesRepository
import com.screenclock.data.repository.ScreenTimeRepository
import com.screenclock.data.repository.SessionRepository
import com.screenclock.service.TimerService
import com.screenclock.ui.navigation.Screen
import com.screenclock.ui.navigation.ScreenClockNavGraph
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * Main activity for the ScreenClock app.
 * Handles UI display, navigation, and service binding.
 */
class MainActivity : ComponentActivity() {

    private var timerService: TimerService? = null
    private var isServiceBound = false

    private lateinit var sessionRepository: SessionRepository
    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var screenTimeRepository: ScreenTimeRepository

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as TimerService.LocalBinder
            timerService = binder.getService()
            isServiceBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            timerService = null
            isServiceBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as ScreenClockApplication
        sessionRepository = SessionRepository(
            app.database.sessionDao(),
            app.database.dailySummaryDao()
        )
        preferencesRepository = PreferencesRepository(this)
        screenTimeRepository = app.screenTimeRepository

        setContent {
            ScreenClockTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainContent()
                }
            }
        }
    }

    @Composable
    private fun MainContent() {
        val navController = rememberNavController()
        var hasOverlayPermission by remember { mutableStateOf(checkOverlayPermission()) }
        var hasCompletedOnboarding by remember { mutableStateOf(false) }

        // Create SettingsViewModel
        val settingsViewModel = remember {
            SettingsViewModel(preferencesRepository, sessionRepository)
        }

        // Check onboarding status
        LaunchedEffect(Unit) {
            hasCompletedOnboarding = preferencesRepository.preferences.first().hasCompletedOnboarding

            // Start service if onboarding complete and has permission
            if (hasCompletedOnboarding && hasOverlayPermission) {
                startTimerService()
            }
        }

        // Recheck permission when activity resumes
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    hasOverlayPermission = checkOverlayPermission()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        val startDestination = if (hasCompletedOnboarding) {
            Screen.Dashboard.route
        } else {
            Screen.Onboarding.route
        }

        ScreenClockNavGraph(
            navController = navController,
            settingsViewModel = settingsViewModel,
            screenTimeRepository = screenTimeRepository,
            startDestination = startDestination,
            hasOverlayPermission = hasOverlayPermission,
            onRequestOverlayPermission = {
                requestOverlayPermission()
            },
            onOnboardingComplete = {
                lifecycleScope.launch {
                    preferencesRepository.updateHasCompletedOnboarding(true)
                    hasCompletedOnboarding = true
                    startTimerService()
                }
            },
            onExportData = {
                exportDataToCsv()
            }
        )
    }

    override fun onResume() {
        super.onResume()
        // Recreate to update permission state
        // This is a simple approach - could use LiveData/Flow for better UX
    }

    override fun onStart() {
        super.onStart()
        bindTimerService()
    }

    override fun onStop() {
        super.onStop()
        unbindTimerService()
    }

    private fun checkOverlayPermission(): Boolean {
        return Settings.canDrawOverlays(this)
    }

    private fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun startTimerService() {
        if (checkOverlayPermission()) {
            val intent = Intent(this, TimerService::class.java)
            startForegroundService(intent)
        }
    }

    private fun bindTimerService() {
        val intent = Intent(this, TimerService::class.java)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun unbindTimerService() {
        if (isServiceBound) {
            unbindService(serviceConnection)
            isServiceBound = false
        }
    }

    fun exportDataToCsv() {
        lifecycleScope.launch {
            try {
                val summaries = sessionRepository.getAllDailySummaries()
                val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)
                val fileName = "screenclock_export_${dateFormat.format(Date())}.csv"

                val downloadsDir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
                val file = File(downloadsDir, fileName)

                FileWriter(file).use { writer ->
                    writer.append("Date,Total Duration (ms),Total Duration (readable),Sessions,Longest Session (ms),Average Session (ms)\n")
                    summaries.forEach { summary ->
                        val hours = summary.totalDurationMs / 3600000
                        val minutes = (summary.totalDurationMs % 3600000) / 60000
                        val readable = "${hours}h ${minutes}m"
                        writer.append("${summary.date},${summary.totalDurationMs},$readable,${summary.sessionCount},${summary.longestSessionMs},${summary.averageSessionMs}\n")
                    }
                }

                Toast.makeText(this@MainActivity, "Exported to Downloads/$fileName", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
