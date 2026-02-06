package com.screenclock.data.repository

import com.screenclock.data.database.DailySummaryDao
import com.screenclock.data.database.SessionDao
import com.screenclock.data.model.DailySummary
import com.screenclock.data.model.Session
import com.screenclock.util.TimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/**
 * Implementation of ScreenTimeRepository that uses Room DAOs for data access.
 */
class ScreenTimeRepositoryImpl(
    private val sessionDao: SessionDao,
    private val dailySummaryDao: DailySummaryDao
) : ScreenTimeRepository {

    override fun getDailySummary(date: String): Flow<DailySummary?> {
        return dailySummaryDao.getSummaryForDateFlow(date)
    }

    override fun getDailySummaries(startDate: String, endDate: String): Flow<List<DailySummary>> {
        return dailySummaryDao.getSummariesForDateRangeFlow(startDate, endDate)
    }

    override fun getLastNDaysSummaries(days: Int): Flow<List<DailySummary>> {
        val dates = TimeUtils.getLastNDays(days)
        val startDate = dates.first()
        val endDate = dates.last()
        return dailySummaryDao.getSummariesForDateRangeFlow(startDate, endDate)
    }

    override fun getSessionsForDate(date: String): Flow<List<Session>> {
        return sessionDao.getSessionsByDateFlow(date)
    }

    override fun getSessionsForLastNDays(days: Int): Flow<List<Session>> {
        val dates = TimeUtils.getLastNDays(days)
        val startDate = dates.first()
        val endDate = dates.last()
        return sessionDao.getSessionsForDateRangeFlow(startDate, endDate)
    }

    override fun getActiveSession(): Flow<Session?> {
        return sessionDao.getActiveSessionFlow()
    }

    override fun getAllTimeSummaries(): Flow<List<DailySummary>> {
        return dailySummaryDao.getAllSummaries()
    }

    override suspend fun getTotalDaysTracked(): Int {
        return dailySummaryDao.getTotalDaysTracked()
    }
}
