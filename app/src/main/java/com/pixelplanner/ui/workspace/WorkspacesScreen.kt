package com.pixelplanner.ui.workspace

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixelplanner.domain.model.Workspace
import com.pixelplanner.ui.components.PixelCard
import com.pixelplanner.ui.components.PixelEmptyState
import com.pixelplanner.ui.plannerViewModel

@Composable
fun WorkspacesScreen(
    onOpenWorkspace: (Long) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val vm = plannerViewModel { WorkspacesViewModel(it) }
    val workspaces by vm.workspaces.collectAsStateWithLifecycle()

    var editorState by remember { mutableStateOf<WorkspaceEditorState?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("🌸 Мои зоны", fontWeight = FontWeight.Bold) })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editorState = WorkspaceEditorState() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Создать") },
            )
        },
    ) { padding ->
        if (workspaces.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                PixelEmptyState(
                    emoji = "🌱",
                    title = "Пока здесь пусто",
                    subtitle = "Создай первую рабочую зону",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(workspaces, key = { it.id }) { ws ->
                    WorkspaceRow(
                        workspace = ws,
                        onClick = { onOpenWorkspace(ws.id) },
                        onEdit = { editorState = WorkspaceEditorState(ws) },
                        onDelete = { vm.deleteWorkspace(ws) },
                    )
                }
            }
        }
    }

    editorState?.let { state ->
        WorkspaceEditorDialog(
            initial = state.workspace,
            onDismiss = { editorState = null },
            onConfirm = { name, icon ->
                val existing = state.workspace
                if (existing == null) vm.createWorkspace(name, icon)
                else vm.updateWorkspace(existing, name, icon)
                editorState = null
            },
        )
    }
}

private data class WorkspaceEditorState(val workspace: Workspace? = null)

@Composable
private fun WorkspaceRow(
    workspace: Workspace,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    PixelCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        background = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(workspace.icon, style = MaterialTheme.typography.headlineMedium)
            Text(
                workspace.name,
                modifier = Modifier.padding(start = 12.dp).weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Изменить", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить", modifier = Modifier.size(20.dp))
            }
        }
    }
}
