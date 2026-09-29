package com.pixelplanner

import com.pixelplanner.ui.timeline.AxisTick
import com.pixelplanner.ui.timeline.DEFAULT_PX_PER_HOUR
import com.pixelplanner.ui.timeline.MAX_PX_PER_HOUR
import com.pixelplanner.ui.timeline.MIN_PX_PER_HOUR
import com.pixelplanner.ui.timeline.SNAP_MS
import com.pixelplanner.ui.timeline.packLanes
import com.pixelplanner.ui.timeline.snap
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineModelTest {
    @Test
    fun snapRoundsToNearestQuarterHour() {
        assertEquals(0L, snap(7L * 60_000))          // 7 min -> 0
        assertEquals(SNAP_MS, snap(8L * 60_000))     // 8 min -> 15
        assertEquals(SNAP_MS, snap(SNAP_MS))         // exact stays
    }

    @Test
    fun axisTickGetsCoarserAsZoomDecreases() {
        // Very zoomed in -> hour ticks; very zoomed out -> coarse (day/week/month).
        assertEquals(AxisTick.HOUR, AxisTick.forZoom(MAX_PX_PER_HOUR))
        val zoomedOut = AxisTick.forZoom(MIN_PX_PER_HOUR)
        assertTrue(zoomedOut.stepMs >= AxisTick.DAY.stepMs)
    }

    @Test
    fun defaultZoomIsWithinBounds() {
        assertTrue(DEFAULT_PX_PER_HOUR in MIN_PX_PER_HOUR..MAX_PX_PER_HOUR)
    }

    @Test
    fun nonOverlappingTasksShareASingleLane() {
        // Three back-to-back intervals never overlap -> one lane.
        val (lanes, count) = packLanes(listOf(0L to 10L, 10L to 20L, 20L to 30L))
        assertEquals(1, count)
        assertArrayEquals(intArrayOf(0, 0, 0), lanes)
    }

    @Test
    fun overlappingTasksGoToSeparateLanes() {
        // All three overlap the same instant -> three lanes.
        val (lanes, count) = packLanes(listOf(0L to 30L, 5L to 25L, 10L to 20L))
        assertEquals(3, count)
        assertEquals(setOf(0, 1, 2), lanes.toSet())
    }

    @Test
    fun touchingEdgesAreNotAnOverlap() {
        // end == next start is treated as non-overlapping, so both fit one lane.
        val (_, count) = packLanes(listOf(0L to 10L, 10L to 20L))
        assertEquals(1, count)
    }

    @Test
    fun lanesAreReturnedInInputOrder() {
        // Input isn't start-sorted; lane[i] must still describe intervals[i].
        val (lanes, count) = packLanes(listOf(10L to 20L, 0L to 30L))
        assertEquals(2, count)
        // The wide [0,30] interval overlaps [10,20], so they must differ.
        assertTrue(lanes[0] != lanes[1])
    }
}
