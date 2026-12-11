
package com.example.taskio_app.ui.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Task
import kotlin.math.roundToInt

@Composable
fun StatisticsPlaceholder(
    tasks: List<Task>,
    onViewOverdueTasks: () -> Unit,
    onViewCompletedTasks: () -> Unit,
    onViewAllTasks: () -> Unit,
    onViewPendingTasks: () -> Unit,
    modifier: Modifier = Modifier,
    currentTime: Long = System.currentTimeMillis()
) {

    val total = tasks.size

    val completed = tasks.count {
        it.isCompleted
    }

    val pending = tasks.count {
        !it.isCompleted
    }

    val overdue = tasks.count { task ->
        !task.isCompleted &&
                task.dueDate?.let {
                    it < currentTime
                } == true
    }

    val progress = if (total > 0) {
        completed.toFloat() / total
    } else {
        0f
    }

    val percentage = (progress * 100).roundToInt()

    val primary = MaterialTheme.colorScheme.primary

    val success = Color(0xFF26866D)
    val warning = Color(0xFFD19A42)
    val danger = Color(0xFFC65D5D)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // ========================================
        // HEADER
        // ========================================

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Estatísticas",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Acompanha o teu progresso",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ========================================
        // PROGRESSO PRINCIPAL
        // ========================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    text = "Taxa de conclusão",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "$completed de $total tarefas",
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )

                Text(
                    text = when {
                        total == 0 ->
                            "Ainda não tens tarefas registadas."

                        percentage == 100 ->
                            "Excelente! Todas as tarefas concluídas."

                        else ->
                            "Continua assim. Cada tarefa concluída conta!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // ========================================
        // RESUMO DAS TAREFAS
        // ========================================

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Resumo das tarefas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // TOTAL

                StatisticCard(
                    title = "Total",
                    value = total,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f),
                    onClick = onViewAllTasks
                )

                // CONCLUÍDAS

                StatisticCard(
                    title = "Concluídas",
                    value = completed,
                    color = Color(0xFFDDF2E9),
                    modifier = Modifier.weight(1f),
                    valueColor = success,
                    onClick = onViewCompletedTasks
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // PENDENTES

                StatisticCard(
                    title = "Pendentes",
                    value = pending,
                    color = Color(0xFFFFF0D8),
                    modifier = Modifier.weight(1f),
                    valueColor = warning,
                    onClick = onViewPendingTasks
                )

                // ATRASADAS

                StatisticCard(
                    title = "Atrasadas",
                    value = overdue,
                    color = Color(0xFFF9E2E2),
                    modifier = Modifier.weight(1f),
                    valueColor = danger,
                    onClick = onViewOverdueTasks
                )
            }
        }

        // ========================================
        // DISTRIBUIÇÃO
        // ========================================

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Distribuição",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                DistributionRow(
                    title = "Concluídas",
                    count = completed,
                    total = total,
                    color = success
                )

                DistributionRow(
                    title = "Pendentes",
                    count = pending,
                    total = total,
                    color = warning
                )

                DistributionRow(
                    title = "Atrasadas",
                    count = overdue,
                    total = total,
                    color = danger
                )

                Text(
                    text = "As tarefas atrasadas também fazem parte das pendentes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ========================================
        // ATALHO PARA TAREFAS ATRASADAS
        // ========================================

        OutlinedButton(
            onClick = onViewOverdueTasks,
            modifier = Modifier.fillMaxWidth(),
            enabled = overdue > 0,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Ver tarefas atrasadas ($overdue)")
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }
}

// ========================================
// CARTÃO DE ESTATÍSTICA
// ========================================

@Composable
private fun StatisticCard(
    title: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null
) {

    Card(
        onClick = {
            onClick?.invoke()
        },
        enabled = onClick != null,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = color,
            disabledContainerColor = color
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
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF55596B)
            )

            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

// ========================================
// BARRA DE DISTRIBUIÇÃO
// ========================================

@Composable
private fun DistributionRow(
    title: String,
    count: Int,
    total: Int,
    color: Color
) {

    val fraction = if (total > 0) {
        count.toFloat() / total
    } else {
        0f
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "$count",
                fontWeight = FontWeight.SemiBold
            )
        }

        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
