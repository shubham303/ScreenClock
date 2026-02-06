package com.screenclock.data.repository

import com.screenclock.data.database.DailySummaryDao
import com.screenclock.data.database.SessionDao
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import com.screenclock.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/**
 * Repository for managing screen time sessions.
 * Acts as a single source of truth for session data.
 */
class SessionRepository(
    private val sessionDao: SessionDao,
    private val dailySummaryDao: DailySummaryDao
) {

    /**
     * Start a new session when screen turns on.
     * If there's an existing active session, it will be ended first.
     *
     * @return The ID of the newly created session
     */
    suspend fun startSession(): Long {
        // End any existing active session first
        val activeSession = sessionDao.getActiveSession()
        if (activeSession != null) {
            endSessionInternal(activeSession)
        }

        // Create new session
        val currentTime = TimeUtils.getCurrentTimeMs()
        val session = Session.create(
            startTime = currentTime,
            date = TimeUtils.getTodayDateString()
        )

        return sessionDao.insertSession(session)
    }

    /**
     * End the currently active session when screen turns off.
     * Updates the session with end time and duration, then recalculates daily summary.
     */
    suspend fun endSession() {
        val activeSession = sessionDao.getActiveSession() ?: return
        endSessionInternal(activeSession)
    }

    /**
     * Internal method to end a specific session.
     */
    private suspend fun endSessionInternal(session: Session) {
        val endTime = TimeUtils.getCurrentTimeMs()
        val duration = endTime - session.startTime

        val updatedSession = session.copy(
            endTime = endTime,
            durationMs = duration
        )

        sessionDao.updateSession(updatedSession)

        // Update the daily summary for this session's date
        updateDailySummary(session.date)
    }

    /**
     * Get the currently active session.
     *
     * @return The active session, or null if no session is active
     */
    suspend fun getActiveSession(): Session? {
        return sessionDao.getActiveSession()
    }

    /**
     * Get all sessions for today.
     *
     * @return List of today's sessions
     */
    suspend fun getTodaysSessions(): List<Session> {
        return sessionDao.getSessionsByDate(TimeUtils.getTodayDateString())
    }

    /**
     * Get sessions for a specific date.
     *
     * @param date The date in YYYY-MM-DD format
     * @return List of sessions for the given date
     */
    suspend fun getSessionsForDate(date: String): List<Session> {
        return sessionDao.getSessionsByDate(date)
    }

    /**
     * Get sessions within a date range.
     *
     * @param startDate The start date (inclusive) in YYYY-MM-DD format
     * @param endDate The end date (inclusive) in YYYY-MM-DD format
     * @return List of sessions within the date range
     */
    suspend fun getSessionsForDateRange(startDate: String, endDate: String): List<Session> {
        return sessionDao.getSessionsForDateRange(startDate, endDate)
    }

    /**
     * Get the daily summary for a specific date.
     *
     * @param date The date in YYYY-MM-DD format
     * @return The daily summary, or null if no data exists
     */
    suspend fun getDailySummary(date: String): DailySummary? {
        return dailySummaryDao.getSummaryForDate(date)
    }

    /**
     * Get daily summaries for a date range.
     *
     * @param startDate The start date (inclusive) in YYYY-MM-DD format
     * @param endDate The end date (inclusive) in YYYY-MM-DD format
     * @return List of daily summaries within the date range
     */
    suspend fun getDailySummariesForRange(startDate: String, endDate: String): List<DailySummary> {
        return dailySummaryDao.getSummariesForDateRange(startDate, endDate)
    }

    /**
     * Recalculate and update the daily summary for a specific date.
     * Called after a session ends or when data needs to be refreshed.
     *
     * @param date The date in YYYY-MM-DD format
     */
    suspend fun updateDailySummary(date: String) {
        val sessions = sessionDao.getSessionsByDate(date)
            .filter { it.endTime != null } // Only completed sessions

        val summary = if (sessions.isEmpty()) {
            DailySummary.empty(date)
        } else {
            val totalDuration = sessions.sumOf { it.durationMs }
            val longestSession = sessions.maxOf { it.durationMs }
            val firstSessionStart = sessions.minOf { it.startTime }
            val lastSessionEnd = sessions.mapNotNull { it.endTime }.maxOrNull()

            DailySummary(
                date = date,
                totalDurationMs = totalDuration,
                sessionCount = sessions.size,
                longestSessionMs = longestSession,
                firstSessionStart = firstSessionStart,
                lastSessionEnd = lastSessionEnd
            )
        }

        dailySummaryDao.insertOrUpdate(summary)
    }

    /**
     * Delete sessions older than the retention period.
     * Also deletes corresponding daily summaries.
     *
     * @param retentionDays Number of days to keep data
     */
    suspend fun deleteOldSessions(retentionDays: Int) {
        val cutoffDate = getCutoffDate(retentionDays)
        sessionDao.deleteSessionsOlderThan(cutoffDate)
        dailySummaryDao.deleteSummariesOlderThan(cutoffDate)
    }

    /**
     * Calculate the cutoff date for data retention.
     */
    private fun getCutoffDate(retentionDays: Int): String {
        val dates = TimeUtils.getLastNDays(retentionDays + 1)
        return dates.first()
    }

    /**
     * Get all sessions as a Flow.
     *
     * @return Flow emitting list of all sessions
     */
    fun getAllSessions(): Flow<List<Session>> {
        return sessionDao.getAllSessions()
    }

    /**
     * Get all daily summaries as a Flow.
     *
     * @return Flow emitting list of all summaries
     */
    fun getAllSummaries(): Flow<List<DailySummary>> {
        return dailySummaryDao.getAllSummaries()
    }

    /**
     * Get recent daily summaries.
     *
     * @param days Number of recent days to retrieve
     * @return List of recent daily summaries
     */
    suspend fun getRecentSummaries(days: Int): List<DailySummary> {
        return dailySummaryDao.getRecentSummaries(days)
    }

    /**
     * Get total screen time across all recorded days.
     *
     * @return Total duration in milliseconds
     */
    suspend fun getTotalScreenTime(): Long {
        return dailySummaryDao.getTotalScreenTime()
    }

    /**
     * Get average daily screen time.
     *
     * @return Average duration in milliseconds
     */
    suspend fun getAverageDailyScreenTime(): Long {
        return dailySummaryDao.getAverageDailyScreenTime()
    }

    /**
     * Calculate current session duration if there's an active session.
     *
     * @return Current session duration in milliseconds, or 0 if no active session
     */
    suspend fun getCurrentSessionDuration(): Long {
        val activeSession = sessionDao.getActiveSession() ?: return 0L
        return TimeUtils.getCurrentTimeMs() - activeSession.startTime
    }

    /**
     * Calculate today's total screen time including any active session.
     *
     * @return Today's total screen time in milliseconds
     */
    suspend fun getTodayTotalScreenTime(): Long {
        val completedDuration = sessionDao.getTotalDurationForDate(TimeUtils.getTodayDateString())
        val activeSessionDuration = getCurrentSessionDuration()
        return completedDuration + activeSessionDuration
    }

    /**
     * Get the total duration of completed sessions for today (excluding any active session).
     * This is used by TimerService to avoid double-counting the active session.
     *
     * @return Total duration of completed sessions in milliseconds
     */
    suspend fun getCompletedSessionsTotalForToday(): Long {
        return sessionDao.getTotalDurationForDate(TimeUtils.getTodayDateString())
    }

    /**
     * Clear all session and summary data.
     * Used when user wants to delete all their data.
     */
    suspend fun clearAllData() {
        sessionDao.deleteAllSessions()
        dailySummaryDao.deleteAllSummaries()
    }

    /**
     * Get all daily summaries as a list for export.
     *
     * @return List of all daily summaries
     */
    suspend fun getAllDailySummaries(): List<DailySummary> {
        return dailySummaryDao.getAllSummariesList()
    }
}
