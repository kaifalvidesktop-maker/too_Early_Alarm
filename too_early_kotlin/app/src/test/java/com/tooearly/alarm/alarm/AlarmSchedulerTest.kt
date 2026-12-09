package com.tooearly.alarm.alarm

import com.tooearly.alarm.data.AlarmModel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmSchedulerTest {
    private val zone = ZoneId.systemDefault()
    private fun ms(y: Int, mo: Int, d: Int, h: Int, mi: Int) =
        LocalDateTime.of(y, mo, d, h, mi).atZone(zone).toInstant().toEpochMilli()
    private val a = AlarmModel(1, 5, 0)

    @Test fun laterToday() =
        assertEquals(ms(2026, 12, 9, 5, 0), AlarmScheduler.nextTriggerMillis(a, ms(2026, 12, 9, 4, 0)))

    @Test fun tomorrowWhenPassed() =
        assertEquals(ms(2026, 12, 10, 5, 0), AlarmScheduler.nextTriggerMillis(a, ms(2026, 12, 9, 6, 0)))

    @Test fun exactlyNowGoesTomorrow() =
        assertEquals(ms(2026, 12, 10, 5, 0), AlarmScheduler.nextTriggerMillis(a, ms(2026, 12, 9, 5, 0)))

    @Test fun mondayOnlyFromWednesday() =
        assertEquals(
            ms(2026, 12, 14, 5, 0),
            AlarmScheduler.nextTriggerMillis(a.copy(days = setOf(1)), ms(2026, 12, 9, 6, 0))
        )
}
