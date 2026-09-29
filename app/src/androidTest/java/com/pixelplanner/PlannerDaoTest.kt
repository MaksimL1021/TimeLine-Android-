package com.pixelplanner

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixelplanner.data.local.AppDatabase
import com.pixelplanner.data.local.entity.TaskEntity
import com.pixelplanner.data.local.entity.TopicEntity
import com.pixelplanner.data.local.entity.WorkspaceEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlannerDaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
    }

    @After
    fun teardown() = db.close()

    @Test
    fun workspaceCrud() = runTest {
        val dao = db.workspaceDao()
        val id = dao.insert(WorkspaceEntity(name = "ВУЗ", icon = "🎓", createdAt = 1, updatedAt = 1))
        assertEquals("ВУЗ", dao.getById(id)?.name)

        dao.update(dao.getById(id)!!.copy(name = "Университет"))
        assertEquals("Университет", dao.getById(id)?.name)

        dao.delete(dao.getById(id)!!)
        assertNull(dao.getById(id))
    }

    @Test
    fun taskCompletionAndScheduleUpdate() = runTest {
        val wsId = db.workspaceDao().insert(WorkspaceEntity(name = "Дом", icon = "🏠", createdAt = 1, updatedAt = 1))
        val taskDao = db.taskDao()
        val id = taskDao.insert(
            TaskEntity(workspaceId = wsId, title = "Купить продукты", createdAt = 1, updatedAt = 1),
        )

        taskDao.setCompleted(id, true, 2)
        assertTrue(taskDao.getById(id)!!.isCompleted)

        taskDao.setSchedule(id, start = 1000, end = 2000, updatedAt = 3)
        val scheduled = taskDao.observeScheduledByWorkspace(wsId).first()
        assertEquals(1, scheduled.size)
        assertEquals(1000L, scheduled.first().startDateTime)
    }

    @Test
    fun deletingTopicKeepsTaskButClearsTopic() = runTest {
        val wsId = db.workspaceDao().insert(WorkspaceEntity(name = "ВУЗ", icon = "🎓", createdAt = 1, updatedAt = 1))
        val topicId = db.topicDao().insert(
            TopicEntity(workspaceId = wsId, name = "Учёба", icon = "📚", createdAt = 1, updatedAt = 1),
        )
        val taskDao = db.taskDao()
        val taskId = taskDao.insert(
            TaskEntity(workspaceId = wsId, topicId = topicId, title = "Лабораторная", createdAt = 1, updatedAt = 1),
        )

        // Deleting the topic must NOT delete the task (ON DELETE SET NULL).
        db.topicDao().delete(db.topicDao().getById(topicId)!!)
        val task = taskDao.getById(taskId)
        assertEquals("Лабораторная", task?.title)
        assertNull(task?.topicId)
    }

    @Test
    fun deletingWorkspaceCascadesTasksAndTopics() = runTest {
        val wsId = db.workspaceDao().insert(WorkspaceEntity(name = "Работа", icon = "💼", createdAt = 1, updatedAt = 1))
        db.topicDao().insert(TopicEntity(workspaceId = wsId, name = "Проекты", icon = "🎮", createdAt = 1, updatedAt = 1))
        db.taskDao().insert(TaskEntity(workspaceId = wsId, title = "Отчёт", createdAt = 1, updatedAt = 1))

        db.workspaceDao().delete(db.workspaceDao().getById(wsId)!!)

        assertTrue(db.taskDao().observeByWorkspace(wsId).first().isEmpty())
        assertTrue(db.topicDao().observeByWorkspace(wsId).first().isEmpty())
    }
}
