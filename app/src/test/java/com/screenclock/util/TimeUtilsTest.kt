package com.screenclock.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Unit tests for TimeUtils utility functions.
 */
class TimeUtilsTest {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    // ===== formatDuration Tests =====

    @Test
    fun `formatDuration with zero milliseconds returns 0 colon 00`() {
        val result = TimeUtils.formatDuration(0)
        assertEquals("0:00", result)
    }

    @Test
    fun `formatDuration with seconds only returns MM colon SS format`() {
        // 45 seconds = 45,000 ms
        val result = TimeUtils.formatDuration(45_000)
        assertEquals("0:45", result)
    }

    @Test
    fun `formatDuration with minutes and seconds returns MM colon SS format`() {
        // 5 minutes 30 seconds = 330,000 ms
        val result = TimeUtils.formatDuration(330_000)
        assertEquals("5:30", result)
    }

    @Test
    fun `formatDuration with hours returns HH colon MM colon SS format`() {
        // 2 hours 15 minutes 30 seconds = 8,130,000 ms
        val result = TimeUtils.formatDuration(8_130_000)
        assertEquals("2:15:30", result)
    }

    @Test
    fun `formatDuration with exactly one hour returns correct format`() {
        // 1 hour = 3,600,000 ms
        val result = TimeUtils.formatDuration(3_600_000)
        assertEquals("1:00:00", result)
    }

    @Test
    fun `formatDuration with large hours value handles correctly`() {
        // 10 hours 5 minutes 10 seconds = 36,310,000 ms
        val result = TimeUtils.formatDuration(36_310_000)
        assertEquals("10:05:10", result)
    }

    @Test
    fun `formatDuration with 59 minutes 59 seconds stays in MM colon SS format`() {
        // 59 minutes 59 seconds = 3,599,000 ms
        val result = TimeUtils.formatDuration(3_599_000)
        assertEquals("59:59", result)
    }

    // ===== formatDurationReadable Tests =====

    @Test
    fun `formatDurationReadable with zero returns less than 1m`() {
        val result = TimeUtils.formatDurationReadable(0)
        assertEquals("<1m", result)
    }

    @Test
    fun `formatDurationReadable with less than a minute returns less than 1m`() {
        val result = TimeUtils.formatDurationReadable(30_000)
        assertEquals("<1m", result)
    }

    @Test
    fun `formatDurationReadable with minutes only returns Xm format`() {
        // 5 minutes = 300,000 ms
        val result = TimeUtils.formatDurationReadable(300_000)
        assertEquals("5m", result)
    }

    @Test
    fun `formatDurationReadable with hours and minutes returns Xh Ym format`() {
        // 2 hours 30 minutes = 9,000,000 ms
        val result = TimeUtils.formatDurationReadable(9_000_000)
        assertEquals("2h 30m", result)
    }

    // ===== getTodayDateString Tests =====

    @Test
    fun `getTodayDateString with default reset hour returns today date`() {
        val result = TimeUtils.getTodayDateString()
        val today = dateFormat.format(Calendar.getInstance().time)
        assertEquals(today, result)
    }

    @Test
    fun `getTodayDateString returns valid date format`() {
        val result = TimeUtils.getTodayDateString()
        // Should match YYYY-MM-DD pattern
        val pattern = Regex("\\d{4}-\\d{2}-\\d{2}")
        assertTrue("Date should match YYYY-MM-DD format", pattern.matches(result))
    }

    @Test
    fun `getTodayDateString with reset hour before current time returns today`() {
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)

        // If we're past hour 3, using reset hour 3 should still give today
        if (currentHour >= 3) {
            val result = TimeUtils.getTodayDateString(resetHour = 3)
            val expected = dateFormat.format(calendar.time)
            assertEquals(expected, result)
        }
    }

    // ===== getLastNDays Tests =====

    @Test
    fun `getLastNDays with 1 returns list with today`() {
        val result = TimeUtils.getLastNDays(1)
        assertEquals(1, result.size)
        assertEquals(TimeUtils.getTodayDateString(), result[0])
    }

    @Test
    fun `getLastNDays with 7 returns 7 days`() {
        val result = TimeUtils.getLastNDays(7)
        assertEquals(7, result.size)
    }

    @Test
    fun `getLastNDays returns dates in chronological order`() {
        val result = TimeUtils.getLastNDays(7)
        // First element should be oldest, last element should be today
        assertEquals(TimeUtils.getTodayDateString(), result.last())
    }

    @Test
    fun `getLastNDays dates are consecutive`() {
        val result = TimeUtils.getLastNDays(5)

        for (i in 0 until result.size - 1) {
            val current = TimeUtils.parseDate(result[i])
            val next = TimeUtils.parseDate(result[i + 1])

            assertNotNull(current)
            assertNotNull(next)

            current!!.add(Calendar.DAY_OF_YEAR, 1)
            assertEquals(
                "Days should be consecutive",
                dateFormat.format(current.time),
                result[i + 1]
            )
        }
    }

    @Test
    fun `getLastNDays with 0 returns empty list`() {
        val result = TimeUtils.getLastNDays(0)
        assertTrue(result.isEmpty())
    }

    // ===== isToday Tests =====

    @Test
    fun `isToday returns true for today date`() {
        val today = TimeUtils.getTodayDateString()
        assertTrue(TimeUtils.isToday(today))
    }

    @Test
    fun `isToday returns false for yesterday`() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = dateFormat.format(calendar.time)
        assertFalse(TimeUtils.isToday(yesterday))
    }

    // ===== getDateString Tests =====

    @Test
    fun `getDateString returns correct date for timestamp`() {
        val calendar = Calendar.getInstance()
        calendar.set(2024, Calendar.JANUARY, 15, 14, 30, 0)

        val result = TimeUtils.getDateString(calendar.timeInMillis)
        assertEquals("2024-01-15", result)
    }

    // ===== formatDateForDisplay Tests =====

    @Test
    fun `formatDateForDisplay returns abbreviated month format`() {
        val result = TimeUtils.formatDateForDisplay("2024-01-15")
        assertEquals("Jan 15", result)
    }

    @Test
    fun `formatDateForDisplay handles invalid date gracefully`() {
        val result = TimeUtils.formatDateForDisplay("invalid-date")
        assertEquals("invalid-date", result)
    }

    // ===== formatDateFull Tests =====

    @Test
    fun `formatDateFull returns full date format`() {
        val result = TimeUtils.formatDateFull("2024-01-15")
        assertEquals("January 15, 2024", result)
    }

    // ===== formatTime Tests =====

    @Test
    fun `formatTime returns HH colon MM format`() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 14)
        calendar.set(Calendar.MINUTE, 30)
        calendar.set(Calendar.SECOND, 0)

        val result = TimeUtils.formatTime(calendar.timeInMillis)
        assertEquals("14:30", result)
    }

    // ===== getDayOfWeek Tests =====

    @Test
    fun `getDayOfWeek returns correct day`() {
        // January 15, 2024 was a Monday (Calendar.MONDAY = 2)
        val result = TimeUtils.getDayOfWeek("2024-01-15")
        assertEquals(Calendar.MONDAY, result)
    }

    // ===== getDayOfMonth Tests =====

    @Test
    fun `getDayOfMonth returns correct day number`() {
        val result = TimeUtils.getDayOfMonth("2024-01-15")
        assertEquals(15, result)
    }

    // ===== getHourOfDay Tests =====

    @Test
    fun `getHourOfDay returns correct hour`() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 14)

        val result = TimeUtils.getHourOfDay(calendar.timeInMillis)
        assertEquals(14, result)
    }

    // ===== getStartOfDay Tests =====

    @Test
    fun `getStartOfDay returns midnight timestamp`() {
        val timestamp = TimeUtils.getStartOfDay("2024-01-15")
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }

        assertEquals(0, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, calendar.get(Calendar.MINUTE))
        assertEquals(0, calendar.get(Calendar.SECOND))
        assertEquals(0, calendar.get(Calendar.MILLISECOND))
    }

    @Test
    fun `getStartOfDay with reset hour returns correct timestamp`() {
        val timestamp = TimeUtils.getStartOfDay("2024-01-15", resetHour = 4)
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }

        assertEquals(4, calendar.get(Calendar.HOUR_OF_DAY))
    }

    // ===== getEndOfDay Tests =====

    @Test
    fun `getEndOfDay returns end of day timestamp`() {
        val start = TimeUtils.getStartOfDay("2024-01-15")
        val end = TimeUtils.getEndOfDay("2024-01-15")

        // End should be greater than start
        assertTrue(end > start)

        // Difference should be approximately 24 hours minus 1 millisecond
        val diffMs = end - start
        assertEquals(24 * 60 * 60 * 1000 - 1, diffMs)
    }

    // ===== getCurrentTimeMs Tests =====

    @Test
    fun `getCurrentTimeMs returns reasonable timestamp`() {
        val before = System.currentTimeMillis()
        val result = TimeUtils.getCurrentTimeMs()
        val after = System.currentTimeMillis()

        assertTrue(result >= before)
        assertTrue(result <= after)
    }
}
