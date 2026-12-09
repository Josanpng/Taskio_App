package com.example.taskio_app.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.taskio_app.data.model.Priority


@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val notes: String = "",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
    val category: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
