package com.screenclock.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.screenclock.data.model.DailySummary
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for DailySummary entity.
 * Provides methods to perform database operations on daily summaries.
 */
@Dao
interface DailySummaryDao {

    /**
     * Insert or update a daily summary.
     * Uses REPLACE strategy - if a summary exists for the date, it will be replaced.
     * @param summary The daily summary to insert or update
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(summary: DailySummary)

    /**
     * Get the summary for a specific date.
     * @param date The date in YYYY-MM-DD format
     * @return The daily summary, or null if no data exists for that date
     */
    @Query("SELECT * FROM daily_summaries WHERE date = :date")
    suspend fun getSummaryForDate(date: String): DailySummary?

    /**
     * Get summaries within a date range.
     * @param startDate The start date (inclusive) in YYYY-MM-DD format
     * @param endDate The end date (inclusive) in YYYY-MM-DD format
     * @return List of daily summaries within the date range
     */
    @Query("SELECT * FROM daily_summaries WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getSummariesForDateRange(startDate: String, endDate: String): List<DailySummary>

    /**
     * Get all summaries as a Flow for observing changes.
     * @return Flow emitting list of all summaries ordered by date descending
     */
    @Query("SELECT * FROM daily_summaries ORDER BY date DESC")
    fun getAllSummaries(): Flow<List<DailySummary>>

    /**
     * Get the most recent N days of summaries.
     * @param days Number of recent days to retrieve
     * @return List of recent daily summaries
     */
    @Query("SELECT * FROM daily_summaries ORDER BY date DESC LIMIT :days")
    suspend fun getRecentSummaries(days: Int): List<DailySummary>

    /**
     * Delete summaries older than a specific date.
     * @param date The cutoff date in YYYY-MM-DD format
     */
    @Query("DELETE FROM daily_summaries WHERE date < :date")
    suspend fun deleteSummariesOlderThan(date: String)

    /**
     * Get the total screen time across all recorded days.
     * @return Total duration in milliseconds
     */
    @Query("SELECT COALESCE(SUM(total_duration_ms), 0) FROM daily_summaries")
    suspend fun getTotalScreenTime(): Long

    /**
     * Get the average daily screen time.
     * @return Average duration in milliseconds
     */
    @Query("SELECT COALESCE(AVG(total_duration_ms), 0) FROM daily_summaries")
    suspend fun getAverageDailyScreenTime(): Long

    /**
     * Get the count of days with recorded data.
     * @return Number of days with data
     */
    @Query("SELECT COUNT(*) FROM daily_summaries")
    suspend fun getDayCount(): Int

    /**
     * Delete all summaries from the database.
     * Used when user wants to clear all data.
     */
    @Query("DELETE FROM daily_summaries")
    suspend fun deleteAllSummaries()

    /**
     * Get all summaries as a list (not Flow) for export.
     * @return List of all daily summaries ordered by date
     */
    @Query("SELECT * FROM daily_summaries ORDER BY date ASC")
    suspend fun getAllSummariesList(): List<DailySummary>

    /**
     * Get the summary for a specific date as a Flow.
     * @param date The date in YYYY-MM-DD format
     * @return Flow emitting the daily summary, or null if no data exists
     */
    @Query("SELECT * FROM daily_summaries WHERE date = :date")
    fun getSummaryForDateFlow(date: String): Flow<DailySummary?>

    /**
     * Get summaries within a date range as a Flow.
     * @param startDate The start date (inclusive) in YYYY-MM-DD format
     * @param endDate The end date (inclusive) in YYYY-MM-DD format
     * @return Flow emitting list of daily summaries within the date range
     */
    @Query("SELECT * FROM daily_summaries WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getSummariesForDateRangeFlow(startDate: String, endDate: String): Flow<List<DailySummary>>

    /**
     * Get the count of days with recorded data.
     * @return Number of days with data
     */
    @Query("SELECT COUNT(*) FROM daily_summaries")
    suspend fun getTotalDaysTracked(): Int
}
