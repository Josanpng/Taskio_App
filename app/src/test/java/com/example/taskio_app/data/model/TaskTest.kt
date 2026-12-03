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
}