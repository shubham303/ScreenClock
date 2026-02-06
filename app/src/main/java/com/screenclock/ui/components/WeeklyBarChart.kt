package com.screenclock.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.component.lineComponent
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.component.shape.Shapes
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import com.screenclock.data.model.DailySummary
import com.screenclock.ui.theme.ChartBarColor
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils
import java.util.concurrent.TimeUnit

/**
 * Weekly bar chart showing screen time for the last 7 days.
 */
@Composable
fun WeeklyBarChart(
    weeklyData: List<DailySummary>,
    weeklyAverage: Long,
    modifier: Modifier = Modifier,
    onBarClick: ((String) -> Unit)? = null
) {
    val chartEntryModelProducer = remember(weeklyData) {
        ChartEntryModelProducer(
            weeklyData.mapIndexed { index, summary ->
                entryOf(
                    x = index.toFloat(),
                    y = TimeUnit.MILLISECONDS.toMinutes(summary.totalDurationMs).toFloat()
                )
            }
        )
    }

    val dateLabels = remember(weeklyData) {
        weeklyData.map { TimeUtils.formatDateForDisplay(it.date) }
    }

    val bottomAxisValueFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
        dateLabels.getOrElse(value.toInt()) { "" }
    }

    val startAxisValueFormatter = AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
        val hours = value.toInt() / 60
        val minutes = value.toInt() % 60
        if (hours > 0) "${hours}h" else "${minutes}m"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        if (weeklyData.isNotEmpty()) {
            Chart(
                chart = columnChart(
                    columns = listOf(
                        lineComponent(
                            color = ChartBarColor,
                            thickness = 24.dp,
                            shape = Shapes.roundedCornerShape(topLeftPercent = 25, topRightPercent = 25)
                        )
                    )
                ),
                chartModelProducer = chartEntryModelProducer,
                startAxis = rememberStartAxis(
                    valueFormatter = startAxisValueFormatter
                ),
                bottomAxis = rememberBottomAxis(
                    valueFormatter = bottomAxisValueFormatter
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeeklyBarChartPreview() {
    ScreenClockTheme {
        WeeklyBarChart(
            weeklyData = listOf(
                DailySummary(date = "2024-01-09", totalDurationMs = 1800000),
                DailySummary(date = "2024-01-10", totalDurationMs = 2400000),
                DailySummary(date = "2024-01-11", totalDurationMs = 3600000),
                DailySummary(date = "2024-01-12", totalDurationMs = 1200000),
                DailySummary(date = "2024-01-13", totalDurationMs = 2700000),
                DailySummary(date = "2024-01-14", totalDurationMs = 4500000),
                DailySummary(date = "2024-01-15", totalDurationMs = 900000)
            ),
            weeklyAverage = 2442857
        )
    }
}
