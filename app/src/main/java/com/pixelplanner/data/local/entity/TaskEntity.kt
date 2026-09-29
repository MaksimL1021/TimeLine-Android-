package com.pixelplanner.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A task always belongs to exactly one workspace and optionally to a single topic
 * (v1 rule: one task -> at most one topic). Deleting the topic sets [topicId] to null
 * without deleting the task, so it stays in the general list.
 *
 * Times are stored as epoch milliseconds (UTC). A task may be unscheduled
 * ([startDateTime]/[endDateTime] null), in which case it shows in lists but not
 * on the timeline.
 */
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = WorkspaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["workspaceId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("workspaceId"), Index("topicId")],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val topicId: Long? = null,
    val title: String,
    val description: String = "",
    val startDateTime: Long? = null,
    val endDateTime: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)
