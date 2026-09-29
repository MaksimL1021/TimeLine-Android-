package com.pixelplanner.ui.topics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixelplanner.domain.model.Task
import com.pixelplanner.domain.model.Topic
import com.pixelplanner.ui.components.PixelChip
import com.pixelplanner.ui.components.PixelEmptyState
import com.pixelplanner.ui.components.TaskCard
import com.pixelplanner.ui.tasks.ConfirmDeleteDialog
import com.pixelplanner.ui.tasks.TaskEditorDialog
import com.pixelplanner.ui.workspace.WorkspaceViewModel

/**
 * "По темам" — horizontal strip of topic chips; selecting one shows its tasks. Tasks can
 * be attached to the selected topic without leaving the general list (a task keeps its
 * workspace membership; only [Task.topicId] changes).
 */
@Composable
fun TopicsTab(
    vm: WorkspaceViewModel,
    tasks: List<Task>,
    topics: List<Topic>,
    modifier: Modifier = Modifier,
) {
    var selectedTopicId by remember(topics) {
        mutableStateOf(topics.firstOrNull()?.id)
    }
    var showAddTasks by remember { mutableStateOf(false) }
    var showNewTask by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Task?>(null) }
    var pendingDelete by remember { mutableStateOf<Task?>(null) }

    val selectedTopic = topics.firstOrNull { it.id == selectedTopicId }
    val topicTasks = remember(tasks, selectedTopicId) {
        tasks.filter { it.topicId == selectedTopicId }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Topic chips. Adding a topic is handled by the "Тема" FAB in WorkspaceScreen.
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(topics, key = { it.id }) { topic ->
                PixelChip(
                    text = topic.name,
                    leadingEmoji = topic.icon,
                    selected = topic.id == selectedTopicId,
                    onClick = { selectedTopicId = topic.id },
                )
            }
        }

        when {
            topics.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PixelEmptyState(emoji = "🌸", title = "Тем пока нет", subtitle = "Нажми +, чтобы добавить тему")
            }

            selectedTopic != null -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${selectedTopic.icon} ${selectedTopic.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { showAddTasks = true }) {
                        Icon(Icons.Default.PlaylistAdd, contentDescription = "Добавить задачи в тему")
                    }
                    IconButton(onClick = { vm.deleteTopic(selectedTopic) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить тему")
                    }
                }

                if (topicTasks.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        PixelEmptyState(emoji = "🗂️", title = "В теме пока нет задач")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(topicTasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                topic = selectedTopic,
                                onToggleComplete = { vm.toggleComplete(task) },
                                onClick = { editing = task },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddTasks && selectedTopic != null) {
        AddTasksToTopicDialog(
            allTasks = tasks,
            topicId = selectedTopic.id,
            onDismiss = { showAddTasks = false },
            onConfirm = { taskIds ->
                taskIds.forEach { vm.assignTopic(it, selectedTopic.id) }
                showAddTasks = false
            },
            onCreateTask = {
                showAddTasks = false
                showNewTask = true
            },
        )
    }

    if (showNewTask && selectedTopic != null) {
        TaskEditorDialog(
            initial = null,
            workspaceId = vm.workspaceId,
            topics = topics,
            defaultTopicId = selectedTopic.id,
            onDismiss = { showNewTask = false },
            onSave = { vm.createTask(it); showNewTask = false },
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

    pendingDelete?.let { task ->
        ConfirmDeleteDialog(
            taskTitle = task.title,
            onConfirm = { vm.deleteTask(task); pendingDelete = null },
            onDismiss = { pendingDelete = null },
        )
    }
}
