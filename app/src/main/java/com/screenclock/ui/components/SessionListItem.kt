package com.screenclock.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.screenclock.data.model.Session
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils

/**
 * List item component for displaying a single session.
 * Shows start time, end time, and duration.
 */
@Composable
fun SessionListItem(
    session: Session,
    modifier: Modifier = Modifier,
    isPeakHour: Boolean = false
) {
    val startTimeFormatted = TimeUtils.formatTime(session.startTime)
    val endTimeFormatted = session.endTime?.let { TimeUtils.formatTime(it) } ?: "Active"
    val durationFormatted = if (session.isActive) {
        "In progress..."
    } else {
        TimeUtils.formatDurationReadable(session.durationMs)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isPeakHour) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPeakHour) 2.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Time range column
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start time",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = startTimeFormatted,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (session.isActive) Icons.Default.AccessTime else Icons.Default.Stop,
                        contentDescription = "End time",
                        tint = if (session.isActive) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = endTimeFormatted,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (session.isActive) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            // Duration
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = durationFormatted,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isPeakHour) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (isPeakHour) {
                    Text(
                        text = "Peak session",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/**
 * Idle gap indicator between sessions.
 */
@Composable
fun IdleGapIndicator(
    startTime: Long,
    endTime: Long,
    modifier: Modifier = Modifier
) {
    val duration = endTime - startTime
    val startFormatted = TimeUtils.formatTime(startTime)
    val endFormatted = TimeUtils.formatTime(endTime)
    val durationFormatted = TimeUtils.formatDurationReadable(duration)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Divider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Text(
            text = "$durationFormatted idle",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Divider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionListItemPreview() {
    ScreenClockTheme {
        SessionListItem(
            session = Session(
                id = 1,
                startTime = 1705312800000,
                endTime = 1705316400000,
                durationMs = 3600000,
                date = "2024-01-15"
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionListItemPeakPreview() {
    ScreenClockTheme {
        SessionListItem(
            session = Session(
                id = 1,
                startTime = 1705312800000,
                endTime = 1705316400000,
                durationMs = 3600000,
                date = "2024-01-15"
            ),
            isPeakHour = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionListItemActivePreview() {
    ScreenClockTheme {
        SessionListItem(
            session = Session(
                id = 1,
                startTime = System.currentTimeMillis() - 300000,
                endTime = null,
                durationMs = 0,
                date = "2024-01-15"
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IdleGapIndicatorPreview() {
    ScreenClockTheme {
        IdleGapIndicator(
            startTime = 1705316400000,
            endTime = 1705327200000
        )
    }
}
