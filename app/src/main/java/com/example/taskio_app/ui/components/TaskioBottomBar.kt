
package com.example.taskio_app.ui.components

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.taskio_app.navigation.Screen

@Composable
fun TaskioBottomBar(
    currentRoute: String?,
    onTasksClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onStatisticsClick: () -> Unit
) {
    NavigationBar {

        NavigationBarItem(
            selected = currentRoute == Screen.Tasks.route,
            onClick = onTasksClick,
            icon = {
                Text("✓")
            },
            label = {
                Text("Tarefas")
            }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Calendar.route,
            onClick = onCalendarClick,
            icon = {
                Text("▦")
            },
            label = {
                Text("Calendário")
            }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Statistics.route,
            onClick = onStatisticsClick,
            icon = {
                Text("▥")
            },
            label = {
                Text("Estatísticas")
            }
        )
    }
}
