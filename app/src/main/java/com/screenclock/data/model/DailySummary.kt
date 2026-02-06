package com.screenclock.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Aggregated daily summary of screen time usage.
 * This is a materialized view that gets updated when sessions are completed.
 */
@Entity(tableName = "daily_summaries")
data class DailySummary(
    @PrimaryKey
    @ColumnInfo(name = "date")
    val date: String, // YYYY-MM-DD format

    @ColumnInfo(name = "total_duration_ms")
    val totalDurationMs: Long = 0,

    @ColumnInfo(name = "session_count")
    val sessionCount: Int = 0,

    @ColumnInfo(name = "longest_session_ms")
    val longestSessionMs: Long = 0,

    @ColumnInfo(name = "first_session_start")
    val firstSessionStart: Long? = null,

    @ColumnInfo(name = "last_session_end")
    val lastSessionEnd: Long? = null
) {
    val averageSessionMs: Long
        get() = if (sessionCount > 0) totalDurationMs / sessionCount else 0

    companion object {
        fun empty(date: String): DailySummary {
            return DailySummary(date = date)
        }
    }
}
