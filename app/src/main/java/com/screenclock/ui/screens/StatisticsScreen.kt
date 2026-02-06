package com.screenclock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.screenclock.ui.components.StatCard
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils
import com.screenclock.viewmodel.StatisticsViewModel
import com.screenclock.viewmodel.UsageTrend

/**
 * Statistics screen showing trends, averages, and usage records.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit,
    viewModel: StatisticsViewModel = viewModel()
) {
    val allTimeAverage by viewModel.allTimeAverage.collectAsState()
    val sevenDayAverage by viewModel.sevenDayAverage.collectAsState()
    val thirtyDayAverage by viewModel.thirtyDayAverage.collectAsState()
    val bestDay by viewModel.bestDay.collectAsState()
    val worstDay by viewModel.worstDay.collectAsState()
    val currentStreak by viewModel.currentStreak.collectAsState()
    val usageTrend by viewModel.usageTrend.collectAsState()
    val totalDaysTracked by viewModel.totalDaysTracked.collectAsState()

    StatisticsContent(
        allTimeAverage = allTimeAverage,
        sevenDayAverage = sevenDayAverage,
        thirtyDayAverage = thirtyDayAverage,
        bestDay = bestDay,
        worstDay = worstDay,
        currentStreak = currentStreak,
        usageTrend = usageTrend,
        totalDaysTracked = totalDaysTracked,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatisticsContent(
    allTimeAverage: Long,
    sevenDayAverage: Long,
    thirtyDayAverage: Long,
    bestDay: Pair<String, Long>?,
    worstDay: Pair<String, Long>?,
    currentStreak: Int,
    usageTrend: UsageTrend,
    totalDaysTracked: Int,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Trend Card
            TrendCard(usageTrend = usageTrend)

            // Averages Section
            Text(
                text = "Averages",
                style = MaterialTheme.typography.titleMedium
            )

            StatCard(
                label = "All-Time Average",
                value = TimeUtils.formatDurationReadable(allTimeAverage),
                subtitle = "$totalDaysTracked days tracked",
                icon = Icons.Default.CalendarMonth
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "7-Day Average",
                    value = TimeUtils.formatDurationReadable(sevenDayAverage),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "30-Day Average",
                    value = TimeUtils.formatDurationReadable(thirtyDayAverage),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Records Section
            Text(
                text = "Records",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RecordCard(
                    label = "Best Day",
                    date = bestDay?.first,
                    duration = bestDay?.second,
                    icon = Icons.Default.EmojiEvents,
                    iconTint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                RecordCard(
                    label = "Worst Day",
                    date = worstDay?.first,
                    duration = worstDay?.second,
                    icon = Icons.Default.Warning,
                    iconTint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Streak Section (only show if streak tracking is enabled)
            if (currentStreak > 0) {
                Text(
                    text = "Streak",
                    style = MaterialTheme.typography.titleMedium
                )

                StreakCard(currentStreak = currentStreak)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TrendCard(usageTrend: UsageTrend) {
    val (icon, tint, text, bgColor) = when (usageTrend) {
        UsageTrend.DECREASING -> TrendInfo(
            icon = Icons.AutoMirrored.Filled.TrendingDown,
            tint = MaterialTheme.colorScheme.primary,
            text = "Your usage is trending down. Great job!",
            bgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
        UsageTrend.INCREASING -> TrendInfo(
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            tint = MaterialTheme.colorScheme.error,
            text = "Your usage is trending up. Consider setting a goal!",
            bgColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        )
        UsageTrend.STABLE -> TrendInfo(
            icon = Icons.Default.Remove,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            text = "Your usage is stable",
            bgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.size(12.dp))
            Column {
                Text(
                    text = "Usage Trend",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private data class TrendInfo(
    val icon: ImageVector,
    val tint: Color,
    val text: String,
    val bgColor: Color
)

@Composable
private fun RecordCard(
    label: String,
    date: String?,
    duration: Long?,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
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
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (date != null && duration != null) {
                Text(
                    text = TimeUtils.formatDurationReadable(duration),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = TimeUtils.formatDateForDisplay(date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "No data yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StreakCard(currentStreak: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.size(16.dp))
            Column {
                Text(
                    text = "$currentStreak day streak!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Consecutive days under your goal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsContentPreview() {
    ScreenClockTheme {
        StatisticsContent(
            allTimeAverage = 5400000,
            sevenDayAverage = 4800000,
            thirtyDayAverage = 5700000,
            bestDay = "2024-01-10" to 1800000,
            worstDay = "2024-01-05" to 10800000,
            currentStreak = 5,
            usageTrend = UsageTrend.DECREASING,
            totalDaysTracked = 45,
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsContentIncreasingPreview() {
    ScreenClockTheme {
        StatisticsContent(
            allTimeAverage = 5400000,
            sevenDayAverage = 7200000,
            thirtyDayAverage = 5400000,
            bestDay = null,
            worstDay = null,
            currentStreak = 0,
            usageTrend = UsageTrend.INCREASING,
            totalDaysTracked = 5,
            onNavigateBack = {}
        )
    }
}
