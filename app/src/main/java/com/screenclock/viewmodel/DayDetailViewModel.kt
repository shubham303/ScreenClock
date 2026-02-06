package com.screenclock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import com.screenclock.data.repository.ScreenTimeRepository
import com.screenclock.util.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * ViewModel for the Day Detail screen.
 * Manages day summary, sessions, and hourly breakdown for a specific date.
 */
class DayDetailViewModel(
    private val repository: ScreenTimeRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow("")
    /**
     * Currently selected date in YYYY-MM-DD format.
     */
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    /**
     * Loading state while fetching data.
     */
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /**
     * Daily summary for the selected date.
     */
    val daySummary: StateFlow<DailySummary?> = _selectedDate
        .flatMapLatest { date ->
            if (date.isEmpty()) flowOf(null)
            else repository.getDailySummary(date)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * All sessions for the selected date.
     */
    val sessions: StateFlow<List<Session>> = _selectedDate
        .flatMapLatest { date ->
            if (date.isEmpty()) flowOf(emptyList())
            else repository.getSessionsForDate(date)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Hourly breakdown of screen time usage (0-23 hours mapped to duration in ms).
     */
    val hourlyBreakdown: StateFlow<Map<Int, Long>> = sessions
        .map { sessionList ->
            calculateHourlyBreakdown(sessionList)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    /**
     * Peak usage hour (hour with highest screen time).
     */
    val peakHour: StateFlow<Int?> = hourlyBreakdown
        .map { breakdown ->
            breakdown.maxByOrNull { it.value }?.key
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Idle gaps between sessions (pairs of start and end timestamps).
     */
    val idleGaps: StateFlow<List<Pair<Long, Long>>> = sessions
        .map { sessionList ->
            calculateIdleGaps(sessionList)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Load data for a specific date.
     */
    fun loadDay(date: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _selectedDate.value = date
            // Data is loaded through Flow collection
            _isLoading.value = false
        }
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

            val startCalendar = Calendar.getInstance().apply { timeInMillis = session.startTime }
            val endCalendar = Calendar.getInstance().apply { timeInMillis = endTime }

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
     * Calculate idle gaps between sessions.
     * Returns list of (gapStart, gapEnd) pairs.
     */
    private fun calculateIdleGaps(sessions: List<Session>): List<Pair<Long, Long>> {
        if (sessions.size < 2) return emptyList()

        val sortedSessions = sessions.sortedBy { it.startTime }
        val gaps = mutableListOf<Pair<Long, Long>>()

        for (i in 0 until sortedSessions.size - 1) {
            val currentSession = sortedSessions[i]
            val nextSession = sortedSessions[i + 1]

            val currentEnd = currentSession.endTime ?: continue
            val nextStart = nextSession.startTime

            if (nextStart > currentEnd) {
                gaps.add(currentEnd to nextStart)
            }
        }

        return gaps
    }

    /**
     * Factory for creating DayDetailViewModel with dependencies.
     */
    class Factory(
        private val repository: ScreenTimeRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DayDetailViewModel::class.java)) {
                return DayDetailViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
