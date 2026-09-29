package com.pixelplanner.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixelplanner.domain.model.Task
import com.pixelplanner.domain.model.Topic
import com.pixelplanner.ui.components.PixelEmptyState
import com.pixelplanner.ui.components.TaskCard
import com.pixelplanner.ui.workspace.WorkspaceViewModel

/** "Общий список" — every task in the workspace, regardless of topic. */
@Composable
fun AllTasksTab(
    vm: WorkspaceViewModel,
    tasks: List<Task>,
    topics: List<Topic>,
    modifier: Modifier = Modifier,
) {
    val topicsById = remember(topics) { topics.associateBy { it.id } }
    var editing by remember { mutableStateOf<Task?>(null) }
    var pendingDelete by remember { mutableStateOf<Task?>(null) }

    if (tasks.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PixelEmptyState(emoji = "✨", title = "Задач пока нет", subtitle = "Нажми +, чтобы добавить")
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(tasks, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    topic = task.topicId?.let { topicsById[it] },
                    onToggleComplete = { vm.toggleComplete(task) },
                    onClick = { editing = task },
                )
            }
        }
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

    pendingDelete?.let { task ->
        ConfirmDeleteDialog(
            taskTitle = task.title,
            onConfirm = { vm.deleteTask(task); pendingDelete = null },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
fun ConfirmDeleteDialog(taskTitle: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удалить задачу?") },
        text = { Text("«$taskTitle»") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Удалить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
