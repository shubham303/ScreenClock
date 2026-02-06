package com.screenclock.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.screenclock.R
import com.screenclock.data.model.NotificationStyle
import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme
import com.screenclock.data.model.UserPreferences
import com.screenclock.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onExportData: () -> Unit
) {
    val preferences by viewModel.preferences.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Overlay Settings Section
            SettingsSectionHeader(title = stringResource(R.string.overlay_settings))

            // Overlay Enabled
            SwitchSettingItem(
                title = stringResource(R.string.overlay_enabled),
                description = "Show floating timer when screen is on",
                checked = preferences.overlayEnabled,
                onCheckedChange = { viewModel.updateOverlayEnabled(it) }
            )

            // Overlay Size
            var showSizeDialog by remember { mutableStateOf(false) }
            ClickableSettingItem(
                title = stringResource(R.string.overlay_size),
                description = preferences.overlaySize.name.lowercase().replaceFirstChar { it.uppercase() },
                onClick = { showSizeDialog = true }
            )
            if (showSizeDialog) {
                OverlaySizeDialog(
                    currentSize = preferences.overlaySize,
                    onSizeSelected = {
                        viewModel.updateOverlaySize(it)
                        showSizeDialog = false
                    },
                    onDismiss = { showSizeDialog = false }
                )
            }

            // Overlay Opacity
            SliderSettingItem(
                title = stringResource(R.string.overlay_opacity),
                value = preferences.overlayOpacity,
                valueRange = 0.25f..1f,
                onValueChange = { viewModel.updateOverlayOpacity(it) },
                valueLabel = "${(preferences.overlayOpacity * 100).toInt()}%"
            )

            // Overlay Theme
            var showThemeDialog by remember { mutableStateOf(false) }
            ClickableSettingItem(
                title = stringResource(R.string.overlay_theme),
                description = preferences.overlayTheme.name.lowercase().replaceFirstChar { it.uppercase() },
                onClick = { showThemeDialog = true }
            )
            if (showThemeDialog) {
                OverlayThemeDialog(
                    currentTheme = preferences.overlayTheme,
                    onThemeSelected = {
                        viewModel.updateOverlayTheme(it)
                        showThemeDialog = false
                    },
                    onDismiss = { showThemeDialog = false }
                )
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Goals Section
            SettingsSectionHeader(title = stringResource(R.string.daily_goal))

            var showGoalDialog by remember { mutableStateOf(false) }
            ClickableSettingItem(
                title = stringResource(R.string.daily_goal),
                description = preferences.dailyGoalMs?.let { formatGoalDuration(it) }
                    ?: "Not set",
                onClick = { showGoalDialog = true }
            )
            if (showGoalDialog) {
                DailyGoalDialog(
                    currentGoalMs = preferences.dailyGoalMs,
                    onGoalSet = {
                        viewModel.updateDailyGoal(it)
                        showGoalDialog = false
                    },
                    onDismiss = { showGoalDialog = false }
                )
            }

            // Day Reset Time
            var showResetTimeDialog by remember { mutableStateOf(false) }
            ClickableSettingItem(
                title = stringResource(R.string.day_reset_time),
                description = formatResetTime(preferences.dayResetHour),
                onClick = { showResetTimeDialog = true }
            )
            if (showResetTimeDialog) {
                DayResetTimeDialog(
                    currentHour = preferences.dayResetHour,
                    onTimeSelected = {
                        viewModel.updateDayResetTime(it)
                        showResetTimeDialog = false
                    },
                    onDismiss = { showResetTimeDialog = false }
                )
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Notification Section
            SettingsSectionHeader(title = "Notifications")

            var showNotificationDialog by remember { mutableStateOf(false) }
            ClickableSettingItem(
                title = stringResource(R.string.notification_style),
                description = preferences.notificationStyle.name.lowercase().replaceFirstChar { it.uppercase() },
                onClick = { showNotificationDialog = true }
            )
            if (showNotificationDialog) {
                NotificationStyleDialog(
                    currentStyle = preferences.notificationStyle,
                    onStyleSelected = {
                        viewModel.updateNotificationStyle(it)
                        showNotificationDialog = false
                    },
                    onDismiss = { showNotificationDialog = false }
                )
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Data Management Section
            SettingsSectionHeader(title = stringResource(R.string.data_management))

            ClickableSettingItem(
                title = stringResource(R.string.export_data),
                description = stringResource(R.string.export_data_description),
                onClick = onExportData
            )

            // Session Retention
            var showRetentionDialog by remember { mutableStateOf(false) }
            ClickableSettingItem(
                title = stringResource(R.string.session_retention),
                description = stringResource(R.string.retention_days, preferences.sessionRetentionDays),
                onClick = { showRetentionDialog = true }
            )
            if (showRetentionDialog) {
                RetentionDialog(
                    currentDays = preferences.sessionRetentionDays,
                    onDaysSelected = {
                        viewModel.updateSessionRetention(it)
                        showRetentionDialog = false
                    },
                    onDismiss = { showRetentionDialog = false }
                )
            }

            // Clear All Data
            var showClearDataDialog by remember { mutableStateOf(false) }
            ClickableSettingItem(
                title = stringResource(R.string.clear_all_data),
                description = "Delete all screen time data",
                onClick = { showClearDataDialog = true },
                isDestructive = true
            )
            if (showClearDataDialog) {
                AlertDialog(
                    onDismissRequest = { showClearDataDialog = false },
                    title = { Text("Clear All Data?") },
                    text = { Text("This will permanently delete all your screen time history. This action cannot be undone.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.clearAllData()
                                showClearDataDialog = false
                            }
                        ) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearDataDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun SwitchSettingItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ClickableSettingItem(
    title: String,
    description: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SliderSettingItem(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    valueLabel: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun OverlaySizeDialog(
    currentSize: OverlaySize,
    onSizeSelected: (OverlaySize) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Overlay Size") },
        text = {
            Column {
                OverlaySize.entries.forEach { size ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSizeSelected(size) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = size == currentSize,
                            onClick = { onSizeSelected(size) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(size.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun OverlayThemeDialog(
    currentTheme: OverlayTheme,
    onThemeSelected: (OverlayTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Overlay Theme") },
        text = {
            Column {
                OverlayTheme.entries.forEach { theme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onThemeSelected(theme) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = theme == currentTheme,
                            onClick = { onThemeSelected(theme) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(theme.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun NotificationStyleDialog(
    currentStyle: NotificationStyle,
    onStyleSelected: (NotificationStyle) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notification Style") },
        text = {
            Column {
                NotificationStyle.entries.forEach { style ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStyleSelected(style) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = style == currentStyle,
                            onClick = { onStyleSelected(style) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(style.name.lowercase().replaceFirstChar { it.uppercase() })
                            Text(
                                text = if (style == NotificationStyle.MINIMAL)
                                    "Simple notification icon"
                                else
                                    "Shows current screen time",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DailyGoalDialog(
    currentGoalMs: Long?,
    onGoalSet: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    var hours by remember { mutableStateOf((currentGoalMs?.div(3600000) ?: 2).toInt()) }
    var minutes by remember { mutableStateOf(((currentGoalMs?.rem(3600000))?.div(60000) ?: 0).toInt()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Daily Goal") },
        text = {
            Column {
                Text("Set a target daily screen time", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hours", style = MaterialTheme.typography.labelMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (hours > 0) hours-- }) {
                                Icon(Icons.Default.Remove, "Decrease")
                            }
                            Text("$hours", style = MaterialTheme.typography.headlineMedium)
                            IconButton(onClick = { if (hours < 24) hours++ }) {
                                Icon(Icons.Default.Add, "Increase")
                            }
                        }
                    }
                    Text(":", style = MaterialTheme.typography.headlineMedium)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Minutes", style = MaterialTheme.typography.labelMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (minutes > 0) minutes -= 15 else { minutes = 45; if (hours > 0) hours-- } }) {
                                Icon(Icons.Default.Remove, "Decrease")
                            }
                            Text("${minutes.toString().padStart(2, '0')}", style = MaterialTheme.typography.headlineMedium)
                            IconButton(onClick = { if (minutes < 45) minutes += 15 else { minutes = 0; if (hours < 24) hours++ } }) {
                                Icon(Icons.Default.Add, "Increase")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val goalMs = (hours * 3600000L) + (minutes * 60000L)
                    onGoalSet(if (goalMs > 0) goalMs else null)
                }
            ) {
                Text("Set Goal")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onGoalSet(null) }) {
                    Text("Remove Goal")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun DayResetTimeDialog(
    currentHour: Int,
    onTimeSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val hours = listOf(0, 1, 2, 3, 4, 5, 6)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Day Reset Time") },
        text = {
            Column {
                Text(
                    "When should the daily counter reset? Useful for night owls who stay up past midnight.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                hours.forEach { hour ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTimeSelected(hour) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = hour == currentHour,
                            onClick = { onTimeSelected(hour) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(formatResetTime(hour))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun RetentionDialog(
    currentDays: Int,
    onDaysSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(30, 60, 90, 180, 365)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Session Retention") },
        text = {
            Column {
                Text(
                    "How long to keep detailed session data. Daily summaries are kept indefinitely.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                options.forEach { days ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDaysSelected(days) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = days == currentDays,
                            onClick = { onDaysSelected(days) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("$days days")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun formatGoalDuration(ms: Long): String {
    val hours = ms / 3600000
    val minutes = (ms % 3600000) / 60000
    return if (minutes > 0) "${hours}h ${minutes}m" else "${hours}h"
}

private fun formatResetTime(hour: Int): String {
    return when (hour) {
        0 -> "Midnight (12:00 AM)"
        else -> "$hour:00 AM"
    }
}
