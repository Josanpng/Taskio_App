
package com.example.taskio_app.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.taskio_app.ui.calendar.CalendarScreen
import com.example.taskio_app.ui.components.TaskioBottomBar
import com.example.taskio_app.ui.statistics.StatisticsPlaceholder
import com.example.taskio_app.ui.statistics.StatisticsDetailScreen
import com.example.taskio_app.ui.tasks.TaskEditForm
import com.example.taskio_app.ui.tasks.TaskForm
import com.example.taskio_app.ui.tasks.TaskListScreen
import com.example.taskio_app.ui.viewmodel.TaskUiState
import com.example.taskio_app.ui.viewmodel.TaskViewModel
import com.example.taskio_app.data.model.TaskStatus
import com.example.taskio_app.data.model.statusAt

@Composable
fun TaskioNavHost(
    viewModel: TaskViewModel
) {

    val navController = rememberNavController()

    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route

    val showBottomBar =
        currentRoute == Screen.Tasks.route ||
                currentRoute == Screen.Calendar.route ||
                currentRoute == Screen.Statistics.route

    // Bloqueia o retorno durante uma gravação

    BackHandler(
        enabled = uiState.isSaving
    ) {
        // Aguarda a conclusão da operação.
    }

    // Exibição dos erros de persistência

    LaunchedEffect(uiState.operationError) {

        val message = uiState.operationError

        if (message != null) {

            snackbarHostState.showSnackbar(message)

            viewModel.clearError()
        }
    }

    // Atualização temporal durante a navegação

    LaunchedEffect(backStackEntry) {
        viewModel.refreshTime()
    }

    fun navigateToTasks(filter: String = "all") {

        if (viewModel.uiState.value.isSaving) {
            return
        }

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

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        bottomBar = {

            if (showBottomBar) {

                TaskioBottomBar(

                    currentRoute = currentRoute,

                    onTasksClick = {
                        navigateToTasks()
                    },

                    onCalendarClick = {

                        if (!viewModel.uiState.value.isSaving) {

                            navController.navigate(
                                Screen.Calendar.route
                            ) {

                                popUpTo(
                                    navController.graph.startDestinationId
                                )

                                launchSingleTop = true
                            }
                        }
                    },

                    onStatisticsClick = {

                        if (!viewModel.uiState.value.isSaving) {

                            navController.navigate(
                                Screen.Statistics.route
                            ) {

                                popUpTo(
                                    navController.graph.startDestinationId
                                )

                                launchSingleTop = true
                            }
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

            // ========================================
            // LISTAGEM DE TAREFAS
            // ========================================

            composable(

                route = Screen.Tasks.route,

                arguments = listOf(

                    navArgument("filter") {

                        type = NavType.StringType

                        defaultValue = "all"
                    }
                )

            ) { entry ->

                val state = uiState

                TaskDataContent(
                    state = state,
                    onRetry = viewModel::retryLoad
                ) {

                    val tasks = state.tasks

                    val filter =
                        entry.arguments?.getString("filter")
                            ?: "all"

                    val now = state.currentTime

                    val filteredTasks = when (filter) {

                        "pending" -> tasks.filter {
                            it.statusAt(now) == TaskStatus.PENDING
                        }

                        "completed" -> tasks.filter {
                            it.statusAt(now) == TaskStatus.COMPLETED
                        }

                        "overdue" -> tasks.filter {
                            it.statusAt(now) == TaskStatus.OVERDUE
                        }

                        else -> tasks
                    }

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        if (state.isSaving) {

                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (filter != "all") {

                            TextButton(

                                enabled = !state.isSaving,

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

			    currentTime = state.currentTime,

                            onCreateTask = {

                                if (!viewModel.uiState.value.isSaving) {

                                    viewModel.clearError()

                                    navController.navigate(
                                        Screen.CreateTask.route
                                    ) {
                                        launchSingleTop = true
                                    }
                                }
                            },

                            onEditTask = { taskId ->

                                if (!viewModel.uiState.value.isSaving) {

                                    viewModel.clearError()

                                    navController.navigate(
                                        Screen.EditTask.createRoute(
                                            taskId
                                        )
                                    ) {
                                        launchSingleTop = true
                                    }
                                }
                            },

                            onDeleteTask = { taskId ->

                                viewModel.deleteTask(taskId)
                            },

                            onToggleCompletion = { taskId ->

                                viewModel.toggleTaskCompletion(
                                    taskId
                                )
                            },

                            onGoToStatistics = {
                                navController.navigate(
                                    Screen.Statistics.route
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ========================================
            // CRIAÇÃO DE TAREFAS
            // ========================================

            composable(
                route = Screen.CreateTask.route
            ) { entry ->

                val state = uiState

                TaskDataContent(
                    state = state,
                    onRetry = viewModel::retryLoad
                ) {

                    Column(

                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(
                                rememberScrollState()
                            )

                    ) {

                        TextButton(

                            enabled = !state.isSaving,

                            onClick = {

                                if (!viewModel.uiState.value.isSaving) {

                                    viewModel.clearError()

                                    navController.popBackStack()
                                }
                            }

                        ) {
                            Text("Voltar")
                        }

                        Text(

                            text = "Nova tarefa",

                            style = MaterialTheme
                                .typography
                                .headlineMedium,

                            modifier = Modifier.padding(16.dp)
                        )

                        if (state.isSaving) {

                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        TaskForm(

                            isSaving = state.isSaving,

                            onTaskCreated = { task ->

                                viewModel.createTask(task) {

                                    if (
                                        navController
                                            .currentBackStackEntry
                                        == entry &&
                                        entry.lifecycle.currentState
                                            .isAtLeast(
                                                Lifecycle.State.RESUMED
                                            )
                                    ) {

                                        navController.popBackStack()
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // ========================================
            // EDIÇÃO DE TAREFAS
            // ========================================

            composable(

                route = Screen.EditTask.route,

                arguments = listOf(

                    navArgument("taskId") {

                        type = NavType.IntType
                    }
                )

            ) { entry ->

                val state = uiState

                TaskDataContent(
                    state = state,
                    onRetry = viewModel::retryLoad
                ) {

                    val taskId =
                        entry.arguments?.getInt("taskId")

                    val selectedTask =
                        state.tasks.find {
                            it.id == taskId
                        }

                    if (selectedTask != null) {

                        Column(

                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(
                                    rememberScrollState()
                                )

                        ) {

                            Text(

                                text = "Editar tarefa",

                                style = MaterialTheme
                                    .typography
                                    .headlineMedium,

                                modifier = Modifier.padding(16.dp)
                            )

                            if (state.isSaving) {

                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            TaskEditForm(

                                task = selectedTask,

                                isSaving = state.isSaving,

                                onTaskUpdated = { updatedTask ->

                                    viewModel.updateTask(
                                        updatedTask
                                    ) {

                                        if (
                                            navController
                                                .currentBackStackEntry
                                            == entry &&
                                            entry.lifecycle.currentState
                                                .isAtLeast(
                                                    Lifecycle.State.RESUMED
                                                )
                                        ) {

                                            navController.popBackStack()
                                        }
                                    }
                                },

                                onCancel = {

                                    if (!viewModel.uiState.value.isSaving) {

                                        viewModel.clearError()

                                        navController.popBackStack()
                                    }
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
            }

            // ========================================
            // CALENDÁRIO
            // ========================================

            composable(
                route = Screen.Calendar.route
            ) {

                val state = uiState

                TaskDataContent(
                    state = state,
                    onRetry = viewModel::retryLoad
                ) {

                    CalendarScreen(

                        tasks = state.tasks,

                        currentTime = state.currentTime,

                        onEditTask = { taskId ->

                            if (!viewModel.uiState.value.isSaving) {

                                viewModel.clearError()

                                navController.navigate(
                                    Screen.EditTask.createRoute(taskId)
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        },

                        onToggleCompletion = { taskId ->

                            if (!viewModel.uiState.value.isSaving) {

                                viewModel.toggleTaskCompletion(taskId)
                            }
                        }
                    )
                }
            }

            // ========================================
            // DETALHES DAS ESTATÍSTICAS
            // ========================================

            composable(
                route = "statistics/detail/{type}",
                arguments = listOf(
                    navArgument("type") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->

                val state = uiState

                val type =
                    entry.arguments?.getString("type") ?: "all"

                TaskDataContent(
                    state = state,
                    onRetry = viewModel::retryLoad
                ) {

                    StatisticsDetailScreen(

                        type = type,

                        tasks = state.tasks,

                        currentTime = state.currentTime,

                        isSaving = state.isSaving,

                        onBack = {

                            if (!viewModel.uiState.value.isSaving) {
                                navController.popBackStack()
                            }
                        },

                        onEditTask = { taskId ->

                            if (!viewModel.uiState.value.isSaving) {

                                viewModel.clearError()

                                navController.navigate(
                                    Screen.EditTask.createRoute(taskId)
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        },

                        onDeleteTask = { taskId ->

                            viewModel.deleteTask(taskId)
                        },

                        onToggleCompletion = { taskId ->

                            viewModel.toggleTaskCompletion(taskId)
                        }
                    )
                }
            }

            // ========================================
            // ESTATÍSTICAS
            // ========================================

            composable(
                route = Screen.Statistics.route
            ) {

                val state = uiState

                TaskDataContent(
                    state = state,
                    onRetry = viewModel::retryLoad
                ) {

                    StatisticsPlaceholder(

                        tasks = state.tasks,

                        currentTime = state.currentTime,

                        // TOTAL
                        onViewAllTasks = {
                            navController.navigate(
                                "statistics/detail/all"
                            )
                        },

                        // PENDENTES
                        onViewPendingTasks = {
                            navController.navigate(
                                "statistics/detail/pending"
                            )
                        },

                        // ATRASADAS
                        onViewOverdueTasks = {
                            navController.navigate(
                                "statistics/detail/overdue"
                            )
                        },

                        // CONCLUÍDAS
                        onViewCompletedTasks = {
                            navController.navigate(
                                "statistics/detail/completed"
                            )
                        }
                    )
                }
            }
        }
    }
}

// ========================================
// ESTADOS DE CARREGAMENTO E ERRO
// ========================================

@Composable
private fun TaskDataContent(

    state: TaskUiState,

    onRetry: () -> Unit,

    content: @Composable () -> Unit

) {

    when {

        state.isLoading -> {

            Box(

                modifier = Modifier.fillMaxSize(),

                contentAlignment = Alignment.Center

            ) {

                Column(

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    CircularProgressIndicator()

                    Text("Carregando tarefas...")
                }
            }
        }

        state.loadError != null -> {

            Column(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center

            ) {

                Text(

                    text = state.loadError,

                    color = MaterialTheme.colorScheme.error
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Button(
                    onClick = onRetry
                ) {
                    Text("Tentar novamente")
                }
            }
        }

        else -> content()
    }
}
