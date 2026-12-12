
package com.example.taskio_app.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.data.model.TaskStatus
import com.example.taskio_app.data.model.statusAt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatisticsDetailScreen(
    type: String,
    tasks: List<Task>,
    currentTime: Long,
    isSaving: Boolean,
    onBack: () -> Unit,
    onEditTask: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onToggleCompletion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tasksByStatus = remember(tasks, currentTime) {
        tasks.groupBy {
        it.statusAt(currentTime)
        }
    }

    val completedTasks =
        tasksByStatus[TaskStatus.COMPLETED].orEmpty()

    val pendingTasks =
        tasksByStatus[TaskStatus.PENDING].orEmpty()

    val overdueTasks =
        tasksByStatus[TaskStatus.OVERDUE].orEmpty()

    val detailTasks = when (type) {
        "pending" -> pendingTasks
        "completed" -> completedTasks
        "overdue" -> overdueTasks
        else -> tasks
    }

    val title = when (type) {
        "pending" -> "Tarefas pendentes"
        "completed" -> "Tarefas concluídas"
        "overdue" -> "Tarefas atrasadas"
        else -> "Todas as tarefas"
    }

    val subtitle = when (type) {
        "pending" -> "Tarefas que ainda precisam de ser concluídas."
        "completed" -> "Histórico das tarefas concluídas."
        "overdue" -> "Tarefas cujo prazo já terminou."
        else -> "Visão geral de todas as tarefas."
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(
            onClick = onBack,
            enabled = !isSaving
        ) {
            Text("← Voltar às estatísticas")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (type == "all") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryItem(
                    title = "Pendentes",
                    value = pendingTasks.size,
                    modifier = Modifier.weight(1f)
                )

                SummaryItem(
                    title = "Concluídas",
                    value = completedTasks.size,
                    modifier = Modifier.weight(1f)
                )

                SummaryItem(
                    title = "Atrasadas",
                    value = overdueTasks.size,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        Text(
            text = "${detailTasks.size} tarefas encontradas",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (detailTasks.isEmpty()) {
            Text(
                text = when (type) {
                    "pending" -> "Não existem tarefas pendentes."
                    "completed" -> "Ainda não existem tarefas concluídas."
                    "overdue" -> "Não existem tarefas atrasadas."
                    else -> "Ainda não existem tarefas."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = detailTasks,
                    key = { it.id }
                ) { task ->
                    DetailTaskCard(
                        task = task,
			status = task.statusAt(currentTime),
                        isSaving = isSaving,
                        onEdit = { onEditTask(task.id) },
                        onDelete = { onDeleteTask(task.id) },
                        onToggleCompletion = {
                            onToggleCompletion(task.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryItem(
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun DetailTaskCard(
    task: Task,
    status: TaskStatus,
    isSaving: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleCompletion: () -> Unit
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = {
                        onToggleCompletion()
                    },
                    enabled = !isSaving
                )

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (task.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = task.notes,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Prioridade: ${task.priority.name.toPortuguese()}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Prazo: ${formatTaskDate(task.dueDate)}",
                style = MaterialTheme.typography.bodyLarge
            )

            if (task.category.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Categoria: ${task.category}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when (status) {
                    TaskStatus.COMPLETED -> "Concluída"
                    TaskStatus.PENDING -> "Pendente"
                    TaskStatus.OVERDUE -> "Atrasada"
                },
                style = MaterialTheme.typography.titleMedium,
                color = when (status) {
                    TaskStatus.COMPLETED ->
                        MaterialTheme.colorScheme.primary

                    TaskStatus.PENDING ->
                        MaterialTheme.colorScheme.onSurfaceVariant

                    TaskStatus.OVERDUE ->
                        MaterialTheme.colorScheme.error
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onEdit,
                    enabled = !isSaving
                ) {
                    Text("Editar")
                }

                TextButton(
                    onClick = {
                        showDeleteDialog = true
                    },
                    enabled = !isSaving
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isSaving) {
                    showDeleteDialog = false
                }
            },
            title = {
                Text("Eliminar tarefa")
            },
            text = {
                Text("Tens a certeza de que pretendes eliminar esta tarefa?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    enabled = !isSaving
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDeleteDialog = false
                    },
                    enabled = !isSaving
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private fun String.toPortuguese(): String {
    return when (uppercase(Locale.ROOT)) {
        "LOW" -> "Baixa"
        "MEDIUM" -> "Média"
        "HIGH" -> "Alta"
        else -> this
    }
}

private fun formatTaskDate(timestamp: Long?): String {
    if (timestamp == null) {
        return "Sem prazo"
    }

    val formatter = SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    )

    return formatter.format(Date(timestamp))
}