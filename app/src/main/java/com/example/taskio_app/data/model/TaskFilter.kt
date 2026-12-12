package com.example.taskio_app.data.model

enum class TaskFilter(
    val label: String
) {

    TODOS("Todas"),
    PENDENTES("Pendentes"),
    CONCLUIDAS("Concluídas"),
    ATRASADAS("Atrasadas")
}