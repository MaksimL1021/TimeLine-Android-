package com.pixelplanner.domain.model

/** Plain domain models used by the UI layer, decoupled from Room entities. */

data class Workspace(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
)

data class Topic(
    val id: Long = 0,
    val workspaceId: Long,
    val name: String,
    val icon: String,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
)

data class Task(
    val id: Long = 0,
    val workspaceId: Long,
    val topicId: Long? = null,
    val title: String,
    val description: String = "",
    val startDateTime: Long? = null,
    val endDateTime: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    val isScheduled: Boolean get() = startDateTime != null && endDateTime != null
}
