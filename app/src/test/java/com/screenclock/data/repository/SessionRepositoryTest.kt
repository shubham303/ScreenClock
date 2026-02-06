package com.screenclock.data.repository

import com.screenclock.data.database.DailySummaryDao
import com.screenclock.data.database.SessionDao
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import com.screenclock.util.TimeUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Unit tests for SessionRepository.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SessionRepositoryTest {

    private lateinit var sessionDao: SessionDao
    private lateinit var dailySummaryDao: DailySummaryDao
    private lateinit var repository: SessionRepository

    @Before
    fun setup() {
        sessionDao = mock()
        dailySummaryDao = mock()
        repository = SessionRepository(sessionDao, dailySummaryDao)
    }

    // ===== startSession Tests =====

    @Test
    fun `startSession creates new session with current time`() = runTest {
        // Given
        whenever(sessionDao.getActiveSession()).thenReturn(null)
        whenever(sessionDao.insertSession(any())).thenReturn(1L)

        // When
        val sessionId = repository.startSession()

        // Then
        assertEquals(1L, sessionId)

        val sessionCaptor = argumentCaptor<Session>()
        verify(sessionDao).insertSession(sessionCaptor.capture())

        val createdSession = sessionCaptor.firstValue
        assertTrue("Start time should be recent",
            System.currentTimeMillis() - createdSession.startTime < 1000)
        assertNull("End time should be null for new session", createdSession.endTime)
        assertTrue("Session should be active", createdSession.isActive)
    }

    @Test
    fun `startSession sets correct date`() = runTest {
        // Given
        whenever(sessionDao.getActiveSession()).thenReturn(null)
        whenever(sessionDao.insertSession(any())).thenReturn(1L)

        // When
        repository.startSession()

        // Then
        val sessionCaptor = argumentCaptor<Session>()
        verify(sessionDao).insertSession(sessionCaptor.capture())

        val createdSession = sessionCaptor.firstValue
        assertEquals(TimeUtils.getTodayDateString(), createdSession.date)
    }

    @Test
    fun `startSession ends existing active session before creating new`() = runTest {
        // Given - there's already an active session
        val existingSession = Session(
            id = 1L,
            startTime = System.currentTimeMillis() - 60_000, // Started 1 minute ago
            date = TimeUtils.getTodayDateString()
        )
        whenever(sessionDao.getActiveSession()).thenReturn(existingSession)
        whenever(sessionDao.insertSession(any())).thenReturn(2L)

        // When
        val sessionId = repository.startSession()

        // Then - existing session should be updated (ended)
        verify(sessionDao).updateSession(any())
        verify(sessionDao).insertSession(any())
        assertEquals(2L, sessionId)
    }

    // ===== endSession Tests =====

    @Test
    fun `endSession updates active session with end time`() = runTest {
        // Given
        val startTime = System.currentTimeMillis() - 120_000 // 2 minutes ago
        val activeSession = Session(
            id = 1L,
            startTime = startTime,
            date = TimeUtils.getTodayDateString()
        )
        whenever(sessionDao.getActiveSession()).thenReturn(activeSession)

        // When
        repository.endSession()

        // Then
        val sessionCaptor = argumentCaptor<Session>()
        verify(sessionDao).updateSession(sessionCaptor.capture())

        val updatedSession = sessionCaptor.firstValue
        assertNotNull("End time should be set", updatedSession.endTime)
        assertTrue("Duration should be approximately 2 minutes",
            updatedSession.durationMs >= 120_000 - 100)
    }

    @Test
    fun `endSession calculates correct duration`() = runTest {
        // Given - session started 5 minutes ago
        val duration = 300_000L // 5 minutes
        val startTime = System.currentTimeMillis() - duration
        val activeSession = Session(
            id = 1L,
            startTime = startTime,
            date = TimeUtils.getTodayDateString()
        )
        whenever(sessionDao.getActiveSession()).thenReturn(activeSession)

        // When
        repository.endSession()

        // Then
        val sessionCaptor = argumentCaptor<Session>()
        verify(sessionDao).updateSession(sessionCaptor.capture())

        val updatedSession = sessionCaptor.firstValue
        // Allow small margin for execution time
        assertTrue("Duration should be approximately 5 minutes",
            updatedSession.durationMs >= duration - 100 &&
            updatedSession.durationMs <= duration + 1000)
    }

    @Test
    fun `endSession does nothing when no active session`() = runTest {
        // Given
        whenever(sessionDao.getActiveSession()).thenReturn(null)

        // When
        repository.endSession()

        // Then
        verify(sessionDao, never()).updateSession(any())
    }

    @Test
    fun `endSession updates daily summary after ending`() = runTest {
        // Given
        val activeSession = Session(
            id = 1L,
            startTime = System.currentTimeMillis() - 60_000,
            date = TimeUtils.getTodayDateString()
        )
        whenever(sessionDao.getActiveSession()).thenReturn(activeSession)
        whenever(sessionDao.getSessionsByDate(any())).thenReturn(listOf(
            activeSession.copy(endTime = System.currentTimeMillis(), durationMs = 60_000)
        ))

        // When
        repository.endSession()

        // Then
        verify(dailySummaryDao).insertOrUpdate(any())
    }

    // ===== getActiveSession Tests =====

    @Test
    fun `getActiveSession returns active session from DAO`() = runTest {
        // Given
        val activeSession = Session(
            id = 1L,
            startTime = System.currentTimeMillis(),
            date = TimeUtils.getTodayDateString()
        )
        whenever(sessionDao.getActiveSession()).thenReturn(activeSession)

        // When
        val result = repository.getActiveSession()

        // Then
        assertEquals(activeSession, result)
    }

    @Test
    fun `getActiveSession returns null when no active session`() = runTest {
        // Given
        whenever(sessionDao.getActiveSession()).thenReturn(null)

        // When
        val result = repository.getActiveSession()

        // Then
        assertNull(result)
    }

    // ===== getTodaysSessions Tests =====

    @Test
    fun `getTodaysSessions returns sessions for today`() = runTest {
        // Given
        val today = TimeUtils.getTodayDateString()
        val sessions = listOf(
            Session(id = 1L, startTime = 1000L, endTime = 2000L, durationMs = 1000L, date = today),
            Session(id = 2L, startTime = 3000L, endTime = 4000L, durationMs = 1000L, date = today)
        )
        whenever(sessionDao.getSessionsByDate(today)).thenReturn(sessions)

        // When
        val result = repository.getTodaysSessions()

        // Then
        assertEquals(2, result.size)
        verify(sessionDao).getSessionsByDate(today)
    }

    // ===== getDailySummary Tests =====

    @Test
    fun `getDailySummary returns summary for date`() = runTest {
        // Given
        val date = "2024-01-15"
        val summary = DailySummary(
            date = date,
            totalDurationMs = 3600_000,
            sessionCount = 5,
            longestSessionMs = 1800_000
        )
        whenever(dailySummaryDao.getSummaryForDate(date)).thenReturn(summary)

        // When
        val result = repository.getDailySummary(date)

        // Then
        assertEquals(summary, result)
    }

    @Test
    fun `getDailySummary returns null for date with no data`() = runTest {
        // Given
        whenever(dailySummaryDao.getSummaryForDate(any())).thenReturn(null)

        // When
        val result = repository.getDailySummary("2024-01-15")

        // Then
        assertNull(result)
    }

    // ===== updateDailySummary Tests =====

    @Test
    fun `updateDailySummary calculates correct total duration`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1L, startTime = 1000L, endTime = 2000L, durationMs = 60_000, date = date),
            Session(id = 2L, startTime = 3000L, endTime = 4000L, durationMs = 120_000, date = date)
        )
        whenever(sessionDao.getSessionsByDate(date)).thenReturn(sessions)

        // When
        repository.updateDailySummary(date)

        // Then
        val summaryCaptor = argumentCaptor<DailySummary>()
        verify(dailySummaryDao).insertOrUpdate(summaryCaptor.capture())

        val summary = summaryCaptor.firstValue
        assertEquals(180_000, summary.totalDurationMs) // 60k + 120k
    }

    @Test
    fun `updateDailySummary calculates correct session count`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1L, startTime = 1000L, endTime = 2000L, durationMs = 60_000, date = date),
            Session(id = 2L, startTime = 3000L, endTime = 4000L, durationMs = 120_000, date = date),
            Session(id = 3L, startTime = 5000L, endTime = 6000L, durationMs = 90_000, date = date)
        )
        whenever(sessionDao.getSessionsByDate(date)).thenReturn(sessions)

        // When
        repository.updateDailySummary(date)

        // Then
        val summaryCaptor = argumentCaptor<DailySummary>()
        verify(dailySummaryDao).insertOrUpdate(summaryCaptor.capture())

        val summary = summaryCaptor.firstValue
        assertEquals(3, summary.sessionCount)
    }

    @Test
    fun `updateDailySummary finds longest session`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1L, startTime = 1000L, endTime = 2000L, durationMs = 60_000, date = date),
            Session(id = 2L, startTime = 3000L, endTime = 4000L, durationMs = 180_000, date = date), // Longest
            Session(id = 3L, startTime = 5000L, endTime = 6000L, durationMs = 90_000, date = date)
        )
        whenever(sessionDao.getSessionsByDate(date)).thenReturn(sessions)

        // When
        repository.updateDailySummary(date)

        // Then
        val summaryCaptor = argumentCaptor<DailySummary>()
        verify(dailySummaryDao).insertOrUpdate(summaryCaptor.capture())

        val summary = summaryCaptor.firstValue
        assertEquals(180_000, summary.longestSessionMs)
    }

    @Test
    fun `updateDailySummary sets first and last session times`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1L, startTime = 1000L, endTime = 2000L, durationMs = 1000, date = date),
            Session(id = 2L, startTime = 3000L, endTime = 4000L, durationMs = 1000, date = date),
            Session(id = 3L, startTime = 5000L, endTime = 6000L, durationMs = 1000, date = date)
        )
        whenever(sessionDao.getSessionsByDate(date)).thenReturn(sessions)

        // When
        repository.updateDailySummary(date)

        // Then
        val summaryCaptor = argumentCaptor<DailySummary>()
        verify(dailySummaryDao).insertOrUpdate(summaryCaptor.capture())

        val summary = summaryCaptor.firstValue
        assertEquals(1000L, summary.firstSessionStart)
        assertEquals(6000L, summary.lastSessionEnd)
    }

    @Test
    fun `updateDailySummary handles empty sessions list`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(sessionDao.getSessionsByDate(date)).thenReturn(emptyList())

        // When
        repository.updateDailySummary(date)

        // Then
        val summaryCaptor = argumentCaptor<DailySummary>()
        verify(dailySummaryDao).insertOrUpdate(summaryCaptor.capture())

        val summary = summaryCaptor.firstValue
        assertEquals(0, summary.totalDurationMs)
        assertEquals(0, summary.sessionCount)
        assertEquals(0, summary.longestSessionMs)
    }

    // ===== deleteOldSessions Tests =====

    @Test
    fun `deleteOldSessions deletes sessions older than retention days`() = runTest {
        // Given
        val retentionDays = 30

        // When
        repository.deleteOldSessions(retentionDays)

        // Then
        verify(sessionDao).deleteSessionsOlderThan(any())
    }

    @Test
    fun `deleteOldSessions calculates correct cutoff date`() = runTest {
        // Given
        val retentionDays = 7

        // When
        repository.deleteOldSessions(retentionDays)

        // Then
        val dateCaptor = argumentCaptor<String>()
        verify(sessionDao).deleteSessionsOlderThan(dateCaptor.capture())

        // Verify the cutoff date is 7 days ago
        val cutoffDate = dateCaptor.firstValue
        val expectedDates = TimeUtils.getLastNDays(retentionDays + 1)
        assertEquals(expectedDates.first(), cutoffDate)
    }

    // ===== getAllSessions Tests =====

    @Test
    fun `getAllSessions returns flow from DAO`() = runTest {
        // Given
        val sessions = listOf(
            Session(id = 1L, startTime = 1000L, date = "2024-01-15"),
            Session(id = 2L, startTime = 2000L, date = "2024-01-15")
        )
        whenever(sessionDao.getAllSessions()).thenReturn(flowOf(sessions))

        // When
        val result = repository.getAllSessions()

        // Then - we just verify the flow is returned
        verify(sessionDao).getAllSessions()
    }

    // ===== Edge Cases =====

    @Test
    fun `session with zero duration is handled correctly`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1L, startTime = 1000L, endTime = 1000L, durationMs = 0, date = date)
        )
        whenever(sessionDao.getSessionsByDate(date)).thenReturn(sessions)

        // When
        repository.updateDailySummary(date)

        // Then
        val summaryCaptor = argumentCaptor<DailySummary>()
        verify(dailySummaryDao).insertOrUpdate(summaryCaptor.capture())

        val summary = summaryCaptor.firstValue
        assertEquals(0, summary.totalDurationMs)
        assertEquals(1, summary.sessionCount)
    }
}
