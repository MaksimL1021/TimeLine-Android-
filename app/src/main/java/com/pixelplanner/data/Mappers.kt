package com.pixelplanner.data

import com.pixelplanner.data.local.entity.TaskEntity
import com.pixelplanner.data.local.entity.TopicEntity
import com.pixelplanner.data.local.entity.WorkspaceEntity
import com.pixelplanner.domain.model.Task
import com.pixelplanner.domain.model.Topic
import com.pixelplanner.domain.model.Workspace

fun WorkspaceEntity.toDomain() = Workspace(id, name, icon, createdAt, updatedAt)
fun Workspace.toEntity() = WorkspaceEntity(id, name, icon, createdAt, updatedAt)

fun TopicEntity.toDomain() = Topic(id, workspaceId, name, icon, createdAt, updatedAt)
fun Topic.toEntity() = TopicEntity(id, workspaceId, name, icon, createdAt, updatedAt)

fun TaskEntity.toDomain() = Task(
    id = id,
    workspaceId = workspaceId,
    topicId = topicId,
    title = title,
    description = description,
    startDateTime = startDateTime,
    endDateTime = endDateTime,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Task.toEntity() = TaskEntity(
    id = id,
    workspaceId = workspaceId,
    topicId = topicId,
    title = title,
    description = description,
    startDateTime = startDateTime,
    endDateTime = endDateTime,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
