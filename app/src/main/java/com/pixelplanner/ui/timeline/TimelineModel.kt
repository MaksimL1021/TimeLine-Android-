package com.pixelplanner.ui.timeline

import com.pixelplanner.util.DateTimeUtil
import java.time.ZoneId
import kotlin.math.roundToLong

/** Milliseconds in one hour — the timeline's base unit is the hour. */
const val MS_PER_HOUR = 60L * 60L * 1000L
const val MS_PER_DAY = 24L * MS_PER_HOUR

/** Zoom is expressed as pixels-per-hour; these bounds cover months → minutes. */
const val MIN_PX_PER_HOUR = 0.6f      // very zoomed out: ~months visible
const val MAX_PX_PER_HOUR = 240f      // very zoomed in: minutes visible
const val DEFAULT_PX_PER_HOUR = 24f   // ~a few days visible

/** Snap dragged/resized edges to this grid (15 minutes) for tidy scheduling. */
const val SNAP_MS = 15L * 60L * 1000L

fun snap(millis: Long): Long = (millis.toDouble() / SNAP_MS).roundToLong() * SNAP_MS

/**
 * Greedy lane packing for the timeline. Intervals that don't overlap in time share a lane
 * (row); intervals that overlap are pushed to separate lanes so bars never draw on top of
 * each other. Returns the lane index per input interval (by original position) and the
 * total number of lanes used.
 *
 * Intervals are placed in start order, each into the first lane whose last interval has
 * already ended (touching edges — `start == laneEnd` — are treated as non-overlapping).
 */
fun packLanes(intervals: List<Pair<Long, Long>>): Pair<IntArray, Int> {
    val lane = IntArray(intervals.size)
    val laneEnds = ArrayList<Long>()
    val order = intervals.indices.sortedBy { intervals[it].first }
    for (i in order) {
        val start = intervals[i].first
        val end = maxOf(intervals[i].second, start)
        var placed = -1
        for (l in laneEnds.indices) {
            if (start >= laneEnds[l]) {
                laneEnds[l] = end
                placed = l
                break
            }
        }
        if (placed < 0) {
            laneEnds.add(end)
            placed = laneEnds.size - 1
        }
        lane[i] = placed
    }
    return lane to laneEnds.size
}

/**
 * Step (ms) between labels on the hour row of the time axis, chosen from the current zoom so
 * two adjacent labels stay at least [minLabelPx] apart (the measured width of a time label
 * plus a gap). This yields two-hour steps at the default zoom, one-hour steps once zoomed in,
 * and progressively coarser multiples as the view zooms out — so labels never overlap.
 */
fun timeStepMs(pxPerHour: Float, minLabelPx: Float): Long {
    val stepHours = longArrayOf(1, 2, 3, 6, 12, 24, 48, 24 * 7)
    val hours = stepHours.firstOrNull { it * pxPerHour >= minLabelPx } ?: stepHours.last()
    return hours * MS_PER_HOUR
}

/** Granularity of the time axis labels, chosen from the current zoom. */
enum class AxisTick(val stepMs: Long) {
    HOUR(MS_PER_HOUR),
    SIX_HOURS(6 * MS_PER_HOUR),
    DAY(MS_PER_DAY),
    WEEK(7 * MS_PER_DAY),
    MONTH(30 * MS_PER_DAY);

    companion object {
        /** Pick a tick step so labels stay ~64px+ apart at the given zoom. */
        fun forZoom(pxPerHour: Float): AxisTick {
            val minLabelPx = 64f
            return entries.firstOrNull { tick ->
                (tick.stepMs.toFloat() / MS_PER_HOUR) * pxPerHour >= minLabelPx
            } ?: MONTH
        }
    }
}

fun axisLabel(epochMillis: Long, tick: AxisTick, zone: ZoneId = ZoneId.systemDefault()): String =
    when (tick) {
        AxisTick.HOUR, AxisTick.SIX_HOURS -> DateTimeUtil.formatTime(epochMillis, zone)
        AxisTick.DAY, AxisTick.WEEK -> DateTimeUtil.formatDateShort(epochMillis, zone)
        AxisTick.MONTH -> DateTimeUtil.formatMonthYear(epochMillis, zone)
    }
