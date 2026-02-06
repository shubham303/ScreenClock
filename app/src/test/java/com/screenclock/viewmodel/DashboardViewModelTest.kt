package com.screenclock.viewmodel

import app.cash.turbine.test
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import com.screenclock.data.repository.ScreenTimeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests for DashboardViewModel.
 * Tests state updates, weekly data calculation, and current session duration updates.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ScreenTimeRepository
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Helper function to set up default mock responses for all repository methods.
     * This ensures all required flows are properly mocked.
     */
    private fun setupDefaultMocks(todayDate: String) {
        whenever(repository.getDailySummary(todayDate)).thenReturn(flowOf(null))
        whenever(repository.getDailySummary(org.mockito.kotlin.any())).thenReturn(flowOf(null))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(14)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))
        whenever(repository.getSessionsForDate(todayDate)).thenReturn(flowOf(emptyList()))
        whenever(repository.getSessionsForLastNDays(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getActiveSession()).thenReturn(flowOf(null))
    }

    // ========== Today's Summary Tests ==========

    @Test
    fun `todaySummary emits correct summary from repository`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val expectedSummary = DailySummary(
            date = todayDate,
            totalDurationMs = 3600000, // 1 hour
            sessionCount = 5,
            longestSessionMs = 1200000 // 20 minutes
        )
        whenever(repository.getDailySummary(todayDate)).thenReturn(flowOf(expectedSummary))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(14)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))
        whenever(repository.getSessionsForDate(todayDate)).thenReturn(flowOf(emptyList()))
        whenever(repository.getSessionsForLastNDays(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getActiveSession()).thenReturn(flowOf(null))

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.todaySummary.test {
            val summary = awaitItem()
            assertEquals(expectedSummary.totalDurationMs, summary.totalDurationMs)
            assertEquals(expectedSummary.sessionCount, summary.sessionCount)
            assertEquals(expectedSummary.longestSessionMs, summary.longestSessionMs)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `todaySummary emits empty summary when no data for today`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        setupDefaultMocks(todayDate)

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.todaySummary.test {
            val summary = awaitItem()
            assertEquals(0L, summary.totalDurationMs)
            assertEquals(0, summary.sessionCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Weekly Data Tests ==========

    @Test
    fun `weeklyData emits last 7 days summaries from repository`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val weeklyData = listOf(
            DailySummary(date = "2024-01-09", totalDurationMs = 1800000, sessionCount = 3),
            DailySummary(date = "2024-01-10", totalDurationMs = 2400000, sessionCount = 4),
            DailySummary(date = "2024-01-11", totalDurationMs = 3600000, sessionCount = 5),
            DailySummary(date = "2024-01-12", totalDurationMs = 1200000, sessionCount = 2),
            DailySummary(date = "2024-01-13", totalDurationMs = 2700000, sessionCount = 4),
            DailySummary(date = "2024-01-14", totalDurationMs = 4500000, sessionCount = 6),
            DailySummary(date = "2024-01-15", totalDurationMs = 900000, sessionCount = 1)
        )
        setupDefaultMocks(todayDate)
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(weeklyData))

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.weeklyData.test {
            val data = awaitItem()
            assertEquals(7, data.size)
            assertEquals("2024-01-09", data.first().date)
            assertEquals("2024-01-15", data.last().date)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `weeklyAverage calculates correct average from weekly data`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val weeklyData = listOf(
            DailySummary(date = "2024-01-09", totalDurationMs = 1000000, sessionCount = 1),
            DailySummary(date = "2024-01-10", totalDurationMs = 2000000, sessionCount = 2),
            DailySummary(date = "2024-01-11", totalDurationMs = 3000000, sessionCount = 3)
        )
        // Average = (1000000 + 2000000 + 3000000) / 3 = 2000000
        setupDefaultMocks(todayDate)
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(weeklyData))

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.weeklyAverage.test {
            val average = awaitItem()
            assertEquals(2000000L, average)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `weeklyAverage returns zero when no weekly data`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        setupDefaultMocks(todayDate)

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.weeklyAverage.test {
            val average = awaitItem()
            assertEquals(0L, average)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Monthly Data Tests ==========

    @Test
    fun `monthlyData emits last 30 days summaries from repository`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val monthlyData = (1..30).map { day ->
            DailySummary(
                date = "2024-01-${day.toString().padStart(2, '0')}",
                totalDurationMs = (day * 100000).toLong(),
                sessionCount = day
            )
        }
        setupDefaultMocks(todayDate)
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(monthlyData))

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.monthlyData.test {
            val data = awaitItem()
            assertEquals(30, data.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Current Session Tests ==========

    @Test
    fun `currentSessionDuration emits calculated duration for active session`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val currentTime = 1705330800000L // Specific timestamp
        val sessionStartTime = 1705330500000L // 5 minutes earlier
        val activeSession = Session(
            id = 1,
            startTime = sessionStartTime,
            endTime = null,
            durationMs = 0,
            date = todayDate
        )
        setupDefaultMocks(todayDate)
        whenever(repository.getActiveSession()).thenReturn(flowOf(activeSession))

        // When
        viewModel = DashboardViewModel(
            repository = repository,
            todayDateProvider = { todayDate },
            currentTimeProvider = { currentTime }
        )
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.currentSessionDuration.test {
            val duration = awaitItem()
            assertEquals(300000L, duration) // 5 minutes in ms
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `currentSessionDuration emits zero when no active session`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        setupDefaultMocks(todayDate)

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.currentSessionDuration.test {
            val duration = awaitItem()
            assertEquals(0L, duration)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `hasActiveSession returns true when session is active`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val activeSession = Session(
            id = 1,
            startTime = System.currentTimeMillis() - 60000,
            endTime = null,
            durationMs = 0,
            date = todayDate
        )
        setupDefaultMocks(todayDate)
        whenever(repository.getActiveSession()).thenReturn(flowOf(activeSession))

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.hasActiveSession.test {
            assertEquals(true, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `hasActiveSession returns false when no active session`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        setupDefaultMocks(todayDate)

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.hasActiveSession.test {
            assertEquals(false, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== View Type Tests ==========

    @Test
    fun `selectedViewType defaults to Weekly`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        setupDefaultMocks(todayDate)

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.selectedViewType.test {
            assertEquals(DashboardViewType.WEEKLY, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setViewType updates selectedViewType`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        setupDefaultMocks(todayDate)

        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.setViewType(DashboardViewType.MONTHLY)

        // Then
        viewModel.selectedViewType.test {
            assertEquals(DashboardViewType.MONTHLY, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Monthly Statistics Tests ==========

    @Test
    fun `monthlyTotal calculates sum of all monthly data`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val monthlyData = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-02", totalDurationMs = 2000000),
            DailySummary(date = "2024-01-03", totalDurationMs = 3000000)
        )
        // Total = 1000000 + 2000000 + 3000000 = 6000000
        setupDefaultMocks(todayDate)
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(monthlyData))

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.monthlyTotal.test {
            assertEquals(6000000L, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `monthlyAverage calculates average from monthly data`() = runTest {
        // Given
        val todayDate = "2024-01-15"
        val monthlyData = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-02", totalDurationMs = 2000000),
            DailySummary(date = "2024-01-03", totalDurationMs = 3000000),
            DailySummary(date = "2024-01-04", totalDurationMs = 4000000)
        )
        // Average = (1000000 + 2000000 + 3000000 + 4000000) / 4 = 2500000
        whenever(repository.getDailySummary(todayDate)).thenReturn(flowOf(null))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(monthlyData))
        whenever(repository.getActiveSession()).thenReturn(flowOf(null))

        // When
        viewModel = DashboardViewModel(repository, todayDate)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.monthlyAverage.test {
            assertEquals(2500000L, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
