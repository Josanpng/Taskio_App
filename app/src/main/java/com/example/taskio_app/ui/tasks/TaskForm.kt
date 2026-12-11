
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.app.DatePickerDialog
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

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

    var dueDate by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val context = LocalContext.current
    val zone = remember {
        ZoneId.systemDefault()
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

        Spacer(modifier = Modifier.height(16.dp))

        // Data da tarefa

        Text(
            text = "Data da tarefa",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        val selectedDateText = dueDate?.let { timestamp ->

            Instant.ofEpochMilli(timestamp)
                .atZone(zone)
                .toLocalDate()
                .toString()

        } ?: "Nenhuma data selecionada"

        Text(selectedDateText)

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            OutlinedButton(
                enabled = !isSaving,
                onClick = {

                    val initialDate = dueDate?.let {
                        Instant.ofEpochMilli(it)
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
                Text("Escolher data")
            }

            TextButton(
                enabled = !isSaving && dueDate != null,
                onClick = {
                    dueDate = null
                }
            ) {
                Text("Remover")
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
                        priority = priority,
                        dueDate = dueDate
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
