package com.example.taskio_app.data.local

import com.example.taskio_app.data.model.Task

fun TaskEntity.toTask(): Task {
    return Task(
        id = id,
        title = title,
        notes = notes,
        priority = priority,
        dueDate = dueDate,
        category = category,
        isCompleted = isCompleted,
        createdAt = createdAt,

        )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        notes = notes,
        priority = priority,
        dueDate = dueDate,
        category = category,
        isCompleted = isCompleted,
        createdAt = createdAt,
    )
}