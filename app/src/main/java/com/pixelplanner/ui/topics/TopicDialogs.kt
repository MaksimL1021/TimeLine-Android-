package com.pixelplanner.ui.topics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixelplanner.domain.model.Task
import com.pixelplanner.ui.PixelIcons
import com.pixelplanner.ui.components.PixelChip

@Composable
fun TopicEditorDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, icon: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf(PixelIcons.defaultTopic()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая тема") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    singleLine = true,
                )
                Text("Иконка")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelIcons.topic.forEach { option ->
                        PixelChip(
                            text = option,
                            selected = option == icon,
                            onClick = { icon = option },
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onConfirm(name.trim(), icon) }) {
                Text("Создать")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

/**
 * Multi-select of workspace tasks to attach to a topic. Tasks already in this topic are
 * pre-checked; unchecking is not offered here (removal happens by editing the task), so
 * only newly-checked ids are returned.
 */
@Composable
fun AddTasksToTopicDialog(
    allTasks: List<Task>,
    topicId: Long,
    onDismiss: () -> Unit,
    onConfirm: (Set<Long>) -> Unit,
    onCreateTask: () -> Unit,
) {
    val selected = remember {
        allTasks.filter { it.topicId == topicId }.map { it.id }.toMutableStateList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить задачи") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Create a brand-new task straight into this topic, in addition to picking
                // existing ones from the general list below.
                TextButton(
                    onClick = onCreateTask,
                    modifier = Modifier.align(Alignment.Start),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("Задача", modifier = Modifier.padding(start = 4.dp))
                }
                if (allTasks.isEmpty()) {
                    Text("В этой зоне ещё нет задач.")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(allTasks, key = { it.id }) { task ->
                            val checked = task.id in selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selected.remove(task.id) else selected.add(task.id)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = {
                                        if (checked) selected.remove(task.id) else selected.add(task.id)
                                    },
                                )
                                Text(task.title, modifier = Modifier.padding(start = 4.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected.toSet()) }) { Text("Готово") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
