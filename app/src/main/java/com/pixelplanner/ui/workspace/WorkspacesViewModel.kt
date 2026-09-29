package com.pixelplanner.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelplanner.data.PlannerRepository
import com.pixelplanner.domain.model.Workspace
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkspacesViewModel(private val repo: PlannerRepository) : ViewModel() {

    val workspaces: StateFlow<List<Workspace>> =
        repo.observeWorkspaces()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun createWorkspace(name: String, icon: String) = viewModelScope.launch {
        repo.createWorkspace(name, icon)
    }

    fun updateWorkspace(workspace: Workspace, name: String, icon: String) = viewModelScope.launch {
        repo.renameWorkspace(workspace, name, icon)
    }

    fun deleteWorkspace(workspace: Workspace) = viewModelScope.launch {
        repo.deleteWorkspace(workspace)
    }
}
