package com.pixelplanner.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pixelplanner.util.DateTimeUtil
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * A field showing a chosen date+time (or "Не выбрано"). Tapping opens a date picker,
 * then a time picker; the combined value is emitted through [onChange]. [minValue] can
 * clamp an "end" field so it never precedes "start".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimeField(
    value: Long?,
    onChange: (Long) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minValue: Long? = null,
) {
    val zone = ZoneId.systemDefault()
    var showDatePicker by remember { mutableStateOf(false) }
    var pendingDate by remember { mutableStateOf<LocalDate?>(null) }

    // Short date ("24 сен.") keeps the whole value on one line inside the half-width box.
    val label = value?.let {
        "${DateTimeUtil.formatDateShort(it, zone)}, ${DateTimeUtil.formatTime(it, zone)}"
    } ?: "Не выбрано"

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(
            onClick = { showDatePicker = true },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        ) {
            Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
        if (value != null) {
            TextButton(onClick = onClear, enabled = enabled) { Text("Очистить") }
        }
    }

    if (showDatePicker) {
        val initialMillis = value ?: minValue ?: System.currentTimeMillis()
        val dateState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = dateState.selectedDateMillis
                    if (millis != null) {
                        // DatePicker returns a UTC-midnight instant; read its calendar date.
                        pendingDate = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("Далее") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    val date = pendingDate
    if (date != null) {
        val existingTime = value?.let { DateTimeUtil.toLocalDateTime(it, zone).toLocalTime() }
            ?: LocalTime.of(12, 0)
        val timeState = rememberTimePickerState(
            initialHour = existingTime.hour,
            initialMinute = existingTime.minute,
            is24Hour = true,
        )
        Dialog(onDismissRequest = { pendingDate = null }) {
            androidx.compose.material3.Surface(
                shape = androidx.compose.material3.MaterialTheme.shapes.large,
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                ) {
                    Text("Время", modifier = Modifier.padding(bottom = 12.dp))
                    TimePicker(state = timeState)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { pendingDate = null }) { Text("Отмена") }
                        Button(onClick = {
                            val time = LocalTime.of(timeState.hour, timeState.minute)
                            onChange(DateTimeUtil.toEpochMillis(date, time, zone))
                            pendingDate = null
                        }) { Text("Готово") }
                    }
                }
            }
        }
    }
}
