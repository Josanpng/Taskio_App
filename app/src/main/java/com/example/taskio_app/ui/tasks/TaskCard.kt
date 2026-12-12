package com.example.taskio_app.ui.tasks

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.ui.components.TaskChip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun TaskCard(
    task: Task,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    val isCompleted = task.isCompleted
    val formattedDate =
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).format(
            Date(task.createdAt)
        )
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onToggleCompleted
            ) {

                Icon(
                    imageVector =
                        if (isCompleted)
                            Icons.Default.CheckCircle
                        else
                            Icons.Default.RadioButtonUnchecked,

                    contentDescription = "Toggle task completion"
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleSmall

                    )
                    TaskChip(
                        text = task.priority.name,
                        backgroundColor = Color.Red,
                        contentColor = Color.White
                    )

                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {

                    Text(
                        text = "Created at $formattedDate",
                        style = MaterialTheme.typography.bodySmall
                    )

                    TaskChip(
                        text = task.priority.name,
                        backgroundColor = Color.Red,
                        contentColor = Color.White
                    )

                }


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
        onToggleCompleted = {}
    )
}
