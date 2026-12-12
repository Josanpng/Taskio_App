
package com.example.taskio_app.data.local

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.taskio_app.data.model.PriorityCount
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

    @Query("""
        SELECT * FROM tasks
        WHERE isCompleted = 0
        AND (dueDate IS NULL OR dueDate >= :startOfToday)
    """)
    fun listPendingTasks(startOfToday: Long): Flow<List<TaskEntity>>

    @Query("""
        SELECT * FROM tasks
        WHERE isCompleted = 0
        AND dueDate IS NOT NULL
        AND dueDate < :startOfToday
    """)
    fun listOverdueTasks(startOfToday: Long): Flow<List<TaskEntity>>

    // Tarefas dentro de um intervalo de datas (calendário)
    @Query("""
        SELECT * FROM tasks
        WHERE dueDate IS NOT NULL
        AND dueDate >= :startDate
        AND dueDate < :endDateExclusive
        ORDER BY dueDate ASC
    """)
    fun listTasksBetweenDates(
        startDate: Long,
        endDateExclusive: Long
    ): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks")
    fun countAllTasks(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1")
    fun countDoneTasks(): Flow<Int>

    @Query("""
        SELECT priority, COUNT(*) AS total
        FROM tasks
        GROUP BY priority
    """)
    fun countByPriority(): Flow<List<PriorityCount>>
}