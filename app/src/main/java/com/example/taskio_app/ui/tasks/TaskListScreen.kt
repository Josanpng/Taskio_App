package com.example.taskio_app.ui.tasks

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taskio_app.R
import com.example.taskio_app.data.model.Ordenacao
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.data.model.TaskFilter
import com.example.taskio_app.ui.components.OrdemBottomBar
import com.example.taskio_app.ui.components.OrdemTopBar
import com.example.taskio_app.ui.components.SummaryCard
import com.example.taskio_app.ui.components.Tela
import com.example.taskio_app.ui.theme.Terracota

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    tasks: List<Task>,
    allTasks: List<Task>,
    onCreateTask: () -> Unit,
    onEditTask: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onToggleCompletion: (Int) -> Unit,
    onGoToStatistics: () -> Unit
) {

    var filtro by remember {
        mutableStateOf(TaskFilter.TODOS)
    }



    var ordenacao by remember {
        mutableStateOf(Ordenacao.PRIORIDADE)
    }

    val pendentes =
        tasks.count {
            !it.isCompleted
        }

    val concluidas =
        tasks.count {
            it.isCompleted
        }

    val atrasadas = 0


    val listaFiltrada = remember(
        tasks,
        filtro,
        ordenacao
    ) {

        val filtradas = tasks.filter {

            when (filtro) {

                TaskFilter.TODOS ->
                    true

                TaskFilter.PENDENTES ->
                    !it.isCompleted

                TaskFilter.CONCLUIDAS ->
                    it.isCompleted

                TaskFilter.ATRASADAS ->
                    false
            }
        }

        when (ordenacao) {

            Ordenacao.PRIORIDADE ->
                filtradas.sortedBy {
                    it.priority.ordinal
                }

            Ordenacao.PRAZO ->
                filtradas.sortedBy {
                    it.dueDate ?: Long.MAX_VALUE
                }
        }
    }

    Scaffold(

        topBar = {

            OrdemTopBar(

                orderLabel = ordenacao.label,

                onOrderClick = {

                    ordenacao =
                        if (ordenacao == Ordenacao.PRIORIDADE)
                            Ordenacao.PRAZO
                        else
                            Ordenacao.PRIORIDADE
                },

                logo = {

                    Image(
                        painter = painterResource(
                            id = R.drawable.ordem_cone_do_app
                        ),
                        contentDescription = "Logo Ordem",
                        modifier = Modifier.size(40.dp)
                    )
                }
            )
        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = {
                    onCreateTask()
                },

                shape = CircleShape,

                containerColor = Terracota,

                contentColor = Color.White

            ) {

                Icon(
                    Icons.Default.Add,
                    contentDescription = "Nova tarefa"
                )
            }
        },

        bottomBar = {

            OrdemBottomBar(

                abaAtiva = Tela.LISTA,

                onLista = {},

                onEstatisticas = onGoToStatistics
            )
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            SummaryCard(

                pendentes = pendentes,

                concluidas = concluidas,

                atrasadas = atrasadas
            )

            FilterSection(
                selectedFilter = filtro,
                onFilterSelected = {
                    filtro = it
                }
            )

            LazyColumn(

                verticalArrangement =
                    Arrangement.spacedBy(8.dp),

                contentPadding =
                    PaddingValues(bottom = 80.dp)

            ) {

                items(listaFiltrada) { task ->

                    TaskCard(

                        task = task,

                        onClick = {
                            onEditTask(task.id)
                        },

                        onToggleCompleted = {
                            onToggleCompletion(task.id)
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskListScreenPreview() {

    val fakeTasks = listOf(
        Task(
            id = 1,
            title = "Lista de Cálculo II",
            priority = Priority.HIGH,
            category = "Faculdade",
            isCompleted = false
        ),
        Task(
            id = 2,
            title = "Estudar Compose",
            priority = Priority.MEDIUM,
            category = "Android",
            isCompleted = true
        )
    )

    TaskListScreen(
        tasks = fakeTasks,
        allTasks = fakeTasks,
        onCreateTask = {},
        onEditTask = {},
        onDeleteTask = {},
        onToggleCompletion = {},
        onGoToStatistics = {}
    )
}