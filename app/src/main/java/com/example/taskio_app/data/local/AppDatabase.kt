package com.example.taskio_app.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [TaskEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

}