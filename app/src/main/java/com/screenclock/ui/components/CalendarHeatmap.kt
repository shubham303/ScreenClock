package com.screenclock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.screenclock.data.model.DailySummary
import com.screenclock.ui.theme.HeatmapHigh
import com.screenclock.ui.theme.HeatmapLow
import com.screenclock.ui.theme.HeatmapMedium
import com.screenclock.ui.theme.HeatmapMediumHigh
import com.screenclock.ui.theme.HeatmapMediumLow
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils
import java.util.Calendar

/**
 * Calendar heatmap showing screen time intensity for a month.
 * Darker colors indicate higher screen time.
 */
@Composable
fun CalendarHeatmap(
    monthlyData: List<DailySummary>,
    modifier: Modifier = Modifier,
    onDayClick: ((String) -> Unit)? = null
) {
    val dataMap = remember(monthlyData) {
        monthlyData.associateBy { it.date }
    }

    val maxDuration = remember(monthlyData) {
        monthlyData.maxOfOrNull { it.totalDurationMs } ?: 1L
    }

    // Get current month's calendar info
    val calendar = remember { Calendar.getInstance() }
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)

    // Get first day of month and total days
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1 // 0-indexed
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val dayNames = listOf("S", "M", "T", "W", "T", "F", "S")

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
            // Month header
            Text(
                text = "${getMonthName(currentMonth)} $currentYear",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Day of week headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                dayNames.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar grid
            var dayCounter = 1
            val totalWeeks = (firstDayOfWeek + daysInMonth + 6) / 7

            repeat(totalWeeks) { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(7) { dayOfWeek ->
                        val cellIndex = week * 7 + dayOfWeek

                        if (cellIndex < firstDayOfWeek || dayCounter > daysInMonth) {
                            // Empty cell
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                            )
                        } else {
                            val day = dayCounter
                            val dateString = String.format(
                                "%04d-%02d-%02d",
                                currentYear,
                                currentMonth + 1,
                                day
                            )
                            val summary = dataMap[dateString]
                            val intensity = if (summary != null && maxDuration > 0) {
                                (summary.totalDurationMs.toFloat() / maxDuration).coerceIn(0f, 1f)
                            } else {
                                0f
                            }

                            CalendarDayCell(
                                day = day,
                                intensity = intensity,
                                modifier = Modifier.weight(1f),
                                onClick = { onDayClick?.invoke(dateString) }
                            )

                            dayCounter++
                        }
                    }
                }
            }

            // Legend
            Spacer(modifier = Modifier.height(16.dp))
            HeatmapLegend()
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    intensity: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val backgroundColor = getHeatmapColor(intensity)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (intensity > 0.5f) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun HeatmapLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Less",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp)
        )

        listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { intensity ->
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(getHeatmapColor(intensity))
            )
            Spacer(modifier = Modifier.size(4.dp))
        }

        Text(
            text = "More",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

private fun getHeatmapColor(intensity: Float): Color {
    return when {
        intensity <= 0f -> HeatmapLow.copy(alpha = 0.3f)
        intensity < 0.25f -> HeatmapLow
        intensity < 0.5f -> HeatmapMediumLow
        intensity < 0.75f -> HeatmapMedium
        intensity < 0.9f -> HeatmapMediumHigh
        else -> HeatmapHigh
    }
}

private fun getMonthName(month: Int): String {
    return listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    ).getOrElse(month) { "" }
}

@Preview(showBackground = true)
@Composable
private fun CalendarHeatmapPreview() {
    ScreenClockTheme {
        CalendarHeatmap(
            monthlyData = (1..30).map { day ->
                DailySummary(
                    date = "2024-01-${day.toString().padStart(2, '0')}",
                    totalDurationMs = (day * 100000L)
                )
            }
        )
    }
}
