package com.screenclock.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Utility functions for time formatting and date operations.
 */
object TimeUtils {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDateFormat = SimpleDateFormat("MMM d", Locale.US)
    private val fullDateFormat = SimpleDateFormat("MMMM d, yyyy", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
    private val time12HourFormat = SimpleDateFormat("h:mm a", Locale.US)

    /**
     * Format duration in milliseconds to HH:MM:SS or MM:SS format.
     */
    fun formatDuration(durationMs: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60

        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    /**
     * Format duration in a human-readable way (e.g., "2h 30m").
     */
    fun formatDurationReadable(durationMs: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60

        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            else -> "<1m"
        }
    }

    /**
     * Get today's date string in YYYY-MM-DD format.
     */
    fun getTodayDateString(resetHour: Int = 0): String {
        val calendar = Calendar.getInstance()

        // If before reset hour, consider it as previous day
        if (resetHour > 0 && calendar.get(Calendar.HOUR_OF_DAY) < resetHour) {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        return dateFormat.format(calendar.time)
    }

    /**
     * Get yesterday's date string in YYYY-MM-DD format.
     */
    fun getYesterdayDateString(resetHour: Int = 0): String {
        val calendar = Calendar.getInstance()

        // If before reset hour, consider it as previous day
        if (resetHour > 0 && calendar.get(Calendar.HOUR_OF_DAY) < resetHour) {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Go back one more day to get yesterday
        calendar.add(Calendar.DAY_OF_YEAR, -1)

        return dateFormat.format(calendar.time)
    }

    /**
     * Get date string for a specific timestamp.
     */
    fun getDateString(timestampMs: Long, resetHour: Int = 0): String {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestampMs
        }

        // If before reset hour, consider it as previous day
        if (resetHour > 0 && calendar.get(Calendar.HOUR_OF_DAY) < resetHour) {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        return dateFormat.format(calendar.time)
    }

    /**
     * Get the current timestamp in milliseconds.
     */
    fun getCurrentTimeMs(): Long = System.currentTimeMillis()

    /**
     * Format date for display (e.g., "Jan 15").
     */
    fun formatDateForDisplay(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString)
            date?.let { displayDateFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    /**
     * Format date for full display (e.g., "January 15, 2024").
     */
    fun formatDateFull(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString)
            date?.let { fullDateFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    /**
     * Format timestamp to time string (e.g., "14:30").
     */
    fun formatTime(timestampMs: Long): String {
        return timeFormat.format(Date(timestampMs))
    }

    /**
     * Format timestamp to 12-hour time string (e.g., "2:30 PM").
     */
    fun formatTime12Hour(timestampMs: Long): String {
        return time12HourFormat.format(Date(timestampMs))
    }

    /**
     * Get a list of date strings for the last N days.
     */
    fun getLastNDays(n: Int, resetHour: Int = 0): List<String> {
        val dates = mutableListOf<String>()
        val calendar = Calendar.getInstance()

        // Adjust for reset hour if needed
        if (resetHour > 0 && calendar.get(Calendar.HOUR_OF_DAY) < resetHour) {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        for (i in 0 until n) {
            dates.add(dateFormat.format(calendar.time))
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        return dates.reversed()
    }

    /**
     * Get the day of week (1 = Sunday, 7 = Saturday).
     */
    fun getDayOfWeek(dateString: String): Int {
        return try {
            val date = dateFormat.parse(dateString)
            val calendar = Calendar.getInstance().apply {
                if (date != null) {
                    time = date
                }
            }
            calendar.get(Calendar.DAY_OF_WEEK)
        } catch (e: Exception) {
            1
        }
    }

    /**
     * Get the day of month (1-31).
     */
    fun getDayOfMonth(dateString: String): Int {
        return try {
            val date = dateFormat.parse(dateString)
            val calendar = Calendar.getInstance().apply {
                if (date != null) {
                    time = date
                }
            }
            calendar.get(Calendar.DAY_OF_MONTH)
        } catch (e: Exception) {
            1
        }
    }

    /**
     * Get the hour of day (0-23) from a timestamp.
     */
    fun getHourOfDay(timestampMs: Long): Int {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestampMs
        }
        return calendar.get(Calendar.HOUR_OF_DAY)
    }

    /**
     * Parse date string to Calendar.
     */
    fun parseDate(dateString: String): Calendar? {
        return try {
            val date = dateFormat.parse(dateString)
            Calendar.getInstance().apply {
                if (date != null) {
                    time = date
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Check if the date is today.
     */
    fun isToday(dateString: String, resetHour: Int = 0): Boolean {
        return dateString == getTodayDateString(resetHour)
    }

    /**
     * Get start of day timestamp for a given date string.
     */
    fun getStartOfDay(dateString: String, resetHour: Int = 0): Long {
        return try {
            val date = dateFormat.parse(dateString)
            val calendar = Calendar.getInstance().apply {
                if (date != null) {
                    time = date
                }
                set(Calendar.HOUR_OF_DAY, resetHour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            calendar.timeInMillis
        } catch (e: Exception) {
            0L
        }
    }

    /**
     * Get end of day timestamp for a given date string.
     */
    fun getEndOfDay(dateString: String, resetHour: Int = 0): Long {
        return try {
            val date = dateFormat.parse(dateString)
            val calendar = Calendar.getInstance().apply {
                if (date != null) {
                    time = date
                }
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, resetHour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            calendar.timeInMillis - 1
        } catch (e: Exception) {
            Long.MAX_VALUE
        }
    }

    /**
     * Format an hour (0-23) to 12-hour format with AM/PM (e.g., "9 AM", "1 PM").
     */
    fun formatHour12(hour: Int): String {
        return when {
            hour == 0 -> "12 AM"
            hour < 12 -> "$hour AM"
            hour == 12 -> "12 PM"
            else -> "${hour - 12} PM"
        }
    }

    /**
     * Format an hour range (0-23) to 12-hour format (e.g., "9 AM - 10 AM").
     */
    fun formatHourRange12(hour: Int): String {
        val startHour = formatHour12(hour)
        val endHour = formatHour12((hour + 1) % 24)
        return "$startHour - $endHour"
    }
}
