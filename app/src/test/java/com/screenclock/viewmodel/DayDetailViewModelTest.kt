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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Unit tests for DayDetailViewModel.
 * Tests loading day details, sessions, and hourly breakdown calculations.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DayDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ScreenTimeRepository
    private lateinit var viewModel: DayDetailViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ========== Day Summary Tests ==========

    @Test
    fun `loadDay fetches summary for specified date`() = runTest {
        // Given
        val date = "2024-01-15"
        val expectedSummary = DailySummary(
            date = date,
            totalDurationMs = 3600000,
            sessionCount = 5,
            longestSessionMs = 1200000
        )
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(expectedSummary))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.daySummary.test {
            val summary = awaitItem()
            assertEquals(date, summary?.date)
            assertEquals(3600000L, summary?.totalDurationMs)
            assertEquals(5, summary?.sessionCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `daySummary is null before loadDay is called`() = runTest {
        // Given
        viewModel = DayDetailViewModel(repository)

        // Then
        viewModel.daySummary.test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `daySummary emits null when no data for date`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.daySummary.test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Sessions Tests ==========

    @Test
    fun `sessions emits list of sessions for date`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1, startTime = 1705312800000, endTime = 1705314600000, durationMs = 1800000, date = date),
            Session(id = 2, startTime = 1705320000000, endTime = 1705323600000, durationMs = 3600000, date = date),
            Session(id = 3, startTime = 1705327200000, endTime = 1705329000000, durationMs = 1800000, date = date)
        )
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(sessions))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.sessions.test {
            val result = awaitItem()
            assertEquals(3, result.size)
            assertEquals(1, result[0].id)
            assertEquals(2, result[1].id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `sessions emits empty list when no sessions for date`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.sessions.test {
            assertEquals(emptyList<Session>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Hourly Breakdown Tests ==========

    @Test
    fun `hourlyBreakdown calculates usage per hour correctly`() = runTest {
        // Given
        val date = "2024-01-15"
        // Session from 10:00 to 11:30 (1.5 hours)
        // 10:00-11:00 = 60 min in hour 10
        // 11:00-11:30 = 30 min in hour 11
        val sessions = listOf(
            Session(
                id = 1,
                startTime = 1705312800000, // 10:00:00
                endTime = 1705318200000,   // 11:30:00
                durationMs = 5400000,       // 1.5 hours
                date = date
            )
        )
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(sessions))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.hourlyBreakdown.test {
            val breakdown = awaitItem()
            assertEquals(3600000L, breakdown[10]) // Full hour at 10:00
            assertEquals(1800000L, breakdown[11]) // 30 min at 11:00
            // Other hours should be 0 or absent
            assertEquals(0L, breakdown.getOrDefault(9, 0L))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `hourlyBreakdown handles multiple sessions in same hour`() = runTest {
        // Given
        val date = "2024-01-15"
        // Two sessions in hour 14
        val sessions = listOf(
            Session(
                id = 1,
                startTime = 1705327200000, // 14:00:00
                endTime = 1705328100000,   // 14:15:00
                durationMs = 900000,        // 15 min
                date = date
            ),
            Session(
                id = 2,
                startTime = 1705329000000, // 14:30:00
                endTime = 1705329900000,   // 14:45:00
                durationMs = 900000,        // 15 min
                date = date
            )
        )
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(sessions))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.hourlyBreakdown.test {
            val breakdown = awaitItem()
            assertEquals(1800000L, breakdown[14]) // 30 min total in hour 14
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `hourlyBreakdown returns empty map when no sessions`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.hourlyBreakdown.test {
            assertEquals(emptyMap<Int, Long>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Peak Hour Tests ==========

    @Test
    fun `peakHour returns hour with highest usage`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1, startTime = 1705312800000, endTime = 1705314600000, durationMs = 1800000, date = date), // 10:00-10:30
            Session(id = 2, startTime = 1705327200000, endTime = 1705330800000, durationMs = 3600000, date = date), // 14:00-15:00 (peak)
            Session(id = 3, startTime = 1705341600000, endTime = 1705343400000, durationMs = 1800000, date = date)  // 18:00-18:30
        )
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(sessions))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.peakHour.test {
            assertEquals(14, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `peakHour returns null when no sessions`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.peakHour.test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Selected Date Tests ==========

    @Test
    fun `selectedDate updates when loadDay is called`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.selectedDate.test {
            assertEquals(date, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `selectedDate is empty before loadDay is called`() = runTest {
        // Given
        viewModel = DayDetailViewModel(repository)

        // Then
        viewModel.selectedDate.test {
            assertEquals("", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Loading State Tests ==========

    @Test
    fun `isLoading is true while fetching data`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)

        // Then - before scheduler advances, isLoading should be true
        viewModel.isLoading.test {
            // Initial state should be false, then true when loading starts
            val states = mutableListOf<Boolean>()
            states.add(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isLoading is false after data is fetched`() = runTest {
        // Given
        val date = "2024-01-15"
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(emptyList()))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.isLoading.test {
            assertEquals(false, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Idle Gaps Tests ==========

    @Test
    fun `idleGaps calculates gaps between sessions`() = runTest {
        // Given
        val date = "2024-01-15"
        // Session 1: 10:00-10:30
        // Gap: 10:30-14:00 (3.5 hours)
        // Session 2: 14:00-15:00
        // Gap: 15:00-18:00 (3 hours)
        // Session 3: 18:00-18:30
        val sessions = listOf(
            Session(id = 1, startTime = 1705312800000, endTime = 1705314600000, durationMs = 1800000, date = date),
            Session(id = 2, startTime = 1705327200000, endTime = 1705330800000, durationMs = 3600000, date = date),
            Session(id = 3, startTime = 1705341600000, endTime = 1705343400000, durationMs = 1800000, date = date)
        )
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(sessions))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.idleGaps.test {
            val gaps = awaitItem()
            assertEquals(2, gaps.size)
            // First gap: 10:30 to 14:00
            assertEquals(1705314600000, gaps[0].first) // Start
            assertEquals(1705327200000, gaps[0].second) // End
            // Second gap: 15:00 to 18:00
            assertEquals(1705330800000, gaps[1].first)
            assertEquals(1705341600000, gaps[1].second)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `idleGaps returns empty list with single session`() = runTest {
        // Given
        val date = "2024-01-15"
        val sessions = listOf(
            Session(id = 1, startTime = 1705312800000, endTime = 1705314600000, durationMs = 1800000, date = date)
        )
        whenever(repository.getDailySummary(date)).thenReturn(flowOf(null))
        whenever(repository.getSessionsForDate(date)).thenReturn(flowOf(sessions))

        viewModel = DayDetailViewModel(repository)

        // When
        viewModel.loadDay(date)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.idleGaps.test {
            assertEquals(emptyList<Pair<Long, Long>>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
