package com.example.taskio_app.data.model

data class Task(
    val id: Int = 0,
    val title: String,
    val notes: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
    val category: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {

    fun toggleCompletion(): Task {
        return copy(isCompleted = !isCompleted)
    }
} // Fecha a classe Task aqui

fun validateTaskTitle(title: String): String? {
    return if (title.trim().isEmpty()) {
        "O título é obrigatório."
    } else {
        null
    }
}