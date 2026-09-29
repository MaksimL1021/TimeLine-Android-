package com.pixelplanner.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.pixelplanner.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE workspaceId = :workspaceId ORDER BY isCompleted ASC, startDateTime IS NULL, startDateTime ASC, createdAt ASC")
    fun observeByWorkspace(workspaceId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE topicId = :topicId ORDER BY isCompleted ASC, startDateTime IS NULL, startDateTime ASC, createdAt ASC")
    fun observeByTopic(topicId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE workspaceId = :workspaceId AND startDateTime IS NOT NULL AND endDateTime IS NOT NULL ORDER BY startDateTime ASC")
    fun observeScheduledByWorkspace(workspaceId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun observeById(id: Long): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): TaskEntity?

    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = :completed, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean, updatedAt: Long)

    @Query("UPDATE tasks SET topicId = :topicId, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setTopic(id: Long, topicId: Long?, updatedAt: Long)

    /** Reschedule a task (drag / resize on the timeline). */
    @Query("UPDATE tasks SET startDateTime = :start, endDateTime = :end, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setSchedule(id: Long, start: Long?, end: Long?, updatedAt: Long)
}
