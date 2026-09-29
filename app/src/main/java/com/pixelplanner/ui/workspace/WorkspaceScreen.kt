package com.pixelplanner.ui.workspace

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixelplanner.domain.model.Task
import com.pixelplanner.ui.plannerViewModel
import com.pixelplanner.ui.tasks.AllTasksTab
import com.pixelplanner.ui.tasks.TaskEditorDialog
import com.pixelplanner.ui.timeline.TimelineTab
import com.pixelplanner.ui.topics.TopicEditorDialog
import com.pixelplanner.ui.topics.TopicsTab

private val TAB_TITLES = listOf("Таймлайн", "По темам", "Общий список")

@Composable
fun WorkspaceScreen(
    workspaceId: Long,
    onBack: () -> Unit,
) {
    val vm = plannerViewModel(key = "workspace-$workspaceId") {
        WorkspaceViewModel(it, workspaceId)
    }
    val workspace by vm.workspace.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val scheduledTasks by vm.scheduledTasks.collectAsStateWithLifecycle()
    val topics by vm.topics.collectAsStateWithLifecycle()

    // Persist selected tab across config changes; default to the general list.
    var selectedTab by rememberSaveable { mutableIntStateOf(2) }
    var showNewTask by remember { mutableStateOf(false) }
    var showNewTopic by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "${workspace?.icon ?: ""} ${workspace?.name ?: ""}".trim(),
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
            )
        },
        floatingActionButton = {
            // Timeline (0) has its own in-canvas controls. The topics tab (1) only offers
            // "Тема" — new tasks are created from inside the "add tasks to topic" dialog.
            // The general list (2) offers "Задача".
            when (selectedTab) {
                1 -> ExtendedFloatingActionButton(
                    onClick = { showNewTopic = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Тема") },
                )
                2 -> ExtendedFloatingActionButton(
                    onClick = { showNewTask = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Задача") },
                )
            }
        },
    ) { padding ->
        androidx.compose.foundation.layout.Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                TAB_TITLES.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                    )
                }
            }
            when (selectedTab) {
                0 -> TimelineTab(
                    vm = vm,
                    scheduledTasks = scheduledTasks,
                    unscheduledTasks = tasks.filter { !it.isScheduled },
                    topics = topics,
                    modifier = Modifier.fillMaxSize(),
                )
                1 -> TopicsTab(vm, tasks, topics, Modifier.fillMaxSize())
                else -> AllTasksTab(vm, tasks, topics, Modifier.fillMaxSize())
            }
        }
    }

    if (showNewTask) {
        TaskEditorDialog(
            initial = null,
            workspaceId = workspaceId,
            topics = topics,
            onDismiss = { showNewTask = false },
            onSave = { task: Task -> vm.createTask(task); showNewTask = false },
        )
    }

    if (showNewTopic) {
        TopicEditorDialog(
            onDismiss = { showNewTopic = false },
            onConfirm = { name, icon -> vm.createTopic(name, icon); showNewTopic = false },
        )
    }
}
