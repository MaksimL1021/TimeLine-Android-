package com.pixelplanner.ui.timeline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixelplanner.domain.model.Task
import com.pixelplanner.domain.model.Topic
import com.pixelplanner.ui.components.PixelEmptyState
import com.pixelplanner.ui.tasks.ConfirmDeleteDialog
import com.pixelplanner.ui.tasks.TaskEditorDialog
import com.pixelplanner.ui.workspace.WorkspaceViewModel
import com.pixelplanner.util.DateTimeUtil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * "Таймлайн" — scheduled tasks laid out on a horizontal time axis.
 *
 * Coordinate model: content-x for an instant t is `(t - origin)/hour * pxPerHour`. Panning
 * adjusts [scrollX]/[scrollY]; pinch adjusts [pxPerHour] around the gesture centroid. A bar
 * can be dragged (moves start+end together) or resized from either edge (left moves start,
 * right moves end). Edits snap to 15-minute steps and persist via the ViewModel; a dropped
 * bar holds its new spot optimistically until the persisted value flows back.
 */
@Composable
fun TimelineTab(
    vm: WorkspaceViewModel,
    scheduledTasks: List<Task>,
    unscheduledTasks: List<Task>,
    topics: List<Topic>,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // The header stacks two rows: dates on top, the hour scale beneath.
    val dateRowHeightDp = 24.dp
    val headerHeightDp = 50.dp
    val rowHeightPx = with(density) { 56.dp.toPx() }
    val dateRowHeightPx = with(density) { dateRowHeightDp.toPx() }
    val headerHeightPx = with(density) { headerHeightDp.toPx() }
    val barInsetPx = with(density) { 6.dp.toPx() }
    val bottomPadPx = with(density) { 96.dp.toPx() }
    val minZoom = MIN_PX_PER_HOUR * density.density
    val maxZoom = MAX_PX_PER_HOUR * density.density

    // Origin is the left edge of the content (content-x 0). We anchor it to the start of the
    // earliest task's day, but never later than today, so "today" is always on-screen and
    // reachable even when every task is in the future.
    val origin = remember(scheduledTasks) {
        val earliest = scheduledTasks.mapNotNull { it.startDateTime }.minOrNull()
            ?: System.currentTimeMillis()
        DateTimeUtil.startOfDay(minOf(earliest, System.currentTimeMillis()))
    }

    // Lane-pack scheduled tasks so ones that don't overlap in time share a row and
    // overlapping ones fall onto separate rows (never drawn on top of each other).
    val scheduled = remember(scheduledTasks) { scheduledTasks.filter { it.isScheduled } }
    val lanePack = remember(scheduled) {
        packLanes(scheduled.map { it.startDateTime!! to it.endDateTime!! })
    }
    val lanes = lanePack.first
    val laneCount = lanePack.second

    var pxPerHour by remember { mutableFloatStateOf(DEFAULT_PX_PER_HOUR * density.density) }
    var scrollX by remember { mutableFloatStateOf(0f) }
    var scrollY by remember { mutableFloatStateOf(0f) }

    var editing by remember { mutableStateOf<Task?>(null) }
    var creatingAt by remember { mutableStateOf<Long?>(null) }
    var pendingDelete by remember { mutableStateOf<Task?>(null) }
    var showPicker by remember { mutableStateOf(false) }
    // Live "HH:mm" readout shown while a bar is being moved/resized (null = no drag).
    var dragInfo by remember { mutableStateOf<String?>(null) }

    // Minimum on-screen bar width so even a 15-min task stays easy to grab and resize.
    val minBarWidthPx = with(density) { 32.dp.toPx() }

    fun contentX(millis: Long): Float = (millis - origin).toFloat() / MS_PER_HOUR * pxPerHour
    fun millisAtContentX(x: Float): Long = origin + (x / pxPerHour * MS_PER_HOUR).toLong()

    // Open scrolled to today. Runs once, but keyed on `origin` so it re-fires if the real
    // task list (and thus origin) arrives after the first empty composition.
    var didInitialScroll by remember { mutableStateOf(false) }
    LaunchedEffect(origin) {
        if (!didInitialScroll) {
            scrollX = max(0f, contentX(DateTimeUtil.startOfDay(System.currentTimeMillis())))
            didInitialScroll = true
        }
    }

    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurface

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val viewportHeightPx = constraints.maxHeight.toFloat()
        val contentHeightPx = headerHeightPx + laneCount * rowHeightPx + bottomPadPx
        val maxScrollY = max(0f, contentHeightPx - viewportHeightPx)
        val clampedScrollY = scrollY.coerceIn(0f, maxScrollY)

        if (scheduledTasks.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PixelEmptyState(
                    emoji = "🗓️",
                    title = "Нет запланированных задач",
                    subtitle = "Добавь задаче дату и время, чтобы увидеть её здесь",
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInput(maxScrollY) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        if (zoom != 1f) {
                            val newZoom = (pxPerHour * zoom).coerceIn(minZoom, maxZoom)
                            val contentUnderCentroid = scrollX + centroid.x
                            scrollX = contentUnderCentroid * (newZoom / pxPerHour) - centroid.x
                            pxPerHour = newZoom
                        }
                        scrollX = max(0f, scrollX - pan.x)
                        scrollY = (scrollY - pan.y).coerceIn(0f, maxScrollY)
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawTimeAxis(
                    origin = origin,
                    pxPerHour = pxPerHour,
                    scrollX = scrollX,
                    dateRowHeightPx = dateRowHeightPx,
                    headerHeightPx = headerHeightPx,
                    tickColor = tickColor,
                    gridColor = gridColor,
                    labelColor = labelColor,
                )
            }

            // Bars live below the header and are clipped to that area so they never slide
            // up over the time-axis labels when scrolled.
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(top = headerHeightDp)
                    .clipToBounds(),
            ) {
                scheduled.forEachIndexed { index, task ->
                    if (task.startDateTime == null || task.endDateTime == null) {
                        return@forEachIndexed
                    }
                    // key() ties each bar's remembered drag state to its task id, not its slot
                    // position. Without it a reschedule (which reorders the start-sorted list)
                    // would hand a bar's in-flight state to a different task and reset it.
                    key(task.id) {
                        TaskBar(
                            task = task,
                            density = density,
                            origin = origin,
                            pxPerHour = pxPerHour,
                            scrollX = scrollX,
                            minBarWidthPx = minBarWidthPx,
                            yTopPx = lanes[index] * rowHeightPx - clampedScrollY + barInsetPx,
                            heightPx = rowHeightPx - barInsetPx * 2,
                            onDragInfo = { dragInfo = it },
                            onTap = { editing = task },
                            onReschedule = { newStart, newEnd ->
                                vm.reschedule(task.id, newStart, newEnd)
                            },
                        )
                    }
                }
            }
        }

        // Live time readout while dragging/resizing a bar.
        dragInfo?.let { info ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = headerHeightDp + 6.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    info,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(onClick = {
                scrollX = max(0f, contentX(DateTimeUtil.startOfDay(System.currentTimeMillis())))
            }) {
                Icon(Icons.Default.Today, contentDescription = null)
                Text("Сегодня", modifier = Modifier.padding(start = 6.dp))
            }
            FilledTonalButton(onClick = {
                creatingAt = snap(millisAtContentX(scrollX + pxPerHour))
            }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Задача", modifier = Modifier.padding(start = 6.dp))
            }
            FilledTonalButton(onClick = { showPicker = true }) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                Text("Из списка", modifier = Modifier.padding(start = 6.dp))
            }
        }
    }

    if (showPicker) {
        TimelinePickerDialog(
            tasks = unscheduledTasks,
            onDismiss = { showPicker = false },
            onPick = { task ->
                // Drop the task onto the timeline with a default 1-hour block near the left
                // of the current view; the user then stretches it with the side handles.
                val start = snap(millisAtContentX(scrollX + pxPerHour))
                vm.reschedule(task.id, start, start + MS_PER_HOUR)
                showPicker = false
            },
        )
    }

    editing?.let { task ->
        TaskEditorDialog(
            initial = task,
            workspaceId = vm.workspaceId,
            topics = topics,
            onDismiss = { editing = null },
            onSave = { vm.updateTask(it); editing = null },
            onDelete = { pendingDelete = it; editing = null },
        )
    }

    creatingAt?.let { startMs ->
        TaskEditorDialog(
            initial = Task(
                workspaceId = vm.workspaceId,
                title = "",
                startDateTime = startMs,
                endDateTime = startMs + MS_PER_HOUR,
            ),
            workspaceId = vm.workspaceId,
            topics = topics,
            onDismiss = { creatingAt = null },
            onSave = { vm.createTask(it); creatingAt = null },
        )
    }

    pendingDelete?.let { task ->
        ConfirmDeleteDialog(
            taskTitle = task.title,
            onConfirm = { vm.deleteTask(task); pendingDelete = null },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun TaskBar(
    task: Task,
    density: Density,
    origin: Long,
    pxPerHour: Float,
    scrollX: Float,
    minBarWidthPx: Float,
    yTopPx: Float,
    heightPx: Float,
    onDragInfo: (String?) -> Unit,
    onTap: () -> Unit,
    onReschedule: (start: Long, end: Long) -> Unit,
) {
    val msPerPx = MS_PER_HOUR.toFloat() / pxPerHour
    val persistedStart = task.startDateTime ?: 0L
    val persistedEnd = task.endDateTime ?: 0L

    // Optimistic override: once a drag/resize is committed we keep drawing the new position
    // while the (async) DB write round-trips, then drop the override the moment the model
    // catches up. Without this the bar would flash back to its old spot for the frames
    // between release and the flow re-emitting — the "throws it back" bug.
    var override by remember(task.id) { mutableStateOf<Pair<Long, Long>?>(null) }
    override?.let { (os, oe) ->
        if (persistedStart == os && persistedEnd == oe) override = null
    }
    val baseStart = override?.first ?: persistedStart
    val baseEnd = override?.second ?: persistedEnd

    // Live drag offsets (px), applied to the bar while a gesture is in progress and
    // committed on release. This makes the bar visibly stretch/move under the finger.
    var moveDx by remember(task.id) { mutableFloatStateOf(0f) }
    var startDx by remember(task.id) { mutableFloatStateOf(0f) }
    var endDx by remember(task.id) { mutableFloatStateOf(0f) }

    fun contentX(millis: Long): Float = (millis - origin).toFloat() / MS_PER_HOUR * pxPerHour
    val baseLeft = contentX(baseStart) - scrollX
    val baseWidth = max((baseEnd - baseStart).toFloat() / MS_PER_HOUR * pxPerHour, minBarWidthPx)

    val minBarPx = with(density) { 8.dp.toPx() }
    val effXLeft = baseLeft + moveDx + startDx
    val effWidthPx = (baseWidth - startDx + endDx).coerceAtLeast(minBarPx)

    val widthDp = with(density) { effWidthPx.toDp() }
    val heightDp = with(density) { heightPx.toDp() }
    // Handles shrink for narrow bars so a middle drag area (to move the whole task) survives.
    val handleDp = minOf(18.dp, widthDp / 3f)
    val gripColor =
        if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = Modifier
            .offset { IntOffset(effXLeft.roundToInt(), yTopPx.roundToInt()) }
            .size(widthDp, heightDp)
            .background(
                if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.primary,
                RoundedCornerShape(6.dp),
            )
            .border(2.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(6.dp))
            .pointerInput(task.id, pxPerHour, baseStart, baseEnd) {
                // Commit the whole-bar move: snap the new start, keep the block's duration,
                // hold the result optimistically, then persist. Commit on cancel too so an
                // interrupted gesture never silently discards the edit.
                fun commitMove() {
                    val duration = baseEnd - baseStart
                    val newStart = snap(baseStart + (moveDx * msPerPx).toLong())
                    override = newStart to (newStart + duration)
                    moveDx = 0f
                    onDragInfo(null)
                    onReschedule(newStart, newStart + duration)
                }
                detectDragGestures(
                    onDragEnd = { commitMove() },
                    onDragCancel = { commitMove() },
                ) { change, drag ->
                    change.consume()
                    moveDx += drag.x
                    val ns = snap(baseStart + (moveDx * msPerPx).toLong())
                    val ne = ns + (baseEnd - baseStart)
                    onDragInfo(DateTimeUtil.formatTime(ns) + "–" + DateTimeUtil.formatTime(ne))
                }
            }
            .pointerInput(task.id) { detectTapGestures(onTap = { onTap() }) },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Title sits inside the bar. Small padding keeps it clear of the edge grips
        // (which hug the very edges) while leaving as much room as possible for text.
        Text(
            task.title.ifBlank { "Без названия" },
            modifier = Modifier.padding(horizontal = 9.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        // Left-edge handle (moves start only); grip hugs the left edge. Start can't cross
        // within one snap-step of the end, so the block never inverts or vanishes.
        fun commitResizeStart() {
            val newStart = snap(baseStart + (startDx * msPerPx).toLong()).coerceAtMost(baseEnd - SNAP_MS)
            override = newStart to baseEnd
            startDx = 0f
            onDragInfo(null)
            onReschedule(newStart, baseEnd)
        }
        ResizeHandle(
            align = Alignment.CenterStart,
            gripAlign = Alignment.CenterStart,
            widthDp = handleDp,
            heightDp = heightDp,
            gripColor = gripColor,
            resetKey = listOf(task.id, pxPerHour, baseStart, baseEnd),
            onDragBy = {
                startDx += it
                val newStart = snap(baseStart + (startDx * msPerPx).toLong()).coerceAtMost(baseEnd - SNAP_MS)
                onDragInfo(DateTimeUtil.formatTime(newStart))
            },
            onEnd = { commitResizeStart() },
            onCancel = { commitResizeStart() },
        )
        // Right-edge handle (moves end only); grip hugs the right edge.
        fun commitResizeEnd() {
            val newEnd = snap(baseEnd + (endDx * msPerPx).toLong()).coerceAtLeast(baseStart + SNAP_MS)
            override = baseStart to newEnd
            endDx = 0f
            onDragInfo(null)
            onReschedule(baseStart, newEnd)
        }
        ResizeHandle(
            align = Alignment.CenterEnd,
            gripAlign = Alignment.CenterEnd,
            widthDp = handleDp,
            heightDp = heightDp,
            gripColor = gripColor,
            resetKey = listOf(task.id, pxPerHour, baseStart, baseEnd),
            onDragBy = {
                endDx += it
                val newEnd = snap(baseEnd + (endDx * msPerPx).toLong()).coerceAtLeast(baseStart + SNAP_MS)
                onDragInfo(DateTimeUtil.formatTime(newEnd))
            },
            onEnd = { commitResizeEnd() },
            onCancel = { commitResizeEnd() },
        )
    }
}

/** A draggable edge grip on a task bar; drag adjusts one end of the task by time. */
@Composable
private fun BoxScope.ResizeHandle(
    align: Alignment,
    gripAlign: Alignment,
    widthDp: Dp,
    heightDp: Dp,
    gripColor: Color,
    resetKey: Any,
    onDragBy: (Float) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit,
) {
    Box(
        modifier = Modifier
            .align(align)
            .size(widthDp, heightDp)
            .pointerInput(resetKey) {
                detectDragGestures(
                    onDragEnd = { onEnd() },
                    onDragCancel = { onCancel() },
                ) { change, drag ->
                    change.consume()
                    onDragBy(drag.x)
                }
            },
        contentAlignment = gripAlign,
    ) {
        // Little visible grip the user can grab to stretch the bar; hugs the bar edge.
        Box(
            Modifier
                .padding(horizontal = 2.dp)
                .size(3.dp, heightDp * 0.4f)
                .background(gripColor, RoundedCornerShape(2.dp)),
        )
    }
}

/** Picks an existing unscheduled task to drop onto the timeline. */
@Composable
private fun TimelinePickerDialog(
    tasks: List<Task>,
    onDismiss: () -> Unit,
    onPick: (Task) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить из списка") },
        text = {
            if (tasks.isEmpty()) {
                Text("Нет незапланированных задач — все уже на таймлайне")
            } else {
                LazyColumn {
                    items(tasks, key = { it.id }) { task ->
                        Text(
                            task.title.ifBlank { "Без названия" },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(task) }
                                .padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

/**
 * Draws the two-row time axis: a date row on top and an hour row beneath, plus the vertical
 * grid lines that run down through the task area.
 *
 * The hour row labels every [timeStepMs] step (2h by default, 1h zoomed in). The date row
 * shows one date per day, centred over that day's visible slice; a thin divider is drawn at
 * each midnight, so when a day boundary is on-screen its two dates sit either side of the
 * line.
 */
private fun DrawScope.drawTimeAxis(
    origin: Long,
    pxPerHour: Float,
    scrollX: Float,
    dateRowHeightPx: Float,
    headerHeightPx: Float,
    tickColor: Color,
    gridColor: Color,
    labelColor: Color,
) {
    fun contentX(millis: Long): Float = (millis - origin).toFloat() / MS_PER_HOUR * pxPerHour - scrollX
    val leftMillis = origin + (scrollX / pxPerHour * MS_PER_HOUR).toLong()

    // --- Hour row: grid lines + time labels ---
    val timePaint = android.graphics.Paint().apply {
        color = labelColor.toArgbInt()
        textSize = (headerHeightPx - dateRowHeightPx) * 0.5f
        isAntiAlias = true
    }
    // Grow the step until a full "HH:mm" label plus a gap fits between two ticks, so zooming
    // out never crowds the labels into each other.
    val minLabelPx = timePaint.measureText("00:00") + timePaint.textSize
    val stepMs = timeStepMs(pxPerHour, minLabelPx)
    val timeBaseline = dateRowHeightPx + (headerHeightPx - dateRowHeightPx) * 0.68f
    var t = (leftMillis / stepMs) * stepMs
    while (true) {
        val x = contentX(t)
        if (x > size.width) break
        if (x >= -pxPerHour) {
            drawLine(gridColor, Offset(x, dateRowHeightPx), Offset(x, size.height), strokeWidth = 1f)
            drawContext.canvas.nativeCanvas.drawText(DateTimeUtil.formatTime(t), x + 4f, timeBaseline, timePaint)
        }
        t += stepMs
    }

    // --- Date row: one date per day, centred over its visible slice, split at midnight ---
    val datePaint = android.graphics.Paint().apply {
        color = labelColor.toArgbInt()
        textSize = dateRowHeightPx * 0.5f
        isAntiAlias = true
    }
    val dateBaseline = dateRowHeightPx * 0.66f
    var dayStart = DateTimeUtil.startOfDay(leftMillis)
    while (true) {
        val xStart = contentX(dayStart)
        if (xStart > size.width) break
        // +26h then snap back to midnight jumps past the next day start regardless of DST.
        val nextDayStart = DateTimeUtil.startOfDay(dayStart + 26 * MS_PER_HOUR)
        val xNext = contentX(nextDayStart)

        // Thin divider at this day's midnight edge (only when it's actually on-screen).
        if (xStart in 0f..size.width) {
            drawLine(tickColor, Offset(xStart, 0f), Offset(xStart, dateRowHeightPx), strokeWidth = 1f)
        }

        // Centre the date within the on-screen portion of the day, but only if it fits.
        val segLeft = maxOf(xStart, 0f)
        val segRight = minOf(xNext, size.width)
        val label = DateTimeUtil.formatDateShort(dayStart)
        val textW = datePaint.measureText(label)
        if (segRight - segLeft > textW + 8f) {
            val drawX = ((segLeft + segRight) / 2f - textW / 2f)
                .coerceIn(segLeft + 4f, segRight - textW - 4f)
            drawContext.canvas.nativeCanvas.drawText(label, drawX, dateBaseline, datePaint)
        }
        dayStart = nextDayStart
    }

    drawLine(gridColor, Offset(0f, dateRowHeightPx), Offset(size.width, dateRowHeightPx), strokeWidth = 1f)
    drawLine(tickColor, Offset(0f, headerHeightPx), Offset(size.width, headerHeightPx), strokeWidth = 2f)
}

private fun Color.toArgbInt(): Int =
    android.graphics.Color.argb(
        (alpha * 255).roundToInt(),
        (red * 255).roundToInt(),
        (green * 255).roundToInt(),
        (blue * 255).roundToInt(),
    )
