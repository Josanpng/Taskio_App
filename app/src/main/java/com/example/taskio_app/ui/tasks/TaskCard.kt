package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontVariation.weight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.ui.components.TaskChip


@Composable
fun TaskCard(
    task: Task,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) { }
    }
    val isCompleted = task.isCompleted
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
        modifier = with(Modifier) { weight(1) } as Modifier
    ) {

    }

    Text(
        text = task.title,
        style = MaterialTheme.typography.titleMedium
    )

    Text(
        text = "Created at ${task.createdAt}",
        style = MaterialTheme.typography.bodySmall
    )

    TaskChip(
        text = task.priority.name,
        backgroundColor = Color.Red,
        contentColor = Color.White
    )

    Text(
        text = task.title,
        textDecoration =
            if (isCompleted)
                TextDecoration.LineThrough
            else
                TextDecoration.None
    )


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
