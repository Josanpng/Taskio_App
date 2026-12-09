
package com.example.taskio_app.navigation

sealed class Screen(val route: String) {

    data object Tasks : Screen("tasks?filter={filter}") {

        const val BASE_ROUTE = "tasks"

        fun createRoute(filter: String = "all"): String {
            return "$BASE_ROUTE?filter=$filter"
        }
    }

    data object Calendar : Screen("calendar")

    data object Statistics : Screen("statistics")

    data object CreateTask : Screen("task/create")

    data object EditTask : Screen("task/edit/{taskId}") {

        fun createRoute(taskId: Int): String {
            return "task/edit/$taskId"
        }
    }
}
