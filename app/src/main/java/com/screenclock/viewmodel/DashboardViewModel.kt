package com.screenclock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import com.screenclock.data.repository.ScreenTimeRepository
import com.screenclock.util.TimeUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Enum representing the view type for the dashboard.
 */
enum class DashboardViewType {
    WEEKLY,
    MONTHLY
}

/**
 * Data class representing the longest session information.
 * @param durationMs Duration of the longest session in milliseconds
 * @param startTime Start time of the session as Unix timestamp
 * @param endTime End time of the session as Unix timestamp (null if session is still active)
 */
data class LongestSessionInfo(
    val durationMs: Long,
    val startTime: Long,
    val endTime: Long?
)

/**
 * Data class representing the week-over-week trend.
 * @param percentChange The absolute percentage change from last week
 * @param isIncreasing True if usage increased compared to last week
 * @param hasData True if there's enough data to calculate a trend
 */
data class WeeklyTrend(
    val percentChange: Float,
    val isIncreasing: Boolean,
    val hasData: Boolean
) {
    companion object {
        val NO_DATA = WeeklyTrend(0f, false, false)
    }
}

/**
 * Data class representing the comparison between today's and yesterday's screen time.
 * @param todayMs Today's total screen time in milliseconds
 * @param yesterdayMs Yesterday's total screen time in milliseconds
 * @param differenceMs The absolute difference in milliseconds
 * @param isLessThanYesterday True if today's usage is less than yesterday's
 */
data class DayComparison(
    val todayMs: Long,
    val yesterdayMs: Long,
    val differenceMs: Long,
    val isLessThanYesterday: Boolean
) {
    val isSameAsYesterday: Boolean
        get() = differenceMs < 60000 // Less than 1 minute difference considered "same"

    companion object {
        val NO_DATA = DayComparison(0L, 0L, 0L, false)
    }
}

/**
 * Data class representing a peak usage hour.
 * @param hour The hour of the day (0-23)
 * @param totalDurationMs Total duration of usage during this hour across the week
 */
data class PeakHour(
    val hour: Int,
    val totalDurationMs: Long
)

/**
 * ViewModel for the Dashboard screen.
 * Manages today's summary, weekly data, monthly data, and current session state.
 */
class DashboardViewModel(
    private val repository: ScreenTimeRepository,
    private val todayDateProvider: () -> String = { TimeUtils.getTodayDateString() },
    private val currentTimeProvider: () -> Long = { TimeUtils.getCurrentTimeMs() }
) : ViewModel() {

    /**
     * Secondary constructor for simpler test setup.
     */
    constructor(repository: ScreenTimeRepository, todayDate: String) : this(
        repository = repository,
        todayDateProvider = { todayDate },
        currentTimeProvider = { System.currentTimeMillis() }
    )

    private val _selectedViewType = MutableStateFlow(DashboardViewType.WEEKLY)
    val selectedViewType: StateFlow<DashboardViewType> = _selectedViewType.asStateFlow()

    /**
     * Today's summary from the repository.
     */
    val todaySummary: StateFlow<DailySummary> = repository.getDailySummary(todayDateProvider())
        .map { it ?: DailySummary.empty(todayDateProvider()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailySummary.empty(todayDateProvider())
        )

    /**
     * Yesterday's summary from the repository.
     */
    private val yesterdaySummary: StateFlow<DailySummary?> = repository.getDailySummary(TimeUtils.getYesterdayDateString())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Comparison of today's screen time vs yesterday's.
     * Returns null if yesterday has no data.
     */
    val dayComparison: StateFlow<DayComparison?> = combine(todaySummary, yesterdaySummary) { today, yesterday ->
        if (yesterday == null || yesterday.totalDurationMs == 0L) {
            null // No comparison data available
        } else {
            val todayMs = today.totalDurationMs
            val yesterdayMs = yesterday.totalDurationMs
            val differenceMs = kotlin.math.abs(todayMs - yesterdayMs)
            DayComparison(
                todayMs = todayMs,
                yesterdayMs = yesterdayMs,
                differenceMs = differenceMs,
                isLessThanYesterday = todayMs < yesterdayMs
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    /**
     * Last 7 days of summaries for weekly view.
     */
    val weeklyData: StateFlow<List<DailySummary>> = repository.getLastNDaysSummaries(7)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Weekly average calculated from weeklyData.
     */
    val weeklyAverage: StateFlow<Long> = weeklyData
        .map { summaries ->
            if (summaries.isEmpty()) 0L
            else summaries.sumOf { it.totalDurationMs } / summaries.size
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    /**
     * Last 14 days of summaries for week-over-week trend calculation.
     */
    private val twoWeeksData: StateFlow<List<DailySummary>> = repository.getLastNDaysSummaries(14)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Week-over-week trend indicator.
     * Compares this week's average (last 7 days) with previous week's average (days 8-14 ago).
     */
    val weeklyTrend: StateFlow<WeeklyTrend> = twoWeeksData
        .map { summaries ->
            calculateWeeklyTrend(summaries)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WeeklyTrend.NO_DATA
        )

    /**
     * Last 30 days of summaries for monthly view.
     */
    val monthlyData: StateFlow<List<DailySummary>> = repository.getLastNDaysSummaries(30)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Monthly total screen time.
     */
    val monthlyTotal: StateFlow<Long> = monthlyData
        .map { summaries -> summaries.sumOf { it.totalDurationMs } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    /**
     * Monthly average daily screen time.
     */
    val monthlyAverage: StateFlow<Long> = monthlyData
        .map { summaries ->
            if (summaries.isEmpty()) 0L
            else summaries.sumOf { it.totalDurationMs } / summaries.size
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    /**
     * Sessions from the last 7 days for peak hours calculation.
     */
    private val weeklySessionsData: StateFlow<List<Session>> = repository.getSessionsForLastNDays(7)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Top 3 peak usage hours aggregated across the last 7 days.
     * Shows the hours when the user uses their phone most.
     */
    val peakUsageHours: StateFlow<List<PeakHour>> = weeklySessionsData
        .map { sessions ->
            calculatePeakUsageHours(sessions)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Today's sessions for hourly breakdown calculation.
     */
    private val todaySessions: StateFlow<List<Session>> = repository.getSessionsForDate(todayDateProvider())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Hourly breakdown of today's screen time usage (0-23 hours mapped to duration in ms).
     */
    val todayHourlyBreakdown: StateFlow<Map<Int, Long>> = todaySessions
        .map { sessionList ->
            calculateHourlyBreakdown(sessionList)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    /**
     * Peak usage hour for today (hour with highest screen time).
     */
    val todayPeakHour: StateFlow<Int?> = todayHourlyBreakdown
        .map { breakdown ->
            breakdown.maxByOrNull { it.value }?.key
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Today's longest session information including start and end times.
     * Finds the session with maximum duration from today's sessions.
     */
    val todayLongestSession: StateFlow<LongestSessionInfo?> = todaySessions
        .map { sessions ->
            sessions
                .filter { it.endTime != null } // Only completed sessions
                .maxByOrNull { it.durationMs }
                ?.let { longestSession ->
                    LongestSessionInfo(
                        durationMs = longestSession.durationMs,
                        startTime = longestSession.startTime,
                        endTime = longestSession.endTime
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Current active session.
     */
    private val activeSession = repository.getActiveSession()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Whether there's currently an active session.
     */
    val hasActiveSession: StateFlow<Boolean> = activeSession
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _currentSessionDuration = MutableStateFlow(0L)
    /**
     * Current session duration in milliseconds, updated periodically.
     */
    val currentSessionDuration: StateFlow<Long> = _currentSessionDuration.asStateFlow()

    init {
        // Start updating current session duration
        viewModelScope.launch {
            while (isActive) {
                val session = activeSession.value
                if (session != null) {
                    _currentSessionDuration.value = currentTimeProvider() - session.startTime
                } else {
                    _currentSessionDuration.value = 0L
                }
                delay(1000) // Update every second
            }
        }
    }

    /**
     * Set the current view type (Weekly or Monthly).
     */
    fun setViewType(viewType: DashboardViewType) {
        _selectedViewType.value = viewType
    }

    /**
     * Refresh all data.
     */
    fun refresh() {
        // Data is automatically refreshed through Flow collection
        // This method can be used to trigger any manual refresh if needed
    }

    /**
     * Calculate the week-over-week trend from the last 14 days of data.
     * Compares this week's average (days 1-7) with last week's average (days 8-14).
     */
    private fun calculateWeeklyTrend(summaries: List<DailySummary>): WeeklyTrend {
        if (summaries.size < 8) {
            // Need at least 8 days of data (this week + at least 1 day from last week)
            return WeeklyTrend.NO_DATA
        }

        // Sort by date descending to ensure correct order (most recent first)
        val sortedSummaries = summaries.sortedByDescending { it.date }

        // This week: first 7 days (indices 0-6)
        val thisWeekData = sortedSummaries.take(7)
        // Last week: days 8-14 ago (indices 7-13)
        val lastWeekData = sortedSummaries.drop(7).take(7)

        if (lastWeekData.isEmpty()) {
            return WeeklyTrend.NO_DATA
        }

        val thisWeekAverage = thisWeekData.sumOf { it.totalDurationMs }.toFloat() / thisWeekData.size
        val lastWeekAverage = lastWeekData.sumOf { it.totalDurationMs }.toFloat() / lastWeekData.size

        // Avoid division by zero
        if (lastWeekAverage <= 0) {
            return if (thisWeekAverage > 0) {
                // Usage increased from 0
                WeeklyTrend(100f, true, true)
            } else {
                WeeklyTrend.NO_DATA
            }
        }

        val percentChange = ((thisWeekAverage - lastWeekAverage) / lastWeekAverage) * 100
        val isIncreasing = percentChange > 0

        return WeeklyTrend(
            percentChange = kotlin.math.abs(percentChange),
            isIncreasing = isIncreasing,
            hasData = true
        )
    }

    /**
     * Calculate hourly breakdown from sessions.
     * Distributes session time across hours based on actual usage within each hour.
     */
    private fun calculateHourlyBreakdown(sessions: List<Session>): Map<Int, Long> {
        if (sessions.isEmpty()) return emptyMap()

        val hourlyMap = mutableMapOf<Int, Long>()

        for (session in sessions) {
            val endTime = session.endTime ?: continue

            var currentTime = session.startTime
            while (currentTime < endTime) {
                val calendar = Calendar.getInstance().apply { timeInMillis = currentTime }
                val hour = calendar.get(Calendar.HOUR_OF_DAY)

                // Calculate end of current hour
                calendar.add(Calendar.HOUR_OF_DAY, 1)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val hourEnd = minOf(calendar.timeInMillis, endTime)

                // Add time spent in this hour
                val timeInHour = hourEnd - currentTime
                hourlyMap[hour] = hourlyMap.getOrDefault(hour, 0L) + timeInHour

                currentTime = hourEnd
            }
        }

        return hourlyMap
    }

    /**
     * Calculate top 3 peak usage hours from sessions aggregated across the week.
     * For each session, calculates which hours it spans and adds duration to each hour.
     */
    private fun calculatePeakUsageHours(sessions: List<Session>): List<PeakHour> {
        if (sessions.isEmpty()) return emptyList()

        // Use the same hourly breakdown logic but aggregate across all sessions
        val hourlyMap = calculateHourlyBreakdown(sessions)

        // Sort by duration descending and take top 3
        return hourlyMap
            .map { (hour, duration) -> PeakHour(hour, duration) }
            .sortedByDescending { it.totalDurationMs }
            .take(3)
    }

    /**
     * Factory for creating DashboardViewModel with dependencies.
     */
    class Factory(
        private val repository: ScreenTimeRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                return DashboardViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
