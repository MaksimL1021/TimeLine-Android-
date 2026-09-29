package com.pixelplanner.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pixelplanner.PixelPlannerApp
import com.pixelplanner.data.PlannerRepository

/**
 * Builds ViewModels with the app-wide [PlannerRepository]. Uses a functional factory so
 * each screen can pass its own construction lambda (e.g. capturing a workspaceId).
 */
class PlannerViewModelFactory(
    private val repository: PlannerRepository,
    private val create: (PlannerRepository) -> ViewModel,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        create(repository) as T
}

/** Convenience composable to obtain a repository-backed ViewModel. */
@Composable
inline fun <reified VM : ViewModel> plannerViewModel(
    key: String? = null,
    noinline create: (PlannerRepository) -> VM,
): VM {
    val app = LocalContext.current.applicationContext as PixelPlannerApp
    return viewModel(
        key = key,
        factory = PlannerViewModelFactory(app.repository) { create(it) },
    )
}
