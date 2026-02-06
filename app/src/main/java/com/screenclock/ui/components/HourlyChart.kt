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
 * 24-hour breakdown chart showing screen time per hour.
 * Highlights the peak usage hour.
 */
@Composable
fun HourlyChart(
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
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Hourly Breakdown",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Chart area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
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

                    HourBar(
                        hour = hour,
                        heightRatio = heightRatio,
                        isPeak = isPeak,
                        duration = duration,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hour labels (every 4 hours)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(0, 4, 8, 12, 16, 20, 23).forEach { hour ->
                    Text(
                        text = String.format("%02d:00", hour),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Peak hour info
            if (peakHour != null && hourlyBreakdown.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                val peakDuration = hourlyBreakdown.getOrDefault(peakHour, 0L)
                Text(
                    text = "Peak: ${String.format("%02d:00", peakHour)} - ${TimeUtils.formatDurationReadable(peakDuration)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun HourBar(
    hour: Int,
    heightRatio: Float,
    isPeak: Boolean,
    duration: Long,
    modifier: Modifier = Modifier
) {
    val barColor = if (isPeak) ChartBarColor else ChartBarColorLight
    val minHeight = 4.dp
    val maxHeight = 100.dp
    val barHeight = if (heightRatio > 0) {
        (maxHeight.value * heightRatio).dp.coerceAtLeast(minHeight)
    } else {
        minHeight
    }

    Column(
        modifier = modifier.padding(horizontal = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(barHeight)
                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                .background(
                    if (duration > 0) barColor
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HourlyChartPreview() {
    ScreenClockTheme {
        HourlyChart(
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
            peakHour = 14
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HourlyChartEmptyPreview() {
    ScreenClockTheme {
        HourlyChart(
            hourlyBreakdown = emptyMap(),
            peakHour = null
        )
    }
}
