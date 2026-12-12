
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task

@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (task.priority) {
        Priority.LOW -> Color(0xFF2E7D32)
        Priority.MEDIUM -> Color(0xFFF9A825)
        Priority.HIGH -> Color(0xFFC62828)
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

                if (task.notes.isNotBlank()) {
                    Text("Descrição: ${task.notes}")
                }

                if (task.category.isNotBlank()) {
                    Text("Categoria: ${task.category}")
                }

                Text(
                    text = "Prioridade: ${task.priority.name}",
                    color = priorityColor,
                    style = MaterialTheme.typography.labelLarge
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

@Preview(showBackground = true)
@Composable
fun TaskItemPreview() {

    TaskItem(
        task = Task(
            id = 1,
            title = "Estudar Jetpack Compose",
            notes = "Implementar componentes reutilizáveis",
            priority = Priority.HIGH,
            category = "Android",
            isCompleted = false
        ),

        onCheckedChange = {},

        onEdit = {},

        onDelete = {}
    )
}