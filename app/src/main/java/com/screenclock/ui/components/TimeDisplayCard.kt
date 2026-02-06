package com.screenclock.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.screenclock.ui.theme.ScreenClockTheme
import com.screenclock.util.TimeUtils

/**
 * Large time display card for showing prominent duration.
 * Used for today's total screen time on the dashboard.
 */
@Composable
fun TimeDisplayCard(
    durationMs: Long,
    label: String,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    subtitle: String? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isActive) 4.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = TimeUtils.formatDurationReadable(durationMs),
                style = MaterialTheme.typography.displayMedium,
                color = if (isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            subtitle?.let { subtitleText ->
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TimeDisplayCardPreview() {
    ScreenClockTheme {
        TimeDisplayCard(
            durationMs = 7200000, // 2 hours
            label = "Today's Screen Time",
            subtitle = "Active session: 15m"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TimeDisplayCardActivePreview() {
    ScreenClockTheme {
        TimeDisplayCard(
            durationMs = 7200000,
            label = "Today's Screen Time",
            isActive = true,
            subtitle = "Currently active"
        )
    }
}
