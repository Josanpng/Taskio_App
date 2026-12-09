
package com.example.taskio_app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskio_app.data.model.Task
import com.example.taskio_app.data.repository.TaskRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    companion object {
        private const val TAG = "TaskViewModel"
        private const val CLOCK_INTERVAL = 30_000L
    }

    private val _uiState = MutableStateFlow(TaskUiState())

    val uiState: StateFlow<TaskUiState> =
        _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {
        observeTasks()
        observeTime()
    }

    // Observação das tarefas persistidas

    private fun observeTasks() {

        observationJob?.cancel()

        _uiState.update {
            it.copy(
                isLoading = true,
                loadError = null
            )
        }

        observationJob = viewModelScope.launch {

            try {

                repository.getAllTasks().collect { tasks ->

                    _uiState.update {
                        it.copy(
                            tasks = tasks,
                            isLoading = false,
                            loadError = null
                        )
                    }
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Falha ao carregar tarefas",
                    exception
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError =
                            "Não foi possível carregar as tarefas."
                    )
                }
            }
        }
    }

    // Nova tentativa de leitura

    fun retryLoad() {
        observeTasks()
    }

    // Criação de tarefa

    fun createTask(
        task: Task,
        onSuccess: () -> Unit = {}
    ) {

        if (task.title.isBlank()) {

            _uiState.update {
                it.copy(
                    operationError =
                        "O título da tarefa é obrigatório."
                )
            }

            return
        }

        executeOperation(
            errorMessage =
                "Não foi possível criar a tarefa.",
            onSuccess = onSuccess
        ) {

            repository.addTask(
                task.copy(
                    id = 0,
                    title = task.title.trim()
                )
            )
        }
    }

    // Atualização de tarefa

    fun updateTask(
        task: Task,
        onSuccess: () -> Unit = {}
    ) {

        if (task.title.isBlank()) {

            _uiState.update {
                it.copy(
                    operationError =
                        "O título da tarefa é obrigatório."
                )
            }

            return
        }

        executeOperation(
            errorMessage =
                "Não foi possível atualizar a tarefa.",
            onSuccess = onSuccess
        ) {

            require(
                _uiState.value.tasks.any {
                    it.id == task.id
                }
            )

            repository.updateTask(
                task.copy(
                    title = task.title.trim()
                )
            )
        }
    }

    // Exclusão de tarefa

    fun deleteTask(taskId: Int) {

        executeOperation(
            errorMessage =
                "Não foi possível excluir a tarefa."
        ) {

            val task = _uiState.value.tasks
                .firstOrNull { it.id == taskId }
                ?: error("Tarefa não encontrada.")

            repository.deleteTask(task)
        }
    }

    // Conclusão ou reabertura de tarefa

    fun toggleTaskCompletion(taskId: Int) {

        executeOperation(
            errorMessage =
                "Não foi possível alterar o status da tarefa."
        ) {

            val task = _uiState.value.tasks
                .firstOrNull { it.id == taskId }
                ?: error("Tarefa não encontrada.")

            repository.updateTask(
                task.toggleCompletion()
            )
        }
    }

    // Gerenciamento centralizado das operações de escrita

    private fun executeOperation(
        errorMessage: String,
        onSuccess: () -> Unit = {},
        operation: suspend () -> Unit
    ) {

        val state = _uiState.value

        if (
            state.isSaving ||
            state.isLoading ||
            state.loadError != null
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isSaving = true,
                operationError = null
            )
        }

        viewModelScope.launch {

            var succeeded = false

            try {

                operation()

                succeeded = true

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    errorMessage,
                    exception
                )

                _uiState.update {
                    it.copy(
                        operationError = errorMessage
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isSaving = false)
                }
            }

            if (succeeded) {
                onSuccess()
            }
        }
    }

    // Limpeza dos erros de escrita

    fun clearError() {

        _uiState.update {
            it.copy(operationError = null)
        }
    }

    // Atualização da referência temporal

    fun refreshTime() {

        _uiState.update {
            it.copy(
                currentTime = System.currentTimeMillis()
            )
        }
    }

    private fun observeTime() {

        viewModelScope.launch {

            while (isActive) {

                refreshTime()

                delay(CLOCK_INTERVAL)
            }
        }
    }
}
