package com.screenclock.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.screenclock.data.model.Session
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Session entity.
 * Provides methods to perform database operations on sessions.
 */
@Dao
interface SessionDao {

    /**
     * Insert a new session into the database.
     * @param session The session to insert
     * @return The row ID of the newly inserted session
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: Session): Long

    /**
     * Update an existing session.
     * @param session The session with updated values
     */
    @Update
    suspend fun updateSession(session: Session)

    /**
     * Get the currently active session (one with null end_time).
     * @return The active session, or null if no session is active
     */
    @Query("SELECT * FROM sessions WHERE end_time IS NULL ORDER BY start_time DESC LIMIT 1")
    suspend fun getActiveSession(): Session?

    /**
     * Get all sessions for a specific date.
     * @param date The date in YYYY-MM-DD format
     * @return List of sessions for the given date
     */
    @Query("SELECT * FROM sessions WHERE date = :date ORDER BY start_time ASC")
    suspend fun getSessionsByDate(date: String): List<Session>

    /**
     * Get sessions within a date range.
     * @param startDate The start date (inclusive) in YYYY-MM-DD format
     * @param endDate The end date (inclusive) in YYYY-MM-DD format
     * @return List of sessions within the date range
     */
    @Query("SELECT * FROM sessions WHERE date >= :startDate AND date <= :endDate ORDER BY start_time ASC")
    suspend fun getSessionsForDateRange(startDate: String, endDate: String): List<Session>

    /**
     * Delete sessions older than a specific date.
     * Used for data retention/cleanup.
     * @param date The cutoff date in YYYY-MM-DD format (sessions before this will be deleted)
     */
    @Query("DELETE FROM sessions WHERE date < :date")
    suspend fun deleteSessionsOlderThan(date: String)

    /**
     * Get all sessions as a Flow for observing changes.
     * @return Flow emitting list of all sessions ordered by start time descending
     */
    @Query("SELECT * FROM sessions ORDER BY start_time DESC")
    fun getAllSessions(): Flow<List<Session>>

    /**
     * Get total session count.
     * @return Total number of sessions in the database
     */
    @Query("SELECT COUNT(*) FROM sessions")
    suspend fun getSessionCount(): Int

    /**
     * Get total duration for a specific date.
     * @param date The date in YYYY-MM-DD format
     * @return Total duration in milliseconds
     */
    @Query("SELECT COALESCE(SUM(duration_ms), 0) FROM sessions WHERE date = :date AND end_time IS NOT NULL")
    suspend fun getTotalDurationForDate(date: String): Long

    /**
     * Delete all sessions from the database.
     * Used when user wants to clear all data.
     */
    @Query("DELETE FROM sessions")
    suspend fun deleteAllSessions()

    /**
     * Get the currently active session as a Flow for observing changes.
     * @return Flow emitting the active session, or null if no session is active
     */
    @Query("SELECT * FROM sessions WHERE end_time IS NULL ORDER BY start_time DESC LIMIT 1")
    fun getActiveSessionFlow(): Flow<Session?>

    /**
     * Get all sessions for a specific date as a Flow.
     * @param date The date in YYYY-MM-DD format
     * @return Flow emitting list of sessions for the given date
     */
    @Query("SELECT * FROM sessions WHERE date = :date ORDER BY start_time ASC")
    fun getSessionsByDateFlow(date: String): Flow<List<Session>>

    /**
     * Get sessions within a date range as a Flow.
     * @param startDate The start date (inclusive) in YYYY-MM-DD format
     * @param endDate The end date (inclusive) in YYYY-MM-DD format
     * @return Flow emitting list of sessions within the date range
     */
    @Query("SELECT * FROM sessions WHERE date >= :startDate AND date <= :endDate ORDER BY start_time ASC")
    fun getSessionsForDateRangeFlow(startDate: String, endDate: String): Flow<List<Session>>
}
