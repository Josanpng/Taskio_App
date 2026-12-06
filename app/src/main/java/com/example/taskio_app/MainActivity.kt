
package com.example.taskio_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.ui.tasks.TaskEditForm
import com.example.taskio_app.ui.tasks.TaskForm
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

            Taskio_AppTheme {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (editingIndex != null) {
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
                        TaskForm(
                            onTaskCreated = { task ->
                                tasks = tasks + task
                            }
                        )

                        LazyColumn {
                            items(tasks.size) { index ->
                                val task = tasks[index]

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.isCompleted,
                                        onCheckedChange = { isChecked ->
                                            tasks = tasks.toMutableList().also {
                                                it[index] = task.copy(
                                                    isCompleted = isChecked
                                                )
                                            }
                                        }
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = task.title,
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
                                            "Prioridade: ${task.priority.name}"
                                        )
                                    }

                                    Column {
                                        Button(
                                            onClick = {
                                                editingIndex = index
                                            }
                                        ) {
                                            Text("Editar")
                                        }

                                        Button(
                                            onClick = {
                                                tasks = tasks.toMutableList().also {
                                                    it.removeAt(index)
                                                }
                                            }
                                        ) {
                                            Text("Eliminar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
