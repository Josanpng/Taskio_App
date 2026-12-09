
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task

@Composable
fun TaskForm(
    onTaskCreated: (Task) -> Unit,
    isSaving: Boolean = false
) {
    var title by rememberSaveable {
        mutableStateOf("")
    }

    var notes by rememberSaveable {
        mutableStateOf("")
    }

    var category by rememberSaveable {
        mutableStateOf("")
    }

    var priority by rememberSaveable {
        mutableStateOf(Priority.MEDIUM)
    }

    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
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
            label = {
                Text("Título da tarefa")
            },
            enabled = !isSaving,
            isError = errorMessage != null,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = notes,
            onValueChange = {
                notes = it
            },
            enabled = !isSaving,
            label = {
                Text("Descrição")
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = {
                category = it
            },
            enabled = !isSaving,
            label = {
                Text("Categoria")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Prioridade")

        Row {
            Button(
                enabled = !isSaving,
                onClick = {
                    priority = Priority.LOW
                }
            ) {
                Text("Baixa")
            }

            Button(
                enabled = !isSaving,
                onClick = {
                    priority = Priority.MEDIUM
                }
            ) {
                Text("Média")
            }

            Button(
                enabled = !isSaving,
                onClick = {
                    priority = Priority.HIGH
                }
            ) {
                Text("Alta")
            }
        }

        val priorityLabel = when (priority) {
            Priority.LOW -> "Baixa"
            Priority.MEDIUM -> "Média"
            Priority.HIGH -> "Alta"
        }

        Text("Selecionada: $priorityLabel")

        errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            enabled = !isSaving,
            onClick = {
                if (title.isBlank()) {
                    errorMessage = "O título é obrigatório."
                } else {
                    errorMessage = null

                    val task = Task(
                        title = title.trim(),
                        notes = notes.trim(),
                        category = category.trim(),
                        priority = priority
                    )

                    onTaskCreated(task)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isSaving) {
                    "Salvando..."
                } else {
                    "Criar tarefa"
                }
            )
        }
    }
}
