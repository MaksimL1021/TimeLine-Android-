package com.pixelplanner

import android.app.Application
import com.pixelplanner.data.PlannerRepository
import com.pixelplanner.data.local.AppDatabase

/**
 * Minimal manual DI: the app is small enough that a hand-rolled container is
 * clearer than a framework. Everything is a singleton for the process lifetime.
 */
class PixelPlannerApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }
    val repository: PlannerRepository by lazy {
        PlannerRepository(database.workspaceDao(), database.topicDao(), database.taskDao())
    }
}
