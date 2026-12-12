package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taskio_app.data.model.TaskFilter

@Composable
fun FilterSection(
    selectedFilter: TaskFilter,
    onFilterSelected: (TaskFilter) -> Unit
){
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        items(TaskFilter.entries) { filter ->

            FilterChip(
                selected = selectedFilter == filter,

                onClick = {
                    onFilterSelected(filter)
                },

                label = {
                    Text(filter.label)
                },

                shape = CircleShape
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FilterSectionPreview() {

    FilterSection(
        selectedFilter = TaskFilter.TODOS,
        onFilterSelected = {}
    )
}