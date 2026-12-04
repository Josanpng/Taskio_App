package com.example.taskio_app.data.local

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT * FROM tasks")
    fun listAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 1")
    fun listDoneTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    fun listPendingTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    fun listOverdueTasks(): Flow<List<TaskEntity>>


}