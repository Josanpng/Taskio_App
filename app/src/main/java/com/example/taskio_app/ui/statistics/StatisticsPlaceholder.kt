package com.example.taskio_app.ui.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

    val pending = tasks.count {
        !it.isCompleted
    }

    val now = currentTime

    val overdue = tasks.count { task ->
        !task.isCompleted &&
                task.dueDate?.let { it < now } == true
    }

    val progress = if (total > 0) {
        completed.toFloat() / total
    } else {
        0f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Estatísticas",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Total de tarefas: $total")

        Text("Concluídas: $completed")

        Text("Pendentes: $pending")

        Text("Atrasadas: $overdue")

        Text("Conclusão: ${(progress * 100).roundToInt()}%")

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onViewOverdueTasks,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver tarefas atrasadas")
        }
    }
}