package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.taskio_app.R
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.data.model.TaskFilter
import com.example.taskio_app.data.model.TaskStatus
import com.example.taskio_app.data.model.Ordenacao
import com.example.taskio_app.data.model.statusAt
import com.example.taskio_app.ui.components.OrdemTopBar
import com.example.taskio_app.ui.components.SummaryCard
import java.time.ZoneId
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class TaskStatusFilter {
    ALL, PENDING, OVERDUE, COMPLETED
}

private enum class TaskSortOption {
    DEFAULT,
    PRIORITY_HIGH_FIRST,
    PRIORITY_LOW_FIRST,
    DATE_NEAREST,
    DATE_FARTHEST
}

private fun TaskStatusFilter.toTaskFilter(): TaskFilter =
    when (this) {
        TaskStatusFilter.ALL -> TaskFilter.TODOS
        TaskStatusFilter.PENDING -> TaskFilter.PENDENTES
        TaskStatusFilter.OVERDUE -> TaskFilter.ATRASADAS
        TaskStatusFilter.COMPLETED -> TaskFilter.CONCLUIDAS
    }

private fun TaskFilter.toTaskStatusFilter(): TaskStatusFilter =
    when (this) {
        TaskFilter.TODOS -> TaskStatusFilter.ALL
        TaskFilter.PENDENTES -> TaskStatusFilter.PENDING
        TaskFilter.ATRASADAS -> TaskStatusFilter.OVERDUE
        TaskFilter.CONCLUIDAS -> TaskStatusFilter.COMPLETED
    }

@Composable
fun TaskListScreen(
    tasks: List<Task>,
    allTasks: List<Task>,
    onCreateTask: () -> Unit,
    onEditTask: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onToggleCompletion: (Int) -> Unit,
    onGoToStatistics: () -> Unit,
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

    var selectedSort by remember {
        mutableStateOf(TaskSortOption.DEFAULT)
    }

    val zone = remember {
        ZoneId.systemDefault()
    }

    // CONTADORES

    val statusCounts = remember(allTasks, currentTime, zone) {
        allTasks
            .groupingBy { it.statusAt(currentTime, zone) }
            .eachCount()
    }

    val pendingCount =
        statusCounts[TaskStatus.PENDING] ?: 0

    val completedCount =
        statusCounts[TaskStatus.COMPLETED] ?: 0

    val overdueCount =
        statusCounts[TaskStatus.OVERDUE] ?: 0

    // PESQUISA E FILTROS

    val filteredTasks = remember(
        tasks,
        searchQuery,
        selectedStatus,
        currentTime,
        zone
    ) {

        tasks.filter { task ->

            val matchesSearch = task.title.contains(
                searchQuery.trim(),
                ignoreCase = true
            )

            val status = task.statusAt(currentTime, zone)

            val matchesStatus = when (selectedStatus) {

                TaskStatusFilter.ALL ->
                    true

                TaskStatusFilter.PENDING ->
                    status == TaskStatus.PENDING

                TaskStatusFilter.OVERDUE ->
                    status == TaskStatus.OVERDUE

                TaskStatusFilter.COMPLETED ->
                    status == TaskStatus.COMPLETED
            }

            matchesSearch && matchesStatus
        }
    }

    // ORDENAÇÃO

    val sortedTasks = remember(
        filteredTasks,
        selectedSort
    ) {

        when (selectedSort) {

            TaskSortOption.DEFAULT ->
                filteredTasks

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

    // INTERFACE

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // CABEÇALHO

        item {

            OrdemTopBar(

                orderLabel = if (
                    selectedSort == TaskSortOption.DATE_NEAREST ||
                    selectedSort == TaskSortOption.DATE_FARTHEST
                ) {
                    Ordenacao.PRAZO.label
                } else {
                    Ordenacao.PRIORIDADE.label
                },

                onOrderClick = {

                    selectedSort =
                        if (
                            selectedSort == TaskSortOption.DATE_NEAREST ||
                            selectedSort == TaskSortOption.DATE_FARTHEST
                        ) {
                            TaskSortOption.PRIORITY_HIGH_FIRST
                        } else {
                            TaskSortOption.DATE_NEAREST
                        }
                },

                logo = {

                    Image(
                        painter = painterResource(
                            R.drawable.ordem_cone_do_app
                        ),
                        contentDescription = "Logo TaskIO",
                        modifier = Modifier.height(40.dp)
                    )
                }
            )
        }

        // CONTADORES

        item {

            SummaryCard(
                pendentes = pendingCount,
                concluidas = completedCount,
                atrasadas = overdueCount
            )
        }

        // FILTROS SUPERIORES

        item {

            FilterSection(
                selectedFilter = selectedStatus.toTaskFilter(),
                onFilterSelected = {
                    selectedStatus = it.toTaskStatusFilter()
                }
            )
        }

        // AGENDA

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    "A tua agenda",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    TextButton(
                        onClick = onGoToStatistics
                    ) {
                        Text("Estatísticas")
                    }

                    Button(
                        onClick = onCreateTask
                    ) {
                        Text("+ Criar")
                    }
                }
            }
        }

        // PESQUISA

        item {

            OutlinedTextField(

                value = searchQuery,

                onValueChange = {
                    searchQuery = it
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {
                    Text("Pesquisar tarefas")
                },

                leadingIcon = {
                    Text(
                        "⌕",
                        style = MaterialTheme.typography.titleLarge
                    )
                },

                trailingIcon = {

                    if (searchQuery.isNotEmpty()) {

                        TextButton(
                            onClick = {
                                searchQuery = ""
                            }
                        ) {
                            Text("Limpar")
                        }
                    }
                },

                shape = RoundedCornerShape(18.dp),

                singleLine = true
            )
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

        // LISTA VAZIA

        if (sortedTasks.isEmpty()) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant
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

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant,

                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

        } else {

            // TAREFAS

            items(
                items = sortedTasks,
                key = { it.id }
            ) { task ->

                TaskCard(

                    task = task,

                    currentTime = currentTime,

                    onClick = {
                        onEditTask(task.id)
                    },

                    onToggleCompleted = {
                        onToggleCompletion(task.id)
                    },

                    onDelete = {
                        taskToDelete = task
                    },

                    dueDateText = task.dueDate?.let {

                        SimpleDateFormat(
                            "dd/MM/yyyy",
                            Locale.getDefault()
                        ).format(Date(it))

                    } ?: "Sem prazo"
                )
            }
        }

        item {
            Spacer(
                modifier = Modifier.height(16.dp)
            )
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