package com.screenclock.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single screen-on session.
 * A session starts when the user unlocks the phone and ends when the screen turns off.
 */
@Entity(
    tableName = "sessions",
    indices = [Index(value = ["date"])]
)
data class Session(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "start_time")
    val startTime: Long, // Unix timestamp in milliseconds

    @ColumnInfo(name = "end_time")
    val endTime: Long? = null, // NULL if session is active

    @ColumnInfo(name = "duration_ms")
    val durationMs: Long = 0, // Updated on session end

    @ColumnInfo(name = "date")
    val date: String // YYYY-MM-DD format for easy grouping
) {
    val isActive: Boolean
        get() = endTime == null

    companion object {
        fun create(startTime: Long, date: String): Session {
            return Session(
                startTime = startTime,
                date = date
            )
        }
    }
}
