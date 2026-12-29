package com.example

import com.example.data.repository.ScheduleTimeMatcher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ScheduleTimeMatcherTest {
    @Test
    fun overnightWindowContinuesIntoFollowingDay() {
        val saturdayOnly = 1 shl 0

        assertTrue(
            ScheduleTimeMatcher.isInside(
                saturdayOnly, 22 * 60, 2 * 60, Calendar.SATURDAY, 23 * 60,
            )
        )
        assertTrue(
            ScheduleTimeMatcher.isInside(
                saturdayOnly, 22 * 60, 2 * 60, Calendar.SUNDAY, 60,
            )
        )
        assertFalse(
            ScheduleTimeMatcher.isInside(
                saturdayOnly, 22 * 60, 2 * 60, Calendar.SUNDAY, 3 * 60,
            )
        )
    }

    @Test
    fun daytimeWindowOnlyAppliesOnSelectedDay() {
        val mondayOnly = 1 shl 2

        assertTrue(
            ScheduleTimeMatcher.isInside(
                mondayOnly, 9 * 60, 17 * 60, Calendar.MONDAY, 12 * 60,
            )
        )
        assertFalse(
            ScheduleTimeMatcher.isInside(
                mondayOnly, 9 * 60, 17 * 60, Calendar.TUESDAY, 12 * 60,
            )
        )
        assertFalse(
            ScheduleTimeMatcher.isInside(
                mondayOnly, 9 * 60, 17 * 60, Calendar.MONDAY, 18 * 60,
            )
        )
    }

    @Test
    fun invalidTimeValuesNeverMatch() {
        assertFalse(
            ScheduleTimeMatcher.isInside(
                1, -1, 120, Calendar.SATURDAY, 60,
            )
        )
        assertFalse(
            ScheduleTimeMatcher.isInside(
                1, 22 * 60, 120, Calendar.SATURDAY, 1440,
            )
        )
    }
}
