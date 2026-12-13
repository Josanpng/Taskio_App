package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.data.model.TaskStatus
import com.example.taskio_app.data.model.statusAt
import com.example.taskio_app.ui.components.TaskChip
import com.example.taskio_app.ui.theme.ChipAtrasadaBg
import com.example.taskio_app.ui.theme.ChipAtrasadaText
import com.example.taskio_app.ui.theme.ChipConcluidaBg
import com.example.taskio_app.ui.theme.ChipConcluidaText
import com.example.taskio_app.ui.theme.ChipPendenteBg
import com.example.taskio_app.ui.theme.ChipPendenteText
import com.example.taskio_app.ui.theme.ChipPrioridadeAltaBg
import com.example.taskio_app.ui.theme.ChipPrioridadeAltaText
import com.example.taskio_app.ui.theme.ChipPrioridadeBaixaBg
import com.example.taskio_app.ui.theme.ChipPrioridadeBaixaText
import com.example.taskio_app.ui.theme.ChipPrioridadeMediaBg
import com.example.taskio_app.ui.theme.ChipPrioridadeMediaText
import com.example.taskio_app.ui.theme.Outline
import java.time.ZoneId

private data class ChipStyle(
    val text: String,
    val backgroundColor: Color,
    val contentColor: Color
)

private fun priorityChipStyle(priority: Priority): ChipStyle {
    return when (priority) {
        Priority.HIGH -> ChipStyle(
            text = "Alta",
            backgroundColor = ChipPrioridadeAltaBg,
            contentColor = ChipPrioridadeAltaText
        )

        Priority.MEDIUM -> ChipStyle(
            text = "Média",
            backgroundColor = ChipPrioridadeMediaBg,
            contentColor = ChipPrioridadeMediaText
        )

        Priority.LOW -> ChipStyle(
            text = "Baixa",
            backgroundColor = ChipPrioridadeBaixaBg,
            contentColor = ChipPrioridadeBaixaText
        )
    }
}

private fun statusChipStyle(
    task: Task,
    currentTime: Long
): ChipStyle {
    return when (task.statusAt(currentTime, ZoneId.systemDefault())) {
        TaskStatus.COMPLETED -> ChipStyle(
            text = "Concluída",
            backgroundColor = ChipConcluidaBg,
            contentColor = ChipConcluidaText
        )

        TaskStatus.OVERDUE -> ChipStyle(
            text = "Atrasada",
            backgroundColor = ChipAtrasadaBg,
            contentColor = ChipAtrasadaText
        )

        TaskStatus.PENDING -> ChipStyle(
            text = "Pendente",
            backgroundColor = ChipPendenteBg,
            contentColor = ChipPendenteText
        )
    }
}

@Composable
fun TaskCard(
    task: Task,
    currentTime: Long = System.currentTimeMillis(),
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit,
    dueDateText: String
) {
    val isCompleted = task.isCompleted
    val priorityChip = priorityChipStyle(task.priority)
    val statusChip = statusChipStyle(task, currentTime)

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = Outline
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = priorityChip.backgroundColor.copy(
                alpha = 0.35f
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // CHECKBOX REDONDO

            IconButton(
                onClick = onToggleCompleted
            ) {
                Icon(
                    imageVector = if (isCompleted) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = if (isCompleted) {
                        "Tarefa concluída"
                    } else {
                        "Marcar como concluída"
                    }
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                // TÍTULO E PRIORIDADE

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )

                    TaskChip(
                        text = priorityChip.text,
                        backgroundColor = priorityChip.backgroundColor,
                        contentColor = priorityChip.contentColor
                    )
                }

                // DESCRIÇÃO E CATEGORIA

                if (
                    task.notes.isNotBlank() ||
                    task.category.isNotBlank()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (task.notes.isNotBlank()) {
                            Text(
                                text = "Descrição: ${task.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (task.category.isNotBlank()) {
                            Text(
                                text = "Categoria: ${task.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // DATA E ESTADO

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dueDateText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )

                    TaskChip(
                        text = statusChip.text,
                        backgroundColor = statusChip.backgroundColor,
                        contentColor = statusChip.contentColor
                    )
                }
            }
        }

        // AÇÕES

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 8.dp
                ),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onClick) {
                Text("Editar")
            }

            TextButton(onClick = onDelete) {
                Text(
                    "Eliminar",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskCardPreview() {
    TaskCard(
        task = Task(
            id = 1,
            title = "Study Jetpack Compose",
            notes = "Create the task card component",
            priority = Priority.HIGH,
            category = "Study",
            isCompleted = false
        ),
        onClick = {},
        onToggleCompleted = {},
        onDelete = {},
        dueDateText = "Sem prazo"
    )
}