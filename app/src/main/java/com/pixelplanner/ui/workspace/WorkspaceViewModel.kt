package com.pixelplanner.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelplanner.data.PlannerRepository
import com.pixelplanner.domain.model.Task
import com.pixelplanner.domain.model.Topic
import com.pixelplanner.domain.model.Workspace
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Backs the whole workspace detail area (Timeline / Topics / All tasks tabs). All three
 * tabs share this single ViewModel so switching tabs never reloads or loses state.
 */
class WorkspaceViewModel(
    private val repo: PlannerRepository,
    val workspaceId: Long,
) : ViewModel() {

    val workspace: StateFlow<Workspace?> =
        repo.observeWorkspace(workspaceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val tasks: StateFlow<List<Task>> =
        repo.observeTasks(workspaceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val scheduledTasks: StateFlow<List<Task>> =
        repo.observeScheduledTasks(workspaceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val topics: StateFlow<List<Topic>> =
        repo.observeTopics(workspaceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- Task actions ----
    fun createTask(task: Task) = viewModelScope.launch { repo.createTask(task) }
    fun updateTask(task: Task) = viewModelScope.launch { repo.updateTask(task) }
    fun deleteTask(task: Task) = viewModelScope.launch { repo.deleteTask(task) }
    fun toggleComplete(task: Task) = viewModelScope.launch {
        repo.setCompleted(task.id, !task.isCompleted)
    }

    fun assignTopic(taskId: Long, topicId: Long?) = viewModelScope.launch {
        repo.setTopic(taskId, topicId)
    }

    fun reschedule(taskId: Long, start: Long?, end: Long?) = viewModelScope.launch {
        repo.setSchedule(taskId, start, end)
    }

    // ---- Topic actions ----
    fun createTopic(name: String, icon: String) = viewModelScope.launch {
        repo.createTopic(workspaceId, name, icon)
    }

    fun deleteTopic(topic: Topic) = viewModelScope.launch { repo.deleteTopic(topic) }
}
