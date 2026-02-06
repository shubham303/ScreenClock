package com.screenclock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.screenclock.ui.theme.ChartBarColor
import com.screenclock.ui.theme.ChartBarColorLight
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils

/**
 * Compact 24-hour breakdown chart showing screen time per hour.
 * Designed to be smaller and fit on the dashboard.
 * Highlights the peak usage hour.
 */
@Composable
fun CompactHourlyChart(
    hourlyBreakdown: Map<Int, Long>,
    peakHour: Int?,
    modifier: Modifier = Modifier
) {
    val maxDuration = remember(hourlyBreakdown) {
        hourlyBreakdown.values.maxOrNull() ?: 1L
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Chart area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                (0..23).forEach { hour ->
                    val duration = hourlyBreakdown.getOrDefault(hour, 0L)
                    val heightRatio = if (maxDuration > 0) {
                        (duration.toFloat() / maxDuration).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val isPeak = hour == peakHour

                    CompactHourBar(
                        heightRatio = heightRatio,
                        isPeak = isPeak,
                        duration = duration,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Hour labels (every 6 hours for compact view)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(0, 6, 12, 18, 23).forEach { hour ->
                    Text(
                        text = String.format("%02d", hour),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Peak hour info
            if (peakHour != null && hourlyBreakdown.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                val peakDuration = hourlyBreakdown.getOrDefault(peakHour, 0L)
                Text(
                    text = "Peak: ${String.format("%02d:00", peakHour)} - ${TimeUtils.formatDurationReadable(peakDuration)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CompactHourBar(
    heightRatio: Float,
    isPeak: Boolean,
    duration: Long,
    modifier: Modifier = Modifier
) {
    val barColor = if (isPeak) ChartBarColor else ChartBarColorLight
    val minHeight = 2.dp
    val maxHeight = 70.dp
    val barHeight = if (heightRatio > 0) {
        (maxHeight.value * heightRatio).dp.coerceAtLeast(minHeight)
    } else {
        minHeight
    }

    Column(
        modifier = modifier.padding(horizontal = 0.5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(barHeight)
                .clip(RoundedCornerShape(topStart = 1.dp, topEnd = 1.dp))
                .background(
                    if (duration > 0) barColor
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CompactHourlyChartPreview() {
    ScreenClockTheme {
        CompactHourlyChart(
            hourlyBreakdown = mapOf(
                8 to 900000,
                9 to 1800000,
                10 to 2700000,
                11 to 1200000,
                12 to 600000,
                14 to 3600000,
                15 to 2400000,
                18 to 1800000,
                19 to 1200000,
                21 to 900000,
                22 to 1500000
            ),
            peakHour = 14,
            modifier = Modifier.height(120.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CompactHourlyChartEmptyPreview() {
    ScreenClockTheme {
        CompactHourlyChart(
            hourlyBreakdown = emptyMap(),
            peakHour = null,
            modifier = Modifier.height(120.dp)
        )
    }
}
