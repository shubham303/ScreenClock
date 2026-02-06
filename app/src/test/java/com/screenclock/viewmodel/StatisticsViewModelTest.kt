package com.screenclock.viewmodel

import app.cash.turbine.test
import com.screenclock.data.model.DailySummary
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
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests for StatisticsViewModel.
 * Tests average calculations, best/worst day identification, and streak counting logic.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ScreenTimeRepository
    private lateinit var viewModel: StatisticsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ========== All-Time Average Tests ==========

    @Test
    fun `allTimeAverage calculates correct average from all summaries`() = runTest {
        // Given
        val allSummaries = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-02", totalDurationMs = 2000000),
            DailySummary(date = "2024-01-03", totalDurationMs = 3000000),
            DailySummary(date = "2024-01-04", totalDurationMs = 4000000)
        )
        // Average = (1000000 + 2000000 + 3000000 + 4000000) / 4 = 2500000
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.allTimeAverage.test {
            assertEquals(2500000L, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `allTimeAverage returns zero when no data`() = runTest {
        // Given
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.allTimeAverage.test {
            assertEquals(0L, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Seven Day Average Tests ==========

    @Test
    fun `sevenDayAverage calculates correct rolling average`() = runTest {
        // Given
        val last7Days = listOf(
            DailySummary(date = "2024-01-09", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-10", totalDurationMs = 2000000),
            DailySummary(date = "2024-01-11", totalDurationMs = 3000000),
            DailySummary(date = "2024-01-12", totalDurationMs = 4000000),
            DailySummary(date = "2024-01-13", totalDurationMs = 5000000),
            DailySummary(date = "2024-01-14", totalDurationMs = 6000000),
            DailySummary(date = "2024-01-15", totalDurationMs = 7000000)
        )
        // Average = (1+2+3+4+5+6+7) * 1000000 / 7 = 4000000
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(last7Days))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.sevenDayAverage.test {
            assertEquals(4000000L, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `sevenDayAverage handles partial week correctly`() = runTest {
        // Given - only 3 days of data
        val partialWeek = listOf(
            DailySummary(date = "2024-01-13", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-14", totalDurationMs = 2000000),
            DailySummary(date = "2024-01-15", totalDurationMs = 3000000)
        )
        // Average = (1000000 + 2000000 + 3000000) / 3 = 2000000
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(partialWeek))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.sevenDayAverage.test {
            assertEquals(2000000L, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Thirty Day Average Tests ==========

    @Test
    fun `thirtyDayAverage calculates correct rolling average`() = runTest {
        // Given
        val last30Days = (1..30).map { day ->
            DailySummary(
                date = "2024-01-${day.toString().padStart(2, '0')}",
                totalDurationMs = 1000000L // 1M each day
            )
        }
        // Average = 30 * 1000000 / 30 = 1000000
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(last30Days))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.thirtyDayAverage.test {
            assertEquals(1000000L, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Best Day Tests ==========

    @Test
    fun `bestDay returns day with lowest screen time`() = runTest {
        // Given
        val allSummaries = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 3000000),
            DailySummary(date = "2024-01-02", totalDurationMs = 1000000), // Lowest
            DailySummary(date = "2024-01-03", totalDurationMs = 5000000),
            DailySummary(date = "2024-01-04", totalDurationMs = 2000000)
        )
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.bestDay.test {
            val bestDay = awaitItem()
            assertEquals("2024-01-02", bestDay?.first)
            assertEquals(1000000L, bestDay?.second)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `bestDay returns null when no data`() = runTest {
        // Given
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.bestDay.test {
            assertEquals(null, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `bestDay excludes days with zero usage`() = runTest {
        // Given
        val allSummaries = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 0), // Zero usage
            DailySummary(date = "2024-01-02", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-03", totalDurationMs = 500000) // Lowest non-zero
        )
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.bestDay.test {
            val bestDay = awaitItem()
            assertEquals("2024-01-03", bestDay?.first)
            assertEquals(500000L, bestDay?.second)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Worst Day Tests ==========

    @Test
    fun `worstDay returns day with highest screen time`() = runTest {
        // Given
        val allSummaries = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 3000000),
            DailySummary(date = "2024-01-02", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-03", totalDurationMs = 5000000), // Highest
            DailySummary(date = "2024-01-04", totalDurationMs = 2000000)
        )
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.worstDay.test {
            val worstDay = awaitItem()
            assertEquals("2024-01-03", worstDay?.first)
            assertEquals(5000000L, worstDay?.second)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `worstDay returns null when no data`() = runTest {
        // Given
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.worstDay.test {
            assertEquals(null, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Streak Tests ==========

    @Test
    fun `currentStreak counts consecutive days under goal`() = runTest {
        // Given - 3 consecutive days under goal of 2 hours (7200000 ms)
        val allSummaries = listOf(
            DailySummary(date = "2024-01-10", totalDurationMs = 1000000), // Under goal
            DailySummary(date = "2024-01-11", totalDurationMs = 1500000), // Under goal
            DailySummary(date = "2024-01-12", totalDurationMs = 1200000)  // Under goal
        )
        val goalMs = 7200000L // 2 hours
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository, dailyGoalMs = goalMs)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.currentStreak.test {
            assertEquals(3, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `currentStreak breaks when day exceeds goal`() = runTest {
        // Given - streak broken in the middle (dates are in chronological order)
        val allSummaries = listOf(
            DailySummary(date = "2024-01-10", totalDurationMs = 1000000), // Under goal
            DailySummary(date = "2024-01-11", totalDurationMs = 8000000), // OVER goal - breaks streak
            DailySummary(date = "2024-01-12", totalDurationMs = 1200000), // Under goal
            DailySummary(date = "2024-01-13", totalDurationMs = 1300000)  // Under goal
        )
        val goalMs = 7200000L // 2 hours
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository, dailyGoalMs = goalMs)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - streak counts from the most recent consecutive run
        viewModel.currentStreak.test {
            assertEquals(2, awaitItem()) // Only 2024-01-12 and 2024-01-13
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `currentStreak returns zero when no goal set`() = runTest {
        // Given
        val allSummaries = listOf(
            DailySummary(date = "2024-01-12", totalDurationMs = 1200000)
        )
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When - no goal set (null)
        viewModel = StatisticsViewModel(repository, dailyGoalMs = null)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.currentStreak.test {
            assertEquals(0, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `currentStreak returns zero when all days exceed goal`() = runTest {
        // Given
        val allSummaries = listOf(
            DailySummary(date = "2024-01-10", totalDurationMs = 10000000),
            DailySummary(date = "2024-01-11", totalDurationMs = 8000000),
            DailySummary(date = "2024-01-12", totalDurationMs = 9000000)
        )
        val goalMs = 7200000L // 2 hours
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(allSummaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository, dailyGoalMs = goalMs)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.currentStreak.test {
            assertEquals(0, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Trend Tests ==========

    @Test
    fun `usageTrend returns DECREASING when recent average lower than earlier`() = runTest {
        // Given - 7 day average lower than 30 day average
        val sevenDayData = listOf(
            DailySummary(date = "2024-01-09", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-10", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-11", totalDurationMs = 1000000)
        )
        // 7-day average = 1000000

        val thirtyDayData = (1..30).map {
            DailySummary(date = "2024-01-${it.toString().padStart(2, '0')}", totalDurationMs = 2000000)
        }
        // 30-day average = 2000000

        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(sevenDayData))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(thirtyDayData))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.usageTrend.test {
            assertEquals(UsageTrend.DECREASING, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `usageTrend returns INCREASING when recent average higher than earlier`() = runTest {
        // Given - 7 day average higher than 30 day average
        val sevenDayData = listOf(
            DailySummary(date = "2024-01-09", totalDurationMs = 3000000),
            DailySummary(date = "2024-01-10", totalDurationMs = 3000000),
            DailySummary(date = "2024-01-11", totalDurationMs = 3000000)
        )
        // 7-day average = 3000000

        val thirtyDayData = (1..30).map {
            DailySummary(date = "2024-01-${it.toString().padStart(2, '0')}", totalDurationMs = 1000000)
        }
        // 30-day average = 1000000

        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(sevenDayData))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(thirtyDayData))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.usageTrend.test {
            assertEquals(UsageTrend.INCREASING, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `usageTrend returns STABLE when averages are similar`() = runTest {
        // Given - similar averages (within 10% threshold)
        val sevenDayData = listOf(
            DailySummary(date = "2024-01-09", totalDurationMs = 1000000)
        )
        val thirtyDayData = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 1050000) // ~5% difference
        )

        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(sevenDayData))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(thirtyDayData))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.usageTrend.test {
            assertEquals(UsageTrend.STABLE, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `usageTrend returns STABLE when no data available`() = runTest {
        // Given
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.usageTrend.test {
            assertEquals(UsageTrend.STABLE, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Total Days Tracked Test ==========

    @Test
    fun `totalDaysTracked returns count from repository`() = runTest {
        // Given
        val summaries = listOf(
            DailySummary(date = "2024-01-01", totalDurationMs = 1000000),
            DailySummary(date = "2024-01-02", totalDurationMs = 2000000),
            DailySummary(date = "2024-01-03", totalDurationMs = 3000000)
        )
        whenever(repository.getAllTimeSummaries()).thenReturn(flowOf(summaries))
        whenever(repository.getLastNDaysSummaries(7)).thenReturn(flowOf(emptyList()))
        whenever(repository.getLastNDaysSummaries(30)).thenReturn(flowOf(emptyList()))
        whenever(repository.getTotalDaysTracked()).thenReturn(3)

        // When
        viewModel = StatisticsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.totalDaysTracked.test {
            assertEquals(3, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
