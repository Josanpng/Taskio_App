
package com.example.taskio_app.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.data.model.TaskStatus
import com.example.taskio_app.data.model.statusAt
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun CalendarScreen(
    tasks: List<Task>,
    currentTime: Long,
    onEditTask: (Int) -> Unit,
    onToggleCompletion: (Int) -> Unit
) {
    val zone = ZoneId.systemDefault()

    val today = remember(currentTime, zone) {
        Instant.ofEpochMilli(currentTime)
            .atZone(zone)
            .toLocalDate()
    }

    var displayedMonth by remember {
        mutableStateOf(YearMonth.from(today))
    }

    var selectedDate by remember {
        mutableStateOf(today)
    }

    var isWeekView by remember {
        mutableStateOf(false)
    }

    val monthFormatter = remember {
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale("pt", "BR")
        )
    }

    val dayFormatter = remember {
        DateTimeFormatter.ofPattern(
            "EEEE, dd 'de' MMMM",
            Locale("pt", "BR")
        )
    }

    val shortDateFormatter = remember {
        DateTimeFormatter.ofPattern(
            "dd/MM",
            Locale("pt", "BR")
        )
    }

    // AGRUPAR TAREFAS POR DATA

    val tasksByDate = remember(tasks, zone) {
        tasks.filter { it.dueDate != null }
            .groupBy { task ->
                Instant.ofEpochMilli(task.dueDate!!)
                    .atZone(zone)
                    .toLocalDate()
            }
    }

    // DEFINIR O PERÍODO DA AGENDA

    val weekStart = selectedDate.with(
        TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
    )

    val weekEnd = weekStart.plusDays(6)

    val agendaDates = if (isWeekView) {
        (0L..6L).map { weekStart.plusDays(it) }
    } else {
        listOf(selectedDate)
    }

    // TAREFAS DO PERÍODO SELECIONADO

    val agendaTasks = agendaDates.flatMap { date ->
        tasksByDate[date].orEmpty().map { task ->
            date to task
        }
    }

    // CLASSIFICAR TAREFAS

    val agendaTasksByStatus = agendaTasks.groupBy { (_, task) ->
        task.statusAt(currentTime, zone)
    }

    val overdueTasks =
        agendaTasksByStatus[TaskStatus.OVERDUE].orEmpty()

    val pendingTasks =
        agendaTasksByStatus[TaskStatus.PENDING].orEmpty()

    val completedTasks =
        agendaTasksByStatus[TaskStatus.COMPLETED].orEmpty()

    val weekDays = listOf(
        "Seg", "Ter", "Qua", "Qui",
        "Sex", "Sáb", "Dom"
    )

    val firstDay = displayedMonth.atDay(1)
    val daysInMonth = displayedMonth.lengthOfMonth()
    val offset = firstDay.dayOfWeek.value - 1
    val totalCells = ((offset + daysInMonth + 6) / 7) * 7

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // TÍTULO

        Text(
            text = "Calendário",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SELETOR MÊS / SEMANA

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            SegmentedButton(
                selected = !isWeekView,
                onClick = {
                    isWeekView = false
                    displayedMonth = YearMonth.from(selectedDate)
                },
                shape = SegmentedButtonDefaults.itemShape(
                    index = 0,
                    count = 2
                )
            ) {
                Text("Mês")
            }

            SegmentedButton(
                selected = isWeekView,
                onClick = {
                    isWeekView = true
                },
                shape = SegmentedButtonDefaults.itemShape(
                    index = 1,
                    count = 2
                )
            ) {
                Text("Semana")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // NAVEGAÇÃO DO CALENDÁRIO

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (isWeekView) {
                        selectedDate = selectedDate.minusWeeks(1)
                        displayedMonth = YearMonth.from(selectedDate)
                    } else {
                        displayedMonth = displayedMonth.minusMonths(1)
                        selectedDate = displayedMonth.atDay(1)
                    }
                }
            ) {
                Text(
                    "‹",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Text(
                text = if (isWeekView) {
                    "${weekStart.format(shortDateFormatter)} – " +
                            "${weekEnd.format(shortDateFormatter)}"
                } else {
                    displayedMonth.format(monthFormatter)
                        .replaceFirstChar { it.uppercase() }
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = {
                    if (isWeekView) {
                        selectedDate = selectedDate.plusWeeks(1)
                        displayedMonth = YearMonth.from(selectedDate)
                    } else {
                        displayedMonth = displayedMonth.plusMonths(1)
                        selectedDate = displayedMonth.atDay(1)
                    }
                }
            ) {
                Text(
                    "›",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // VISUALIZAÇÃO SEMANAL

        if (isWeekView) {

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(7) { index ->

                    val date = weekStart.plusDays(index.toLong())

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = weekDays[index],
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        CalendarDayCell(
                            date = date,
                            dayTasks = tasksByDate[date].orEmpty(),
                            isSelected = selectedDate == date,
                            isToday = today == date,
                            onClick = {
                                selectedDate = date
                            }
                        )
                    }
                }
            }

        } else {

            // VISUALIZAÇÃO MENSAL

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                weekDays.forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(totalCells / 7) { week ->

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        repeat(7) { weekday ->

                            val cellIndex = week * 7 + weekday
                            val dayNumber = cellIndex - offset + 1

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (dayNumber in 1..daysInMonth) {

                                    val date = displayedMonth.atDay(dayNumber)

                                    CalendarDayCell(
                                        date = date,
                                        dayTasks = tasksByDate[date].orEmpty(),
                                        isSelected = selectedDate == date,
                                        isToday = today == date,
                                        onClick = {
                                            selectedDate = date
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(12.dp))

        // CABEÇALHO DA AGENDA

        Text(
            text = if (isWeekView) {
                "Agenda da semana"
            } else {
                selectedDate.format(dayFormatter)
                    .replaceFirstChar { it.uppercase() }
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (isWeekView) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${weekStart.format(shortDateFormatter)} – " +
                        weekEnd.format(shortDateFormatter),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // CONTADORES DO PERÍODO

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AgendaCounter(
                title = "Atrasadas",
                count = overdueTasks.size,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )

            AgendaCounter(
                title = "Pendentes",
                count = pendingTasks.size,
                color = Color(0xFFF9A825),
                modifier = Modifier.weight(1f)
            )

            AgendaCounter(
                title = "Concluídas",
                count = completedTasks.size,
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AGENDA DIÁRIA OU SEMANAL

        if (agendaTasks.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isWeekView) {
                        "Nenhuma tarefa nesta semana."
                    } else {
                        "Nenhuma tarefa para este dia."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // ORGANIZAR AS TAREFAS POR DIA

                agendaDates.forEach { date ->

                    val dayTasks = tasksByDate[date].orEmpty()

                    if (dayTasks.isNotEmpty()) {

                        item(
                            key = "day-$date"
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = date.format(dayFormatter)
                                        .replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                if (date == today) {
                                    Text(
                                        text = "Hoje",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = "${dayTasks.size} " +
                                        if (dayTasks.size == 1) {
                                            "tarefa"
                                        } else {
                                            "tarefas"
                                        },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        items(
                            items = dayTasks,
                            key = { "task-$date-${it.id}" }
                        ) { task ->

                            val status = task.statusAt(currentTime, zone)

                            val taskStatus = when (status) {
                                TaskStatus.COMPLETED -> "Concluída"
                                TaskStatus.OVERDUE -> "Atrasada"
                                TaskStatus.PENDING -> "Pendente"
                            }

                            val statusColor = when (status) {
                                TaskStatus.COMPLETED ->
                                    Color(0xFF2E7D32)

                                TaskStatus.OVERDUE ->
                                    MaterialTheme.colorScheme.error

                                TaskStatus.PENDING ->
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            TaskAgendaCard(
                                task = task,
                                status = taskStatus,
                                statusColor = statusColor,
                                onEdit = {
                                    onEditTask(task.id)
                                },
                                onToggle = {
                                    onToggleCompletion(task.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// COMPONENTE DO DIA NO CALENDÁRIO

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    dayTasks: List<Task>,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(2.dp)
            .clip(CircleShape)
            .background(
                when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            color = when {
                isSelected -> MaterialTheme.colorScheme.onPrimary
                isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            },
            fontWeight = if (isSelected || isToday) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.height(6.dp)
        ) {
            if (dayTasks.any { !it.isCompleted }) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                )
            }

            if (dayTasks.any { it.isCompleted }) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        )
                )
            }
        }
    }
}

// CONTADOR DA AGENDA

@Composable
private fun AgendaCounter(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.10f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// CARTÃO DA TAREFA

@Composable
private fun TaskAgendaCard(
    task: Task,
    status: String,
    statusColor: Color,
    onEdit: () -> Unit,
    onToggle: () -> Unit
) {
    val priorityColor = when (task.priority) {
        Priority.LOW -> Color(0xFF2E7D32)
        Priority.MEDIUM -> Color(0xFFF9A825)
        Priority.HIGH -> Color(0xFFC62828)
    }

    val priorityLabel = when (task.priority) {
        Priority.LOW -> "Baixa"
        Priority.MEDIUM -> "Média"
        Priority.HIGH -> "Alta"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = priorityColor.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = {
                    onToggle()
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (task.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Descrição: ${task.notes}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (task.category.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Categoria: ${task.category}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Prioridade: $priorityLabel",
                    color = priorityColor,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = status,
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            TextButton(
                onClick = onEdit
            ) {
                Text("Editar")
            }
        }
    }
}
