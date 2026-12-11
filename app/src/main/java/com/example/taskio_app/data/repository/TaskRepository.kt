package com.example.taskio_app.data.repository

import com.example.taskio_app.data.local.TaskDao
import com.example.taskio_app.data.local.toEntity
import com.example.taskio_app.data.local.toTask
import com.example.taskio_app.data.model.Priority
import com.example.taskio_app.data.model.PriorityCount
import com.example.taskio_app.data.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Calendar
import kotlin.math.roundToInt

class TaskRepository(private val taskDao: TaskDao) {

    suspend fun addTask(task: Task) {
        taskDao.insertTask(task.toEntity())
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task.toEntity())
    }

    fun getAllTasks(): Flow<List<Task>> {
        return taskDao.listAllTasks().map { entities ->
            entities.map { it.toTask() }
        }
    }

    fun getDoneTasks(): Flow<List<Task>> {
        return taskDao.listDoneTasks().map { entities ->
            entities.map { it.toTask() }
        }
    }

    fun getPendingTasks(): Flow<List<Task>> {
        return taskDao.listPendingTasks(startOfToday()).map { entities ->
            entities.map { it.toTask() }
        }
    }

    fun getOverdueTasks(): Flow<List<Task>> {
        return taskDao.listOverdueTasks(startOfToday()).map { entities ->
            entities.map { it.toTask() }

        }
    }

    fun getCompletionPercent(): Flow<Int> {
        return combine(taskDao.countDoneTasks(), taskDao.countAllTasks()) { done, total ->
            if (total == 0) 0 else (done * 100.0 / total).roundToInt()
        }
    }

    fun getCountByPriority(): Flow<List<PriorityCount>> {
        return taskDao.countByPriority().map { counts ->
            Priority.entries.map { priority ->
                val line = counts.find { it.priority == priority }
                if (line != null) {
                    line
                } else {
                    PriorityCount(priority, 0)
                }

            }
        }
    }

    private fun startOfToday(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

}