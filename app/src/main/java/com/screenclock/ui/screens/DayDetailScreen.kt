package com.screenclock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import com.screenclock.ui.components.HourlyChart
import com.screenclock.ui.components.IdleGapIndicator
import com.screenclock.ui.components.SessionListItem
import com.screenclock.ui.components.StatCard
import com.screenclock.ui.components.TimeDisplayCard
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils
import com.screenclock.viewmodel.DayDetailViewModel

/**
 * Detailed view for a specific day showing hourly breakdown and session list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    date: String,
    onNavigateBack: () -> Unit,
    viewModel: DayDetailViewModel = viewModel()
) {
    LaunchedEffect(date) {
        viewModel.loadDay(date)
    }

    val daySummary by viewModel.daySummary.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val hourlyBreakdown by viewModel.hourlyBreakdown.collectAsState()
    val peakHour by viewModel.peakHour.collectAsState()
    val idleGaps by viewModel.idleGaps.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    DayDetailContent(
        date = date,
        summary = daySummary,
        sessions = sessions,
        hourlyBreakdown = hourlyBreakdown,
        peakHour = peakHour,
        idleGaps = idleGaps,
        isLoading = isLoading,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayDetailContent(
    date: String,
    summary: DailySummary?,
    sessions: List<Session>,
    hourlyBreakdown: Map<Int, Long>,
    peakHour: Int?,
    idleGaps: List<Pair<Long, Long>>,
    isLoading: Boolean,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(TimeUtils.formatDateFull(date))
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (summary == null && sessions.isEmpty()) {
            // No data for this day
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TimerOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    text = "No screen time data for this day",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Day Summary
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    DaySummarySection(summary = summary)
                }

                // Hourly Breakdown Chart
                item {
                    HourlyChart(
                        hourlyBreakdown = hourlyBreakdown,
                        peakHour = peakHour
                    )
                }

                // Sessions Header
                item {
                    Text(
                        text = "Sessions (${sessions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Sessions List with Idle Gaps
                items(sessions.sortedBy { it.startTime }) { session ->
                    val sessionStartHour = TimeUtils.getHourOfDay(session.startTime)
                    val isPeak = sessionStartHour == peakHour

                    SessionListItem(
                        session = session,
                        isPeakHour = isPeak
                    )

                    // Show idle gap after this session if applicable
                    val gap = idleGaps.find { it.first == session.endTime }
                    if (gap != null) {
                        IdleGapIndicator(
                            startTime = gap.first,
                            endTime = gap.second
                        )
                    }
                }

                // Bottom spacing
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun DaySummarySection(summary: DailySummary?) {
    if (summary == null) return

    TimeDisplayCard(
        durationMs = summary.totalDurationMs,
        label = "Total Screen Time"
    )

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            label = "Sessions",
            value = summary.sessionCount.toString(),
            icon = Icons.Default.Timer,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Avg Duration",
            value = TimeUtils.formatDurationReadable(summary.averageSessionMs),
            icon = Icons.Default.AccessTime,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (summary.firstSessionStart != null && summary.lastSessionEnd != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                label = "First Session",
                value = TimeUtils.formatTime(summary.firstSessionStart),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "Last Session",
                value = TimeUtils.formatTime(summary.lastSessionEnd),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DayDetailContentPreview() {
    ScreenClockTheme {
        DayDetailContent(
            date = "2024-01-15",
            summary = DailySummary(
                date = "2024-01-15",
                totalDurationMs = 7200000,
                sessionCount = 5,
                longestSessionMs = 1800000,
                firstSessionStart = 1705312800000,
                lastSessionEnd = 1705359600000
            ),
            sessions = listOf(
                Session(id = 1, startTime = 1705312800000, endTime = 1705316400000, durationMs = 3600000, date = "2024-01-15"),
                Session(id = 2, startTime = 1705327200000, endTime = 1705330800000, durationMs = 3600000, date = "2024-01-15")
            ),
            hourlyBreakdown = mapOf(10 to 3600000L, 14 to 3600000L),
            peakHour = 14,
            idleGaps = listOf(1705316400000L to 1705327200000L),
            isLoading = false,
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DayDetailContentEmptyPreview() {
    ScreenClockTheme {
        DayDetailContent(
            date = "2024-01-15",
            summary = null,
            sessions = emptyList(),
            hourlyBreakdown = emptyMap(),
            peakHour = null,
            idleGaps = emptyList(),
            isLoading = false,
            onNavigateBack = {}
        )
    }
}
