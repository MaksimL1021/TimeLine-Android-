package com.pixelplanner.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pixelplanner.data.local.dao.TaskDao
import com.pixelplanner.data.local.dao.TopicDao
import com.pixelplanner.data.local.dao.WorkspaceDao
import com.pixelplanner.data.local.entity.TaskEntity
import com.pixelplanner.data.local.entity.TopicEntity
import com.pixelplanner.data.local.entity.WorkspaceEntity

@Database(
    entities = [WorkspaceEntity::class, TopicEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun topicDao(): TopicDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "pixel_planner.db",
            )
                // Foreign keys enforce ON DELETE CASCADE / SET NULL semantics.
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .build()
    }
}
