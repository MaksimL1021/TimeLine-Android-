package com.pixelplanner.data

import com.pixelplanner.data.local.dao.TaskDao
import com.pixelplanner.data.local.dao.TopicDao
import com.pixelplanner.data.local.dao.WorkspaceDao
import com.pixelplanner.domain.model.Task
import com.pixelplanner.domain.model.Topic
import com.pixelplanner.domain.model.Workspace
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single entry point to the local database for the whole app. Everything is offline;
 * there is no network fallback. [now] is injectable so unit tests can control timestamps.
 */
class PlannerRepository(
    private val workspaceDao: WorkspaceDao,
    private val topicDao: TopicDao,
    private val taskDao: TaskDao,
    private val now: () -> Long = { System.currentTimeMillis() },
) {
    // ---- Workspaces ----
    fun observeWorkspaces(): Flow<List<Workspace>> =
        workspaceDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeWorkspace(id: Long): Flow<Workspace?> =
        workspaceDao.observeById(id).map { it?.toDomain() }

    suspend fun createWorkspace(name: String, icon: String): Long {
        val ts = now()
        return workspaceDao.insert(
            Workspace(name = name.trim(), icon = icon, createdAt = ts, updatedAt = ts).toEntity(),
        )
    }

    suspend fun renameWorkspace(workspace: Workspace, name: String, icon: String) {
        workspaceDao.update(workspace.copy(name = name.trim(), icon = icon, updatedAt = now()).toEntity())
    }

    suspend fun deleteWorkspace(workspace: Workspace) = workspaceDao.delete(workspace.toEntity())

    // ---- Topics ----
    fun observeTopics(workspaceId: Long): Flow<List<Topic>> =
        topicDao.observeByWorkspace(workspaceId).map { list -> list.map { it.toDomain() } }

    suspend fun createTopic(workspaceId: Long, name: String, icon: String): Long {
        val ts = now()
        return topicDao.insert(
            Topic(workspaceId = workspaceId, name = name.trim(), icon = icon, createdAt = ts, updatedAt = ts)
                .toEntity(),
        )
    }

    suspend fun renameTopic(topic: Topic, name: String, icon: String) {
        topicDao.update(topic.copy(name = name.trim(), icon = icon, updatedAt = now()).toEntity())
    }

    suspend fun deleteTopic(topic: Topic) = topicDao.delete(topic.toEntity())

    // ---- Tasks ----
    fun observeTasks(workspaceId: Long): Flow<List<Task>> =
        taskDao.observeByWorkspace(workspaceId).map { list -> list.map { it.toDomain() } }

    fun observeTasksForTopic(topicId: Long): Flow<List<Task>> =
        taskDao.observeByTopic(topicId).map { list -> list.map { it.toDomain() } }

    fun observeScheduledTasks(workspaceId: Long): Flow<List<Task>> =
        taskDao.observeScheduledByWorkspace(workspaceId).map { list -> list.map { it.toDomain() } }

    fun observeTask(id: Long): Flow<Task?> = taskDao.observeById(id).map { it?.toDomain() }

    suspend fun getTask(id: Long): Task? = taskDao.getById(id)?.toDomain()

    suspend fun createTask(task: Task): Long {
        val ts = now()
        return taskDao.insert(task.copy(createdAt = ts, updatedAt = ts).toEntity())
    }

    suspend fun updateTask(task: Task) {
        taskDao.update(task.copy(updatedAt = now()).toEntity())
    }

    suspend fun deleteTask(task: Task) = taskDao.delete(task.toEntity())

    suspend fun setCompleted(taskId: Long, completed: Boolean) =
        taskDao.setCompleted(taskId, completed, now())

    suspend fun setTopic(taskId: Long, topicId: Long?) =
        taskDao.setTopic(taskId, topicId, now())

    suspend fun setSchedule(taskId: Long, start: Long?, end: Long?) =
        taskDao.setSchedule(taskId, start, end, now())
}
