
package com.example.taskio_app.ui.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import kotlin.math.roundToInt

@Composable
fun StatisticsPlaceholder(
    tasks: List<Task>,
    onViewOverdueTasks: () -> Unit,
    modifier: Modifier = Modifier,
    currentTime: Long = System.currentTimeMillis()
) {

    val total = tasks.size

    val completed = tasks.count {
        it.isCompleted
    }

    // Preserva a regra atual de tarefas pendentes.
    val pending = tasks.count {
        !it.isCompleted
    }

    // Preserva a regra atual até o alinhamento
    // das alterações de vencimento do PR #8.
    val overdue = tasks.count { task ->
        !task.isCompleted &&
                task.dueDate?.let { it < currentTime } == true
    }

    val progress = if (total > 0) {
        completed.toFloat() / total
    } else {
        0f
    }

    val priorityCounts = remember(tasks) {
        tasks.groupingBy { it.priority }.eachCount()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Estatísticas",
            style = MaterialTheme.typography.headlineMedium
        )

        // Indicadores gerais

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            StatisticsCard(
                title = "Total de tarefas",
                count = total,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )

            StatisticsCard(
                title = "Concluídas",
                count = completed,
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            StatisticsCard(
                title = "Pendentes",
                count = pending,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )

            StatisticsCard(
                title = "Atrasadas",
                count = overdue,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        }

        // Progresso geral

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Progresso geral",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "${(progress * 100).roundToInt()}%",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = "$completed de $total concluídas",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Distribuição por prioridade

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Distribuição por prioridade",
                    style = MaterialTheme.typography.titleMedium
                )

                PriorityStatisticsRow(
                    label = "Alta",
                    count = priorityCounts[Priority.HIGH] ?: 0,
                    total = total,
                    color = Color(0xFFC62828)
                )

                PriorityStatisticsRow(
                    label = "Média",
                    count = priorityCounts[Priority.MEDIUM] ?: 0,
                    total = total,
                    color = Color(0xFFB45309)
                )

                PriorityStatisticsRow(
                    label = "Baixa",
                    count = priorityCounts[Priority.LOW] ?: 0,
                    total = total,
                    color = Color(0xFF2E7D32)
                )
            }
        }

        Button(
            onClick = onViewOverdueTasks,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver tarefas atrasadas")
        }
    }
}

@Composable
private fun StatisticsCard(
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = color
            )
        }
    }
}

@Composable
private fun PriorityStatisticsRow(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {

    val progress = if (total > 0) {
        count.toFloat() / total
    } else {
        0f
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = label,
                color = color,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "$count (${(progress * 100).roundToInt()}%)",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}
