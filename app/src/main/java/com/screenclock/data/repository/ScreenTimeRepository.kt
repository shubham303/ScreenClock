package com.screenclock.data.repository

import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for screen time data operations.
 * Abstracts data access for testability.
 */
interface ScreenTimeRepository {

    /**
     * Get summary for a specific date.
     */
    fun getDailySummary(date: String): Flow<DailySummary?>

    /**
     * Get summaries for a date range.
     */
    fun getDailySummaries(startDate: String, endDate: String): Flow<List<DailySummary>>

    /**
     * Get summaries for the last N days.
     */
    fun getLastNDaysSummaries(days: Int): Flow<List<DailySummary>>

    /**
     * Get all sessions for a specific date.
     */
    fun getSessionsForDate(date: String): Flow<List<Session>>

    /**
     * Get all sessions for the last N days.
     */
    fun getSessionsForLastNDays(days: Int): Flow<List<Session>>

    /**
     * Get the current active session, if any.
     */
    fun getActiveSession(): Flow<Session?>

    /**
     * Get all-time statistics.
     */
    fun getAllTimeSummaries(): Flow<List<DailySummary>>

    /**
     * Get total days tracked.
     */
    suspend fun getTotalDaysTracked(): Int
}
