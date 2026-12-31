package com.example.data.repository

import java.util.Calendar

/**
 * Evaluates weekly access windows. Weekday mask bit order is Saturday=0,
 * Sunday=1, Monday=2, ... Friday=6, matching the schedule editor.
 */
internal object ScheduleTimeMatcher {
    fun isInside(
        daysMask: Int,
        startMinutes: Int,
        endMinutes: Int,
        dayOfWeek: Int,
        minuteOfDay: Int,
    ): Boolean {
        if (daysMask == 0 || startMinutes !in 0..1439 ||
            endMinutes !in 0..1439 || minuteOfDay !in 0..1439
        ) return false

        val todayBit = dayBit(dayOfWeek) ?: return false
        val todaySelected = (daysMask and (1 shl todayBit)) != 0

        return if (startMinutes <= endMinutes) {
            todaySelected && minuteOfDay in startMinutes..endMinutes
        } else {
            // An overnight window belongs to the day on which it started.
            val previousBit = (todayBit + 6) % 7
            val previousDaySelected = (daysMask and (1 shl previousBit)) != 0
            (todaySelected && minuteOfDay >= startMinutes) ||
                (previousDaySelected && minuteOfDay <= endMinutes)
        }
    }

    private fun dayBit(dayOfWeek: Int): Int? = when (dayOfWeek) {
        Calendar.SATURDAY -> 0
        Calendar.SUNDAY -> 1
        Calendar.MONDAY -> 2
        Calendar.TUESDAY -> 3
        Calendar.WEDNESDAY -> 4
        Calendar.THURSDAY -> 5
        Calendar.FRIDAY -> 6
        else -> null
    }
}
