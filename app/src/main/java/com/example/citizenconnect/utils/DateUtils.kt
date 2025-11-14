package com.example.smartcitizenconnect.utils

import java.text.SimpleDateFormat
import java.util.*

/**
 * Utility class for date formatting and manipulation
 */
object DateUtils {
    
    private const val SECOND_MILLIS = 1000
    private const val MINUTE_MILLIS = 60 * SECOND_MILLIS
    private const val HOUR_MILLIS = 60 * MINUTE_MILLIS
    private const val DAY_MILLIS = 24 * HOUR_MILLIS
    private const val WEEK_MILLIS = 7 * DAY_MILLIS
    private const val MONTH_MILLIS = 30 * DAY_MILLIS
    private const val YEAR_MILLIS = 365 * DAY_MILLIS

    /**
     * Get relative time string (e.g., "2 hours ago", "3 days ago")
     */
    fun getRelativeTimeString(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < MINUTE_MILLIS -> "Just now"
            diff < 2 * MINUTE_MILLIS -> "1 minute ago"
            diff < HOUR_MILLIS -> "${diff / MINUTE_MILLIS} minutes ago"
            diff < 2 * HOUR_MILLIS -> "1 hour ago"
            diff < DAY_MILLIS -> "${diff / HOUR_MILLIS} hours ago"
            diff < 2 * DAY_MILLIS -> "1 day ago"
            diff < WEEK_MILLIS -> "${diff / DAY_MILLIS} days ago"
            diff < 2 * WEEK_MILLIS -> "1 week ago"
            diff < MONTH_MILLIS -> "${diff / WEEK_MILLIS} weeks ago"
            diff < 2 * MONTH_MILLIS -> "1 month ago"
            diff < YEAR_MILLIS -> "${diff / MONTH_MILLIS} months ago"
            diff < 2 * YEAR_MILLIS -> "1 year ago"
            else -> "${diff / YEAR_MILLIS} years ago"
        }
    }

    /**
     * Format timestamp to readable date string
     */
    fun formatDate(timestamp: Long, pattern: String = "MMM dd, yyyy"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Format timestamp to readable date and time string
     */
    fun formatDateTime(timestamp: Long, pattern: String = "MMM dd, yyyy 'at' hh:mm a"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Format timestamp to time string
     */
    fun formatTime(timestamp: Long, pattern: String = "hh:mm a"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Get current timestamp
     */
    fun getCurrentTimestamp(): Long {
        return System.currentTimeMillis()
    }

    /**
     * Check if timestamp is today
     */
    fun isToday(timestamp: Long): Boolean {
        val now = Calendar.getInstance()
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }
        
        return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Check if timestamp is yesterday
     */
    fun isYesterday(timestamp: Long): Boolean {
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }
        
        return yesterday.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                yesterday.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Get relative time string with more context
     */
    fun getDetailedRelativeTimeString(timestamp: Long): String {
        return when {
            isToday(timestamp) -> "Today at ${formatTime(timestamp)}"
            isYesterday(timestamp) -> "Yesterday at ${formatTime(timestamp)}"
            else -> getRelativeTimeString(timestamp)
        }
    }
}

