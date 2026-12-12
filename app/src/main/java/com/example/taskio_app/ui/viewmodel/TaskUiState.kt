package com.example.taskio_app.ui.viewmodel

import com.example.taskio_app.data.model.Task

data class TaskUiState(

    val tasks: List<Task> = emptyList(),

    val isLoading: Boolean = true,

    val isSaving: Boolean = false,

    val loadError: String? = null,

    val operationError: String? = null,

    val currentTime: Long = System.currentTimeMillis()

)