package com.example.taskio_app.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.ui.components.TaskioBottomBar
import com.example.taskio_app.ui.statistics.StatisticsPlaceholder
import com.example.taskio_app.ui.tasks.TaskEditForm
import com.example.taskio_app.ui.tasks.TaskForm
import com.example.taskio_app.ui.tasks.TaskListScreen

@Composable
fun TaskioNavHost() {

    val navController = rememberNavController()

    var tasks by remember {
        mutableStateOf(emptyList<Task>())
    }

    var nextTaskId by remember {
        mutableIntStateOf(1)
    }

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route

    val showBottomBar =
        currentRoute == Screen.Tasks.route ||
                currentRoute == Screen.Statistics.route

    fun navigateToTasks(filter: String = "all") {

        navController.navigate(
            Screen.Tasks.createRoute(filter)
        ) {
            popUpTo(
                navController.graph.startDestinationId
            ) {
                inclusive = true
            }

            launchSingleTop = true
        }
    }

    Scaffold(
        bottomBar = {

            if (showBottomBar) {

                TaskioBottomBar(
                    currentRoute = currentRoute,

                    onTasksClick = {
                        navigateToTasks()
                    },

                    onStatisticsClick = {

                        navController.navigate(
                            Screen.Statistics.route
                        ) {
                            popUpTo(
                                navController.graph.startDestinationId
                            )

                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Tasks.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(
                route = Screen.Tasks.route,

                arguments = listOf(
                    navArgument("filter") {
                        type = NavType.StringType
                        defaultValue = "all"
                    }
                )
            ) { entry ->

                val filter =
                    entry.arguments?.getString("filter") ?: "all"

                val now = System.currentTimeMillis()

                val filteredTasks = when (filter) {

                    "pending" -> tasks.filter {
                        !it.isCompleted
                    }

                    "completed" -> tasks.filter {
                        it.isCompleted
                    }

                    "overdue" -> tasks.filter { task ->
                        !task.isCompleted &&
                                task.dueDate?.let { it < now } == true
                    }

                    else -> tasks
                }

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

                    if (filter != "all") {

                        TextButton(
                            onClick = {
                                navigateToTasks()
                            }
                        ) {
                            Text("Mostrar todas as tarefas")
                        }
                    }

                    TaskListScreen(

                        tasks = filteredTasks,
                        allTasks = tasks,

                        onCreateTask = {

                            navController.navigate(
                                Screen.CreateTask.route
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onEditTask = { taskId ->

                            navController.navigate(
                                Screen.EditTask.createRoute(taskId)
                            ) {
                                launchSingleTop = true
                            }
                        },

                        onDeleteTask = { taskId ->

                            tasks = tasks.filterNot {
                                it.id == taskId
                            }
                        },

                        onToggleCompletion = { taskId ->

                            tasks = tasks.map { task ->

                                if (task.id == taskId) {
                                    task.toggleCompletion()
                                } else {
                                    task
                                }
                            }
                        },

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            composable(
                route = Screen.CreateTask.route
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {

                    TextButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Text("Voltar")
                    }

                    Text(
                        text = "Nova tarefa",
                        style =
                            MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(16.dp)
                    )

                    TaskForm(
                        onTaskCreated = { task ->

                            tasks = tasks + task.copy(
                                id = nextTaskId
                            )

                            nextTaskId++

                            navController.popBackStack()
                        }
                    )
                }
            }

            composable(
                route = Screen.EditTask.route,

                arguments = listOf(
                    navArgument("taskId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val taskId =
                    entry.arguments?.getInt("taskId")

                val selectedTask = tasks.find {
                    it.id == taskId
                }

                if (selectedTask != null) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {

                        Text(
                            text = "Editar tarefa",
                            style =
                                MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(16.dp)
                        )

                        TaskEditForm(

                            task = selectedTask,

                            onTaskUpdated = { updatedTask ->

                                tasks = tasks.map { task ->

                                    if (task.id == selectedTask.id) {
                                        updatedTask
                                    } else {
                                        task
                                    }
                                }

                                navController.popBackStack()
                            },

                            onCancel = {
                                navController.popBackStack()
                            }
                        )
                    }

                } else {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text("Tarefa não encontrada.")

                        Button(
                            onClick = {
                                navigateToTasks()
                            }
                        ) {
                            Text("Voltar para tarefas")
                        }
                    }
                }
            }

            composable(
                route = Screen.Statistics.route
            ) {

                StatisticsPlaceholder(

                    tasks = tasks,

                    onViewOverdueTasks = {
                        navigateToTasks("overdue")
                    }
                )
            }
        }
    }
}