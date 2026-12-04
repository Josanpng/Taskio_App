package com.example.taskio_app.data.repository

import com.example.taskio_app.data.local.TaskDao
import com.example.taskio_app.data.local.toEntity
import com.example.taskio_app.data.local.toTask
import com.example.taskio_app.data.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository (private val taskDao: TaskDao) {

    suspend fun  addTask(task: Task){
        taskDao.insertTask(task.toEntity())
    }

    suspend fun updateTask(task: Task){
        taskDao.updateTask(task.toEntity())
    }

    suspend fun deleteTask(task: Task){
       taskDao.deleteTask(task.toEntity())
    }

    fun getAllTasks(): Flow<List<Task>> {
        return taskDao.listAllTasks().map { entities ->
            entities.map { it.toTask() }
        }
    }

    fun getDoneTasks(): Flow<List<Task>> {
        return taskDao.listDoneTasks().map { entities ->
            entities.map { it.toTask()}
        }
    }


}