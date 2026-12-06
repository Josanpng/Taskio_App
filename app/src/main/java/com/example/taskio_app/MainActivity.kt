
package com.example.taskio_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.ui.tasks.TaskEditForm
import com.example.taskio_app.ui.tasks.TaskForm
import com.example.taskio_app.ui.tasks.TaskItem
import com.example.taskio_app.ui.theme.Taskio_AppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            var tasks by remember {
                mutableStateOf(listOf<Task>())
            }

            var editingIndex by remember {
                mutableStateOf<Int?>(null)
            }

            var deletingIndex by remember {
                mutableStateOf<Int?>(null)
            }

            var selectedFilter by remember {
                mutableStateOf("Todas")
            }

            val completedCount = tasks.count { it.isCompleted }
            val pendingCount = tasks.count { !it.isCompleted }

            val filteredTasks = when (selectedFilter) {
                "Pendentes" -> tasks.filter { !it.isCompleted }
                "Concluídas" -> tasks.filter { it.isCompleted }
                else -> tasks
            }

            Taskio_AppTheme {

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

                    // Contadores
                    Text(
                        text = "Total: ${tasks.size} | Pendentes: $pendingCount | Concluídas: $completedCount",
                        modifier = Modifier.padding(16.dp)
                    )

                    // Filtros
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Todas", "Pendentes", "Concluídas").forEach { filter ->

                            Button(
                                onClick = {
                                    selectedFilter = filter
                                }
                            ) {
                                Text(filter)
                            }
                        }
                    }

                    // Edição de tarefa
                    if (editingIndex != null &&
                        editingIndex!! in tasks.indices
                    ) {

                        val index = editingIndex!!
                        val selectedTask = tasks[index]

                        TaskEditForm(
                            task = selectedTask,

                            onTaskUpdated = { updatedTask ->
                                tasks = tasks.toMutableList().also {
                                    it[index] = updatedTask
                                }

                                editingIndex = null
                            },

                            onCancel = {
                                editingIndex = null
                            }
                        )

                    } else {

                        // Formulário de criação
                        TaskForm(
                            onTaskCreated = { task ->
                                tasks = tasks + task
                                selectedFilter = "Todas"
                            }
                        )

                        // Lista de tarefas com cartões coloridos
                        LazyColumn(
                            modifier = Modifier.weight(1f)
                        ) {

                            items(filteredTasks) { task ->

                                val originalIndex = tasks.indexOf(task)

                                if (originalIndex != -1) {

                                    TaskItem(
                                        task = task,

                                        onCheckedChange = { isChecked ->
                                            tasks = tasks.toMutableList().also {
                                                it[originalIndex] = task.copy(
                                                    isCompleted = isChecked
                                                )
                                            }
                                        },

                                        onEdit = {
                                            editingIndex = originalIndex
                                        },

                                        onDelete = {
                                            deletingIndex = originalIndex
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Confirmação de eliminação
                deletingIndex?.let { index ->

                    if (index in tasks.indices) {

                        AlertDialog(
                            onDismissRequest = {
                                deletingIndex = null
                            },

                            title = {
                                Text("Eliminar tarefa?")
                            },

                            text = {
                                Text(
                                    "Tens a certeza de que pretendes eliminar \"${tasks[index].title}\"?"
                                )
                            },

                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        tasks = tasks.toMutableList().also {
                                            it.removeAt(index)
                                        }

                                        deletingIndex = null
                                    }
                                ) {
                                    Text("Eliminar")
                                }
                            },

                            dismissButton = {
                                TextButton(
                                    onClick = {
                                        deletingIndex = null
                                    }
                                ) {
                                    Text("Cancelar")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
