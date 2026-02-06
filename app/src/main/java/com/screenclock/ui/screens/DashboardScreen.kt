package com.screenclock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.screenclock.data.model.DailySummary
import com.screenclock.ui.components.CalendarHeatmap
import com.screenclock.ui.components.CompactHourlyChart
import com.screenclock.ui.components.StatCard
import com.screenclock.ui.components.StatCardCompact
import com.screenclock.ui.components.TimeDisplayCard
import com.screenclock.ui.components.WeeklyBarChart
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils
import com.screenclock.viewmodel.DashboardViewModel
import com.screenclock.viewmodel.DashboardViewType
import com.screenclock.viewmodel.DayComparison
import com.screenclock.viewmodel.LongestSessionInfo
import com.screenclock.viewmodel.PeakHour
import com.screenclock.viewmodel.WeeklyTrend

/**
 * Main Dashboard screen showing today's summary and weekly/monthly views.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onDayClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val todaySummary by viewModel.todaySummary.collectAsState()
    val weeklyData by viewModel.weeklyData.collectAsState()
    val weeklyAverage by viewModel.weeklyAverage.collectAsState()
    val monthlyData by viewModel.monthlyData.collectAsState()
    val monthlyTotal by viewModel.monthlyTotal.collectAsState()
    val monthlyAverage by viewModel.monthlyAverage.collectAsState()
    val selectedViewType by viewModel.selectedViewType.collectAsState()
    val hasActiveSession by viewModel.hasActiveSession.collectAsState()
    val currentSessionDuration by viewModel.currentSessionDuration.collectAsState()
    val todayHourlyBreakdown by viewModel.todayHourlyBreakdown.collectAsState()
    val todayPeakHour by viewModel.todayPeakHour.collectAsState()
    val weeklyTrend by viewModel.weeklyTrend.collectAsState()
    val todayLongestSession by viewModel.todayLongestSession.collectAsState()
    val dayComparison by viewModel.dayComparison.collectAsState()
    val peakUsageHours by viewModel.peakUsageHours.collectAsState()

    DashboardContent(
        todaySummary = todaySummary,
        weeklyData = weeklyData,
        weeklyAverage = weeklyAverage,
        weeklyTrend = weeklyTrend,
        monthlyData = monthlyData,
        monthlyTotal = monthlyTotal,
        monthlyAverage = monthlyAverage,
        selectedViewType = selectedViewType,
        hasActiveSession = hasActiveSession,
        currentSessionDuration = currentSessionDuration,
        todayHourlyBreakdown = todayHourlyBreakdown,
        todayPeakHour = todayPeakHour,
        todayLongestSession = todayLongestSession,
        dayComparison = dayComparison,
        peakUsageHours = peakUsageHours,
        onViewTypeChange = { viewModel.setViewType(it) },
        onDayClick = onDayClick,
        onSettingsClick = onSettingsClick,
        onStatisticsClick = onStatisticsClick,
        onRefresh = { viewModel.refresh() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardContent(
    todaySummary: DailySummary,
    weeklyData: List<DailySummary>,
    weeklyAverage: Long,
    weeklyTrend: WeeklyTrend,
    monthlyData: List<DailySummary>,
    monthlyTotal: Long,
    monthlyAverage: Long,
    selectedViewType: DashboardViewType,
    hasActiveSession: Boolean,
    currentSessionDuration: Long,
    todayHourlyBreakdown: Map<Int, Long>,
    todayPeakHour: Int?,
    todayLongestSession: LongestSessionInfo?,
    dayComparison: DayComparison?,
    peakUsageHours: List<PeakHour>,
    onViewTypeChange: (DashboardViewType) -> Unit,
    onDayClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onRefresh: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ScreenClock") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                    IconButton(onClick = onStatisticsClick) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Statistics"
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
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
                .padding(16.dp)
        ) {
            // Today's Summary Card
            TodaySummarySection(
                summary = todaySummary,
                hasActiveSession = hasActiveSession,
                currentSessionDuration = currentSessionDuration,
                longestSession = todayLongestSession,
                dayComparison = dayComparison,
                onTodayClick = { onDayClick(todaySummary.date) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Today's Hourly Breakdown
            TodayActivitySection(
                hourlyBreakdown = todayHourlyBreakdown,
                peakHour = todayPeakHour
            )

            Spacer(modifier = Modifier.height(24.dp))

            // View Type Tabs
            TabRow(
                selectedTabIndex = if (selectedViewType == DashboardViewType.WEEKLY) 0 else 1
            ) {
                Tab(
                    selected = selectedViewType == DashboardViewType.WEEKLY,
                    onClick = { onViewTypeChange(DashboardViewType.WEEKLY) },
                    text = { Text("Weekly") }
                )
                Tab(
                    selected = selectedViewType == DashboardViewType.MONTHLY,
                    onClick = { onViewTypeChange(DashboardViewType.MONTHLY) },
                    text = { Text("Monthly") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // View Content
            when (selectedViewType) {
                DashboardViewType.WEEKLY -> {
                    WeeklyViewSection(
                        weeklyData = weeklyData,
                        weeklyAverage = weeklyAverage,
                        weeklyTrend = weeklyTrend,
                        peakUsageHours = peakUsageHours,
                        onDayClick = onDayClick
                    )
                }
                DashboardViewType.MONTHLY -> {
                    MonthlyViewSection(
                        monthlyData = monthlyData,
                        monthlyTotal = monthlyTotal,
                        monthlyAverage = monthlyAverage,
                        onDayClick = onDayClick
                    )
                }
            }
        }
    }
}

@Composable
private fun TodaySummarySection(
    summary: DailySummary,
    hasActiveSession: Boolean,
    currentSessionDuration: Long,
    longestSession: LongestSessionInfo?,
    dayComparison: DayComparison?,
    onTodayClick: () -> Unit
) {
    val displayDuration = if (hasActiveSession) {
        summary.totalDurationMs + currentSessionDuration
    } else {
        summary.totalDurationMs
    }

    val subtitle = if (hasActiveSession) {
        "Active session: ${TimeUtils.formatDurationReadable(currentSessionDuration)}"
    } else {
        null
    }

    TimeDisplayCard(
        durationMs = displayDuration,
        label = "Today's Screen Time",
        isActive = hasActiveSession,
        subtitle = subtitle
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Summary stats row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCardCompact(
            label = "Sessions",
            value = summary.sessionCount.toString(),
            icon = Icons.Default.Timer,
            modifier = Modifier.weight(1f)
        )
        StatCardCompact(
            label = "Average",
            value = TimeUtils.formatDurationReadable(summary.averageSessionMs),
            modifier = Modifier.weight(1f)
        )
        StatCardCompact(
            label = "Longest",
            value = TimeUtils.formatDurationReadable(longestSession?.durationMs ?: summary.longestSessionMs),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TodayActivitySection(
    hourlyBreakdown: Map<Int, Long>,
    peakHour: Int?
) {
    Column {
        Text(
            text = "Today's Activity",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        CompactHourlyChart(
            hourlyBreakdown = hourlyBreakdown,
            peakHour = peakHour,
            modifier = Modifier.height(120.dp)
        )
    }
}

@Composable
private fun WeeklyViewSection(
    weeklyData: List<DailySummary>,
    weeklyAverage: Long,
    weeklyTrend: WeeklyTrend,
    peakUsageHours: List<PeakHour>,
    onDayClick: (String) -> Unit
) {
    Column {
        Text(
            text = "Last 7 Days",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        WeeklyBarChart(
            weeklyData = weeklyData,
            weeklyAverage = weeklyAverage,
            onBarClick = onDayClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                label = "Weekly Average",
                value = TimeUtils.formatDurationReadable(weeklyAverage),
                subtitle = "Tap any bar to see day details",
                modifier = Modifier.weight(1f)
            )
            if (weeklyTrend.hasData) {
                val trendSymbol = if (weeklyTrend.isIncreasing) "+" else "-"
                StatCard(
                    label = "vs Last Week",
                    value = "$trendSymbol${String.format("%.1f", weeklyTrend.percentChange)}%",
                    subtitle = if (weeklyTrend.isIncreasing) "More usage" else "Less usage",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Peak Usage Hours Card
        if (peakUsageHours.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            PeakHoursCard(peakUsageHours = peakUsageHours)
        }
    }
}

/**
 * Card displaying the top 3 peak usage hours aggregated across the week.
 */
@Composable
private fun PeakHoursCard(
    peakUsageHours: List<PeakHour>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Peak Hours",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Most active times this week",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            peakUsageHours.forEachIndexed { index, peakHour ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Rank indicator
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = when (index) {
                                0 -> MaterialTheme.colorScheme.primary
                                1 -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.tertiary
                            }
                        )
                        // Hour range
                        Text(
                            text = TimeUtils.formatHourRange12(peakHour.hour),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    // Total duration
                    Text(
                        text = TimeUtils.formatDurationReadable(peakHour.totalDurationMs),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyViewSection(
    monthlyData: List<DailySummary>,
    monthlyTotal: Long,
    monthlyAverage: Long,
    onDayClick: (String) -> Unit
) {
    Column {
        Text(
            text = "This Month",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        CalendarHeatmap(
            monthlyData = monthlyData,
            onDayClick = onDayClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                label = "Monthly Total",
                value = TimeUtils.formatDurationReadable(monthlyTotal),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "Daily Average",
                value = TimeUtils.formatDurationReadable(monthlyAverage),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardContentPreview() {
    ScreenClockTheme {
        DashboardContent(
            todaySummary = DailySummary(
                date = "2024-01-15",
                totalDurationMs = 7200000,
                sessionCount = 12,
                longestSessionMs = 1800000
            ),
            weeklyData = listOf(
                DailySummary(date = "2024-01-09", totalDurationMs = 1800000),
                DailySummary(date = "2024-01-10", totalDurationMs = 2400000),
                DailySummary(date = "2024-01-11", totalDurationMs = 3600000),
                DailySummary(date = "2024-01-12", totalDurationMs = 1200000),
                DailySummary(date = "2024-01-13", totalDurationMs = 2700000),
                DailySummary(date = "2024-01-14", totalDurationMs = 4500000),
                DailySummary(date = "2024-01-15", totalDurationMs = 7200000)
            ),
            weeklyAverage = 3342857,
            weeklyTrend = WeeklyTrend(12.5f, false, true),
            monthlyData = emptyList(),
            monthlyTotal = 0,
            monthlyAverage = 0,
            selectedViewType = DashboardViewType.WEEKLY,
            hasActiveSession = true,
            currentSessionDuration = 900000,
            todayHourlyBreakdown = mapOf(9 to 1800000L, 13 to 2400000L, 21 to 3600000L),
            todayPeakHour = 21,
            todayLongestSession = null,
            dayComparison = null,
            peakUsageHours = listOf(
                PeakHour(21, 8100000),
                PeakHour(13, 5400000),
                PeakHour(9, 3600000)
            ),
            onViewTypeChange = {},
            onDayClick = {},
            onSettingsClick = {},
            onStatisticsClick = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PeakHoursCardPreview() {
    ScreenClockTheme {
        PeakHoursCard(
            peakUsageHours = listOf(
                PeakHour(21, 8100000),  // 9 PM - 10 PM: 2h 15m
                PeakHour(13, 5400000),  // 1 PM - 2 PM: 1h 30m
                PeakHour(9, 3600000)    // 9 AM - 10 AM: 1h
            )
        )
    }
}
