package com.screenclock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.screenclock.data.model.DailySummary
import com.screenclock.data.repository.ScreenTimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Enum representing usage trend direction.
 */
enum class UsageTrend {
    INCREASING,
    DECREASING,
    STABLE
}

/**
 * ViewModel for the Statistics screen.
 * Provides all-time averages, rolling averages, best/worst days, and streak tracking.
 */
class StatisticsViewModel(
    private val repository: ScreenTimeRepository,
    private val dailyGoalMs: Long? = null
) : ViewModel() {

    /**
     * All-time summaries from the repository.
     */
    private val allTimeSummaries: StateFlow<List<DailySummary>> = repository.getAllTimeSummaries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Last 7 days of summaries.
     */
    private val sevenDayData: StateFlow<List<DailySummary>> = repository.getLastNDaysSummaries(7)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Last 30 days of summaries.
     */
    private val thirtyDayData: StateFlow<List<DailySummary>> = repository.getLastNDaysSummaries(30)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * All-time average daily screen time.
     */
    val allTimeAverage: StateFlow<Long> = allTimeSummaries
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
     * Rolling 7-day average screen time.
     */
    val sevenDayAverage: StateFlow<Long> = sevenDayData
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
     * Rolling 30-day average screen time.
     */
    val thirtyDayAverage: StateFlow<Long> = thirtyDayData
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
     * Best day (lowest screen time usage) with date and duration.
     * Excludes days with zero usage.
     */
    val bestDay: StateFlow<Pair<String, Long>?> = allTimeSummaries
        .map { summaries ->
            summaries
                .filter { it.totalDurationMs > 0 }
                .minByOrNull { it.totalDurationMs }
                ?.let { it.date to it.totalDurationMs }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Worst day (highest screen time usage) with date and duration.
     */
    val worstDay: StateFlow<Pair<String, Long>?> = allTimeSummaries
        .map { summaries ->
            summaries
                .maxByOrNull { it.totalDurationMs }
                ?.let { it.date to it.totalDurationMs }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Current streak of consecutive days under the daily goal.
     * Returns 0 if no goal is set.
     */
    val currentStreak: StateFlow<Int> = allTimeSummaries
        .map { summaries ->
            if (dailyGoalMs == null) return@map 0

            // Sort by date descending to count from most recent
            val sorted = summaries.sortedByDescending { it.date }

            var streak = 0
            for (summary in sorted) {
                if (summary.totalDurationMs < dailyGoalMs) {
                    streak++
                } else {
                    break
                }
            }
            streak
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    /**
     * Usage trend based on comparison of 7-day and 30-day averages.
     * - DECREASING: 7-day average is at least 10% lower than 30-day average
     * - INCREASING: 7-day average is at least 10% higher than 30-day average
     * - STABLE: Within 10% difference
     */
    val usageTrend: StateFlow<UsageTrend> = combine(sevenDayAverage, thirtyDayAverage) { sevenDay, thirtyDay ->
        when {
            thirtyDay == 0L -> UsageTrend.STABLE
            sevenDay == 0L -> UsageTrend.STABLE
            else -> {
                val percentChange = ((sevenDay - thirtyDay).toDouble() / thirtyDay) * 100
                when {
                    percentChange < -10 -> UsageTrend.DECREASING
                    percentChange > 10 -> UsageTrend.INCREASING
                    else -> UsageTrend.STABLE
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UsageTrend.STABLE
    )

    private val _totalDaysTracked = MutableStateFlow(0)
    /**
     * Total number of days with tracked data.
     */
    val totalDaysTracked: StateFlow<Int> = _totalDaysTracked.asStateFlow()

    init {
        viewModelScope.launch {
            _totalDaysTracked.value = repository.getTotalDaysTracked()
        }
    }

    /**
     * Factory for creating StatisticsViewModel with dependencies.
     */
    class Factory(
        private val repository: ScreenTimeRepository,
        private val dailyGoalMs: Long? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StatisticsViewModel::class.java)) {
                return StatisticsViewModel(repository, dailyGoalMs) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
