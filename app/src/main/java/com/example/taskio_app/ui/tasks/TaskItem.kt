
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val today = LocalDate.now()

    val dueDate = task.dueDate?.let {
        Instant.ofEpochMilli(it)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }

    val isOverdue = !task.isCompleted &&
            dueDate != null &&
            dueDate.isBefore(today)

    val priorityColor = when (task.priority) {
        Priority.LOW -> Color(0xFF2E7D32)
        Priority.MEDIUM -> Color(0xFFF9A825)
        Priority.HIGH -> Color(0xFFC62828)
    }

    val priorityLabel = when (task.priority) {
        Priority.LOW -> "Baixa"
        Priority.MEDIUM -> "Média"
        Priority.HIGH -> "Alta"
    }

    val statusLabel = when {
        task.isCompleted -> "Concluída"
        isOverdue -> "Atrasada"
        else -> "Pendente"
    }

    val statusColor = when {
        task.isCompleted -> Color(0xFF2E7D32)
        isOverdue -> Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = priorityColor.copy(alpha = 0.10f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onCheckedChange
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )

                Text(
                    text = "Prioridade: $priorityLabel",
                    color = priorityColor,
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = statusLabel,
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                TextButton(onClick = onEdit) {
                    Text("Editar")
                }

                TextButton(onClick = onDelete) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
