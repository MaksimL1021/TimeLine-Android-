package com.pixelplanner.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pixelplanner.domain.model.Task
import com.pixelplanner.domain.model.Topic
import com.pixelplanner.ui.components.PixelChip
import java.time.LocalDateTime

/**
 * Full-screen create/edit editor for a task. Emits a fully-formed [Task] via [onSave];
 * the caller decides whether to insert or update. Deletion is only offered for an
 * existing task.
 */
@Composable
fun TaskEditorDialog(
    initial: Task?,
    workspaceId: Long,
    topics: List<Topic>,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit,
    onDelete: ((Task) -> Unit)? = null,
    defaultTopicId: Long? = null,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        TaskEditorContent(initial, workspaceId, topics, onDismiss, onSave, onDelete, defaultTopicId)
    }
}

@Composable
private fun TaskEditorContent(
    initial: Task?,
    workspaceId: Long,
    topics: List<Topic>,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit,
    onDelete: ((Task) -> Unit)?,
    defaultTopicId: Long?,
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var start by remember { mutableStateOf(initial?.startDateTime) }
    var end by remember { mutableStateOf(initial?.endDateTime) }
    var completed by remember { mutableStateOf(initial?.isCompleted ?: false) }
    var topicId by remember { mutableStateOf(initial?.topicId ?: defaultTopicId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (initial == null) "Новая задача" else "Задача",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Закрыть")
                    }
                },
                actions = {
                    if (initial != null && onDelete != null) {
                        IconButton(onClick = { onDelete(initial) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Start/end sit side by side: the labels share one line and each picker sits
            // directly under its own label.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Начало", fontWeight = FontWeight.Bold)
                    DateTimeField(
                        value = start,
                        onChange = { newStart ->
                            start = newStart
                            // Keep end >= start: default end to +1h when unset or before start.
                            if (end == null || end!! < newStart) {
                                end = newStart + 60 * 60 * 1000
                            }
                        },
                        onClear = { start = null; end = null },
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Окончание", fontWeight = FontWeight.Bold)
                    DateTimeField(
                        value = end,
                        enabled = start != null,
                        minValue = start,
                        onChange = { end = it },
                        onClear = { end = null },
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Выполнено", modifier = Modifier.weight(1f))
                Switch(checked = completed, onCheckedChange = { completed = it })
            }

            Text("Тема", fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelChip(
                    text = "Без темы",
                    selected = topicId == null,
                    onClick = { topicId = null },
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                topics.forEach { topic ->
                    PixelChip(
                        text = topic.name,
                        leadingEmoji = topic.icon,
                        selected = topicId == topic.id,
                        onClick = { topicId = topic.id },
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }

            // Description is the least-used field, so it lives at the very bottom.
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    val base = initial ?: Task(workspaceId = workspaceId, title = "")
                    onSave(
                        base.copy(
                            title = title.trim(),
                            description = description.trim(),
                            startDateTime = start,
                            endDateTime = if (start != null) end else null,
                            isCompleted = completed,
                            topicId = topicId,
                        ),
                    )
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (initial == null) "Создать" else "Сохранить")
            }

            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Отмена")
            }
        }
    }
}
