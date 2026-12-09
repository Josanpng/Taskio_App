
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private enum class TaskStatusFilter {
    ALL,
    PENDING,
    OVERDUE,
    COMPLETED
}

private enum class TaskPriorityFilter {
    ALL,
    LOW,
    MEDIUM,
    HIGH
}

private enum class TaskSortOption {
    DEFAULT,
    PRIORITY_HIGH_FIRST,
    PRIORITY_LOW_FIRST,
    DATE_NEAREST,
    DATE_FARTHEST
}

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

    var searchQuery by remember {
        mutableStateOf("")
    }

    var selectedStatus by remember {
        mutableStateOf(TaskStatusFilter.ALL)
    }

    var selectedPriority by remember {
        mutableStateOf(TaskPriorityFilter.ALL)
    }

    var selectedSort by remember {
        mutableStateOf(TaskSortOption.DEFAULT)
    }

    val zone = remember {
        ZoneId.systemDefault()
    }

    val today = LocalDate.now(zone)

    // PESQUISA E FILTROS

    val filteredTasks = remember(
        tasks,
        searchQuery,
        selectedStatus,
        selectedPriority,
        today,
        zone
    ) {
        tasks.filter { task ->

            val matchesSearch = task.title.contains(
                searchQuery.trim(),
                ignoreCase = true
            )

            val taskDate = task.dueDate?.let {
                Instant.ofEpochMilli(it)
                    .atZone(zone)
                    .toLocalDate()
            }

            val matchesStatus = when (selectedStatus) {

                TaskStatusFilter.ALL -> true

                TaskStatusFilter.PENDING ->
                    !task.isCompleted &&
                            (taskDate == null || !taskDate.isBefore(today))

                TaskStatusFilter.OVERDUE ->
                    !task.isCompleted &&
                            taskDate != null &&
                            taskDate.isBefore(today)

                TaskStatusFilter.COMPLETED ->
                    task.isCompleted
            }

            val matchesPriority = when (selectedPriority) {

                TaskPriorityFilter.ALL -> true

                TaskPriorityFilter.LOW ->
                    task.priority == Priority.LOW

                TaskPriorityFilter.MEDIUM ->
                    task.priority == Priority.MEDIUM

                TaskPriorityFilter.HIGH ->
                    task.priority == Priority.HIGH
            }

            matchesSearch && matchesStatus && matchesPriority
        }
    }

    // ORDENAÇÃO

    val sortedTasks = remember(
        filteredTasks,
        selectedSort
    ) {
        when (selectedSort) {

            TaskSortOption.DEFAULT -> filteredTasks

            TaskSortOption.PRIORITY_HIGH_FIRST ->
                filteredTasks.sortedBy { task ->
                    when (task.priority) {
                        Priority.HIGH -> 0
                        Priority.MEDIUM -> 1
                        Priority.LOW -> 2
                    }
                }

            TaskSortOption.PRIORITY_LOW_FIRST ->
                filteredTasks.sortedByDescending { task ->
                    when (task.priority) {
                        Priority.LOW -> 0
                        Priority.MEDIUM -> 1
                        Priority.HIGH -> 2
                    }
                }

            TaskSortOption.DATE_NEAREST ->
                filteredTasks.sortedWith(
                    compareBy<Task> {
                        it.dueDate == null
                    }.thenBy {
                        it.dueDate ?: Long.MAX_VALUE
                    }
                )

            TaskSortOption.DATE_FARTHEST ->
                filteredTasks.sortedWith(
                    compareBy<Task> {
                        it.dueDate == null
                    }.thenByDescending {
                        it.dueDate ?: Long.MIN_VALUE
                    }
                )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // TÍTULO

        Text(
            text = "Minhas tarefas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CONTADORES

        Text(
            text = "Total: ${allTasks.size} | " +
                    "Pendentes: ${allTasks.count { !it.isCompleted }} | " +
                    "Concluídas: ${allTasks.count { it.isCompleted }}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        // CRIAR TAREFA

        Button(
            onClick = onCreateTask,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Nova tarefa")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // PESQUISA

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Pesquisar tarefas...")
            },
            leadingIcon = {
                Text(
                    text = "⌕",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            searchQuery = ""
                        }
                    ) {
                        Text("✕")
                    }
                }
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // FILTRO DE PRIORIDADE

        Text(
            text = "Prioridade",
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = selectedPriority == TaskPriorityFilter.ALL,
                onClick = {
                    selectedPriority = TaskPriorityFilter.ALL
                },
                label = { Text("Todas") }
            )

            FilterChip(
                selected = selectedPriority == TaskPriorityFilter.LOW,
                onClick = {
                    selectedPriority = TaskPriorityFilter.LOW
                },
                label = { Text("Baixa") }
            )

            FilterChip(
                selected = selectedPriority == TaskPriorityFilter.MEDIUM,
                onClick = {
                    selectedPriority = TaskPriorityFilter.MEDIUM
                },
                label = { Text("Média") }
            )

            FilterChip(
                selected = selectedPriority == TaskPriorityFilter.HIGH,
                onClick = {
                    selectedPriority = TaskPriorityFilter.HIGH
                },
                label = { Text("Alta") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // FILTRO DE ESTADO

        Text(
            text = "Estado",
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = selectedStatus == TaskStatusFilter.ALL,
                onClick = {
                    selectedStatus = TaskStatusFilter.ALL
                },
                label = { Text("Todas") }
            )

            FilterChip(
                selected = selectedStatus == TaskStatusFilter.PENDING,
                onClick = {
                    selectedStatus = TaskStatusFilter.PENDING
                },
                label = { Text("Pendentes") }
            )

            FilterChip(
                selected = selectedStatus == TaskStatusFilter.OVERDUE,
                onClick = {
                    selectedStatus = TaskStatusFilter.OVERDUE
                },
                label = { Text("Atrasadas") }
            )

            FilterChip(
                selected = selectedStatus == TaskStatusFilter.COMPLETED,
                onClick = {
                    selectedStatus = TaskStatusFilter.COMPLETED
                },
                label = { Text("Concluídas") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ORDENAÇÃO

        Text(
            text = "Ordenar por",
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = selectedSort == TaskSortOption.DEFAULT,
                onClick = {
                    selectedSort = TaskSortOption.DEFAULT
                },
                label = { Text("Padrão") }
            )

            FilterChip(
                selected = selectedSort == TaskSortOption.PRIORITY_HIGH_FIRST,
                onClick = {
                    selectedSort = TaskSortOption.PRIORITY_HIGH_FIRST
                },
                label = { Text("Alta primeiro") }
            )

            FilterChip(
                selected = selectedSort == TaskSortOption.PRIORITY_LOW_FIRST,
                onClick = {
                    selectedSort = TaskSortOption.PRIORITY_LOW_FIRST
                },
                label = { Text("Baixa primeiro") }
            )

            FilterChip(
                selected = selectedSort == TaskSortOption.DATE_NEAREST,
                onClick = {
                    selectedSort = TaskSortOption.DATE_NEAREST
                },
                label = { Text("Data próxima") }
            )

            FilterChip(
                selected = selectedSort == TaskSortOption.DATE_FARTHEST,
                onClick = {
                    selectedSort = TaskSortOption.DATE_FARTHEST
                },
                label = { Text("Data distante") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // LIMPAR PESQUISA E FILTROS

        val hasActiveFilters =
            searchQuery.isNotBlank() ||
                    selectedStatus != TaskStatusFilter.ALL ||
                    selectedPriority != TaskPriorityFilter.ALL

        val hasActiveSort =
            selectedSort != TaskSortOption.DEFAULT

        if (hasActiveFilters || hasActiveSort) {
            TextButton(
                onClick = {
                    searchQuery = ""
                    selectedStatus = TaskStatusFilter.ALL
                    selectedPriority = TaskPriorityFilter.ALL
                    selectedSort = TaskSortOption.DEFAULT
                }
            ) {
                Text("Limpar pesquisa, filtros e ordenação")
            }
        }

        // RESULTADOS

        Text(
            text = "${sortedTasks.size} tarefas encontradas",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (sortedTasks.isEmpty()) {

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
                    items = sortedTasks,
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

    // CONFIRMAÇÃO DE ELIMINAÇÃO

    taskToDelete?.let { task ->

        AlertDialog(
            onDismissRequest = {
                taskToDelete = null
            },
            title = {
                Text("Eliminar tarefa?")
            },
            text = {
                Text(
                    "Tens a certeza de que pretendes eliminar \"${task.title}\"?"
                )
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
