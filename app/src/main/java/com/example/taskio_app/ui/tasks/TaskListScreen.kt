
package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.data.model.TaskStatus
import com.example.taskio_app.data.model.statusAt
import java.time.Instant
import java.time.ZoneId

private enum class TaskStatusFilter {
    ALL, PENDING, OVERDUE, COMPLETED
}

private enum class TaskPriorityFilter {
    ALL, LOW, MEDIUM, HIGH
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
    modifier: Modifier = Modifier,
    currentTime: Long = System.currentTimeMillis()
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

    val zone = ZoneId.systemDefault()

    val today = remember(currentTime, zone) {
        Instant.ofEpochMilli(currentTime)
            .atZone(zone)
            .toLocalDate()
    }

    // CONTADORES

    val totalCount = allTasks.size

    val statusCounts = remember(allTasks, today, zone) {
        allTasks.groupingBy {
            it.statusAt(currentTime, zone)
        }.eachCount()
    }

    val pendingCount =
        statusCounts[TaskStatus.PENDING] ?: 0

    val overdueCount =
        statusCounts[TaskStatus.OVERDUE] ?: 0

    val completedCount =
        statusCounts[TaskStatus.COMPLETED] ?: 0

    val unfinishedCount = pendingCount + overdueCount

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

            val status = task.statusAt(currentTime, zone)

            val matchesStatus = when (selectedStatus) {

                TaskStatusFilter.ALL -> true

                TaskStatusFilter.PENDING ->
                    status == TaskStatus.PENDING

                TaskStatusFilter.OVERDUE ->
                    status == TaskStatus.OVERDUE

                TaskStatusFilter.COMPLETED ->
                    status == TaskStatus.COMPLETED
            }

            val matchesPriority = when (selectedPriority) {
                TaskPriorityFilter.ALL -> true
                TaskPriorityFilter.LOW -> task.priority == Priority.LOW
                TaskPriorityFilter.MEDIUM -> task.priority == Priority.MEDIUM
                TaskPriorityFilter.HIGH -> task.priority == Priority.HIGH
            }

            matchesSearch && matchesStatus && matchesPriority
        }
    }

    // ORDENAÇÃO

    val sortedTasks = remember(filteredTasks, selectedSort) {
        when (selectedSort) {

            TaskSortOption.DEFAULT -> filteredTasks

            TaskSortOption.PRIORITY_HIGH_FIRST ->
                filteredTasks.sortedBy {
                    when (it.priority) {
                        Priority.HIGH -> 0
                        Priority.MEDIUM -> 1
                        Priority.LOW -> 2
                    }
                }

            TaskSortOption.PRIORITY_LOW_FIRST ->
                filteredTasks.sortedBy {
                    when (it.priority) {
                        Priority.LOW -> 0
                        Priority.MEDIUM -> 1
                        Priority.HIGH -> 2
                    }
                }

            TaskSortOption.DATE_NEAREST ->
                filteredTasks.sortedWith(
                    compareBy<Task> { it.dueDate == null }
                        .thenBy { it.dueDate ?: Long.MAX_VALUE }
                )

            TaskSortOption.DATE_FARTHEST ->
                filteredTasks.sortedWith(
                    compareBy<Task> { it.dueDate == null }
                        .thenByDescending { it.dueDate ?: Long.MIN_VALUE }
                )
        }
    }

    val hasActiveFilters =
        searchQuery.isNotBlank() ||
                selectedStatus != TaskStatusFilter.ALL ||
                selectedPriority != TaskPriorityFilter.ALL ||
                selectedSort != TaskSortOption.DEFAULT

    // INTERFACE

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // CABEÇALHO DESTAQUE
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("A tua agenda", style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary)
                            Text("$unfinishedCount por concluir · $totalCount tarefas", style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f))
                        }
                        Button(onClick = onCreateTask, shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary,
                                contentColor = MaterialTheme.colorScheme.primary)) { Text("+ Criar") }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { if (totalCount == 0) 0f else completedCount.toFloat() / totalCount },
                        modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onPrimary,
                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$completedCount concluídas", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f))
                        Text("$totalCount no total", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f))
                    }
                }
            }
        }
        // PESQUISA E FILTROS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Pesquisar tarefas") },
                    leadingIcon = { Text("⌕", style = MaterialTheme.typography.titleLarge) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) TextButton(onClick = { searchQuery = "" }) { Text("Limpar") }
                    },
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Refinar lista", style = MaterialTheme.typography.titleSmall)
                                Text("Estado, prioridade e ordem", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (hasActiveFilters) {
                                TextButton(onClick = {
                                    searchQuery = ""
                                    selectedPriority = TaskPriorityFilter.ALL
                                    selectedStatus = TaskStatusFilter.ALL
                                    selectedSort = TaskSortOption.DEFAULT
                                }) { Text("Limpar") }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DropdownFilter(
                                label = "Estado", selectedValue = selectedStatus.label(),
                                options = listOf("Todas", "Pendentes", "Atrasadas", "Concluídas"),
                                modifier = Modifier.weight(1f),
                                onSelected = { value -> selectedStatus = when (value) {
                                    "Pendentes" -> TaskStatusFilter.PENDING
                                    "Atrasadas" -> TaskStatusFilter.OVERDUE
                                    "Concluídas" -> TaskStatusFilter.COMPLETED
                                    else -> TaskStatusFilter.ALL
                                } }
                            )
                            DropdownFilter(
                                label = "Prioridade", selectedValue = selectedPriority.label(),
                                options = listOf("Todas", "Baixa", "Média", "Alta"),
                                modifier = Modifier.weight(1f),
                                onSelected = { value -> selectedPriority = when (value) {
                                    "Baixa" -> TaskPriorityFilter.LOW
                                    "Média" -> TaskPriorityFilter.MEDIUM
                                    "Alta" -> TaskPriorityFilter.HIGH
                                    else -> TaskPriorityFilter.ALL
                                } }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        DropdownFilter(
                            label = "Ordenar por", selectedValue = selectedSort.shortLabel(),
                            options = listOf("Padrão", "Alta primeiro", "Baixa primeiro", "Data próxima", "Data distante"),
                            modifier = Modifier.fillMaxWidth(),
                            onSelected = { value -> selectedSort = when (value) {
                                "Alta primeiro" -> TaskSortOption.PRIORITY_HIGH_FIRST
                                "Baixa primeiro" -> TaskSortOption.PRIORITY_LOW_FIRST
                                "Data próxima" -> TaskSortOption.DATE_NEAREST
                                "Data distante" -> TaskSortOption.DATE_FARTHEST
                                else -> TaskSortOption.DEFAULT
                            } }
                        )
                    }
                }
            }
        }
        // RESULTADOS

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "As tuas tarefas",
                    style = MaterialTheme.typography.titleLarge
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${sortedTasks.size} encontradas",
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 6.dp
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (sortedTasks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nenhuma tarefa encontrada",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Altera os filtros ou cria uma nova tarefa.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            items(
                items = sortedTasks,
                key = { it.id }
            ) { task ->
                TaskItem(
                    task = task,
		    currentTime = currentTime,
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

        item {
            Spacer(modifier = Modifier.height(16.dp))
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

// SELETOR REUTILIZÁVEL

@Composable
private fun DropdownFilter(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(5.dp))

        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 6.dp,
                    vertical = 4.dp
                )
            ) {
                Text(
                    text = selectedValue,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = "⌄",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(option)
                        },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// CONTADORES

@Composable
private fun TaskCounter(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

// NOMES DOS FILTROS

private fun TaskPriorityFilter.label(): String {
    return when (this) {
        TaskPriorityFilter.ALL -> "Todas"
        TaskPriorityFilter.LOW -> "Baixa"
        TaskPriorityFilter.MEDIUM -> "Média"
        TaskPriorityFilter.HIGH -> "Alta"
    }
}

private fun TaskStatusFilter.label(): String {
    return when (this) {
        TaskStatusFilter.ALL -> "Todas"
        TaskStatusFilter.PENDING -> "Pendentes"
        TaskStatusFilter.OVERDUE -> "Atrasadas"
        TaskStatusFilter.COMPLETED -> "Concluídas"
    }
}

private fun TaskSortOption.shortLabel(): String {
    return when (this) {
        TaskSortOption.DEFAULT -> "Padrão"
        TaskSortOption.PRIORITY_HIGH_FIRST -> "Alta"
        TaskSortOption.PRIORITY_LOW_FIRST -> "Baixa"
        TaskSortOption.DATE_NEAREST -> "Data ↑"
        TaskSortOption.DATE_FARTHEST -> "Data ↓"
    }
}
