package com.pixelplanner

import com.pixelplanner.util.DateTimeUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class DateTimeUtilTest {
    private val utc = ZoneId.of("UTC")

    @Test
    fun roundTripEpochMillis() {
        val dt = LocalDateTime.of(2026, 9, 24, 10, 30)
        val millis = DateTimeUtil.toEpochMillis(dt, utc)
        assertEquals(dt, DateTimeUtil.toLocalDateTime(millis, utc))
    }

    @Test
    fun startOfDayZeroesTime() {
        val millis = DateTimeUtil.toEpochMillis(LocalDate.of(2026, 9, 24), LocalTime.of(15, 45), utc)
        val start = DateTimeUtil.startOfDay(millis, utc)
        assertEquals(LocalTime.MIDNIGHT, DateTimeUtil.toLocalDateTime(start, utc).toLocalTime())
    }

    @Test
    fun formatRangeSameDayUsesDash() {
        val start = DateTimeUtil.toEpochMillis(LocalDate.of(2026, 9, 24), LocalTime.of(10, 0), utc)
        val end = DateTimeUtil.toEpochMillis(LocalDate.of(2026, 9, 24), LocalTime.of(12, 0), utc)
        val range = DateTimeUtil.formatRange(start, end, utc)!!
        assertEquals("24 сентября, 10:00–12:00", range)
    }

    @Test
    fun formatRangeNullStartIsNull() {
        assertNull(DateTimeUtil.formatRange(null, 123L, utc))
    }
}
