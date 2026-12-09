
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Task

@Composable
fun TaskListScreen(
    tasks: List<Task>,
    allTasks: List<Task>,
    onCreateTask: () -> Unit,
    onEditTask: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onToggleCompletion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var taskToDelete by remember {
        mutableStateOf<Task?>(null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Minhas tarefas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Total: ${allTasks.size} | " +
                    "Pendentes: ${allTasks.count { !it.isCompleted }} | " +
                    "Concluídas: ${allTasks.count { it.isCompleted }}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onCreateTask,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Nova tarefa")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Nenhuma tarefa encontrada.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = tasks,
                    key = { task -> task.id }
                ) { task ->
                    TaskItem(
                        task = task,
                        onCheckedChange = {
                            onToggleCompletion(task.id)
                        },
                        onEdit = {
                            onEditTask(task.id)
                        },
                        onDelete = {
                            taskToDelete = task
                        }
                    )
                }
            }
        }
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = {
                taskToDelete = null
            },
            title = {
                Text("Eliminar tarefa?")
            },
            text = {
                Text("Tens a certeza de que pretendes eliminar \"${task.title}\"?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTask(task.id)
                        taskToDelete = null
                    }
                ) {
                    Text(
                        "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        taskToDelete = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
