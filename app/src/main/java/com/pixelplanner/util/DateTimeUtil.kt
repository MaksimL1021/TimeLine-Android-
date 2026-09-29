package com.pixelplanner.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * All task times are stored as epoch millis (UTC). Conversions to/from the wall clock
 * use the device's current [ZoneId] so the app behaves correctly if the system time or
 * zone changes. Kept as pure functions so they can be unit-tested off-device.
 */
object DateTimeUtil {

    private val dayMonth: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
    private val dayMonthShort: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM", Locale("ru"))
    private val timeFmt: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", Locale("ru"))
    private val monthYear: DateTimeFormatter =
        DateTimeFormatter.ofPattern("LLLL yyyy", Locale("ru"))

    fun toLocalDateTime(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zone)

    fun toEpochMillis(dateTime: LocalDateTime, zone: ZoneId = ZoneId.systemDefault()): Long =
        dateTime.atZone(zone).toInstant().toEpochMilli()

    fun toEpochMillis(date: LocalDate, time: LocalTime, zone: ZoneId = ZoneId.systemDefault()): Long =
        toEpochMillis(LocalDateTime.of(date, time), zone)

    fun formatDate(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        toLocalDateTime(epochMillis, zone).format(dayMonth)

    fun formatDateShort(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        toLocalDateTime(epochMillis, zone).format(dayMonthShort)

    fun formatTime(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        toLocalDateTime(epochMillis, zone).format(timeFmt)

    fun formatMonthYear(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        toLocalDateTime(epochMillis, zone).format(monthYear)

    /** "24 сентября, 10:00–12:00" or "24 сентября 10:00" when no end. */
    fun formatRange(
        start: Long?,
        end: Long?,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String? {
        if (start == null) return null
        val startStr = "${formatDate(start, zone)}, ${formatTime(start, zone)}"
        if (end == null) return startStr
        val startDate = toLocalDateTime(start, zone).toLocalDate()
        val endDate = toLocalDateTime(end, zone).toLocalDate()
        return if (startDate == endDate) {
            "$startStr–${formatTime(end, zone)}"
        } else {
            "$startStr → ${formatDate(end, zone)}, ${formatTime(end, zone)}"
        }
    }

    fun startOfDay(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val date = toLocalDateTime(epochMillis, zone).toLocalDate()
        return toEpochMillis(date.atStartOfDay(), zone)
    }
}
