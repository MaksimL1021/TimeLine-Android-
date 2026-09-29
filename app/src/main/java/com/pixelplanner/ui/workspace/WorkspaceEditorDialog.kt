package com.pixelplanner.ui.workspace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixelplanner.domain.model.Workspace
import com.pixelplanner.ui.PixelIcons
import com.pixelplanner.ui.components.PixelChip

/**
 * Create/edit dialog for a workspace. Name is required; the confirm button is disabled
 * until a non-blank name is entered.
 */
@Composable
fun WorkspaceEditorDialog(
    initial: Workspace?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, icon: String) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var icon by remember { mutableStateOf(initial?.icon ?: PixelIcons.defaultWorkspace()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новая зона" else "Изменить зону") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Название") },
                )
                Text("Иконка")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelIcons.workspace.forEach { option ->
                        PixelChip(
                            text = option,
                            selected = option == icon,
                            onClick = { icon = option },
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name.trim(), icon) },
            ) { Text(if (initial == null) "Создать" else "Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}
