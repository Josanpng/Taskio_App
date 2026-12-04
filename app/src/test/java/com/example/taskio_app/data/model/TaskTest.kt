package com.example.taskio_app.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TaskTest {

    @Test
    fun newTask_hasMediumPriorityByDefault() {
        val task = Task(
            title = "Estudar Kotlin"
        )

        assertEquals(Priority.MEDIUM, task.priority)
    }

    @Test
    fun newTask_hasCorrectTitle() {
        val task = Task(title = "Estudar Kotlin")

        assertEquals("Estudar Kotlin", task.title)
    }

    @Test
    fun newTask_isNotCompletedByDefault() {
        val task = Task(title = "Estudar Kotlin")

        assertEquals(false, task.isCompleted)
    }

    @Test
    fun newTask_canHaveHighPriority() {
        val task = Task(
            title = "Finalizar Taskio",
            priority = Priority.HIGH
        )

        assertEquals(Priority.HIGH, task.priority)
    }

    @Test
    fun newTask_canHaveLowPriority() {
        val task = Task(
            title = "Comprar pão",
            priority = Priority.LOW
        )

        assertEquals(Priority.LOW, task.priority)
    }

    @Test
    fun newTask_hasEmptyNotesByDefault() {
        val task = Task(title = "Estudar Kotlin")

        assertEquals("", task.notes)
    }

    @Test
    fun newTask_hasEmptyCategoryByDefault() {
        val task = Task(title = "Estudar Kotlin")

        assertEquals("", task.category)
    }

    @Test
    fun task_canBeMarkedAsCompleted() {
        val task = Task(title = "Estudar Kotlin")

        val completedTask = task.copy(
            isCompleted = true
        )

        assertEquals(true, completedTask.isCompleted)
        assertEquals(false, task.isCompleted)
    }

    @Test
    fun task_canBeReopened() {
        val task = Task(
            title = "Estudar Kotlin",
            isCompleted = true
        )

        val reopenedTask = task.copy(
            isCompleted = false
        )

        assertEquals(false, reopenedTask.isCompleted)
        assertEquals(true, task.isCompleted)
    }

    @Test
    fun toggleCompletion_marksTaskAsCompleted() {
        val task = Task(title = "Estudar Kotlin")

        val updatedTask = task.toggleCompletion()

        assertEquals(true, updatedTask.isCompleted)
        assertEquals(false, task.isCompleted)
    }

    @Test
    fun toggleCompletion_reopensCompletedTask() {
        val task = Task(
            title = "Estudar Kotlin",
            isCompleted = true
        )

        val updatedTask = task.toggleCompletion()

        assertEquals(false, updatedTask.isCompleted)
        assertEquals(true, task.isCompleted)
    }

}