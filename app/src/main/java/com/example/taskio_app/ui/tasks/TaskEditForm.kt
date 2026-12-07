
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task

@Composable
fun TaskEditForm(
    task: Task,
    onTaskUpdated: (Task) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember(task.id) {
        mutableStateOf(task.title)
    }

    var notes by remember(task.id) {
        mutableStateOf(task.notes)
    }

    var category by remember(task.id) {
        mutableStateOf(task.category)
    }

    var priority by remember(task.id) {
        mutableStateOf(task.priority)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val priorityLabel = when (priority) {
        Priority.LOW -> "Baixa"
        Priority.MEDIUM -> "Média"
        Priority.HIGH -> "Alta"
    }

    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                errorMessage = null
            },
            label = { Text("Título da tarefa") },
            isError = errorMessage != null,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Descrição") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Categoria") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Prioridade")

        Row {
            Button(
                onClick = { priority = Priority.LOW }
            ) {
                Text("Baixa")
            }

            Button(
                onClick = { priority = Priority.MEDIUM }
            ) {
                Text("Média")
            }

            Button(
                onClick = { priority = Priority.HIGH }
            ) {
                Text("Alta")
            }
        }

        Text("Selecionada: $priorityLabel")

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (title.isBlank()) {
                    errorMessage = "O título é obrigatório."
                } else {
                    onTaskUpdated(
                        task.copy(
                            title = title.trim(),
                            notes = notes.trim(),
                            category = category.trim(),
                            priority = priority
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar alterações")
        }

        Button(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}
