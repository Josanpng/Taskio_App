
package com.example.taskio_app.ui.tasks

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskEditForm(
    task: Task,
    onTaskUpdated: (Task) -> Unit,
    onCancel: () -> Unit,
    isSaving: Boolean = false
) {
    var title by rememberSaveable(task.id) {
        mutableStateOf(task.title)
    }

    var notes by rememberSaveable(task.id) {
        mutableStateOf(task.notes)
    }

    var category by rememberSaveable(task.id) {
        mutableStateOf(task.category)
    }

    var priority by rememberSaveable(task.id) {
        mutableStateOf(task.priority)
    }

    var errorMessage by rememberSaveable(task.id) {
        mutableStateOf<String?>(null)
    }

    var dueDate by rememberSaveable(task.id) {
        mutableStateOf(task.dueDate)
    }

    val context = LocalContext.current

    val zone = remember {
        ZoneId.systemDefault()
    }

    val priorityLabel = when (priority) {
        Priority.LOW -> "Baixa"
        Priority.MEDIUM -> "Média"
        Priority.HIGH -> "Alta"
    }

    val formattedDate = dueDate?.let { timestamp ->
        Instant.ofEpochMilli(timestamp)
            .atZone(zone)
            .toLocalDate()
            .format(
                DateTimeFormatter.ofPattern(
                    "dd/MM/yyyy",
                    Locale("pt", "BR")
                )
            )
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
            enabled = !isSaving,
            label = {
                Text("Título da tarefa")
            },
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

        Spacer(modifier = Modifier.height(16.dp))

        // Data da tarefa

        Text(
            text = "Data da tarefa",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = formattedDate ?: "Nenhuma data selecionada",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            OutlinedButton(
                enabled = !isSaving,
                onClick = {

                    val initialDate = dueDate?.let { timestamp ->
                        Instant.ofEpochMilli(timestamp)
                            .atZone(zone)
                            .toLocalDate()
                    } ?: LocalDate.now(zone)

                    DatePickerDialog(
                        context,
                        { _, year, month, day ->

                            val selectedDate = LocalDate.of(
                                year,
                                month + 1,
                                day
                            )

                            dueDate = selectedDate
                                .atStartOfDay(zone)
                                .toInstant()
                                .toEpochMilli()
                        },
                        initialDate.year,
                        initialDate.monthValue - 1,
                        initialDate.dayOfMonth
                    ).show()
                }
            ) {
                Text("Alterar data")
            }

            TextButton(
                enabled = !isSaving && dueDate != null,
                onClick = {
                    dueDate = null
                }
            ) {
                Text("Remover data")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Prioridade")

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {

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

                    onTaskUpdated(
                        task.copy(
                            title = title.trim(),
                            notes = notes.trim(),
                            category = category.trim(),
                            priority = priority,
                            dueDate = dueDate
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isSaving) {
                    "Salvando..."
                } else {
                    "Guardar alterações"
                }
            )
        }

        Button(
            enabled = !isSaving,
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}
