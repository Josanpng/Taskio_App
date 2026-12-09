
package com.example.taskio_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.taskio_app.data.local.AppDatabase
import com.example.taskio_app.data.repository.TaskRepository
import com.example.taskio_app.navigation.TaskioNavHost
import com.example.taskio_app.ui.theme.Taskio_AppTheme
import com.example.taskio_app.ui.viewmodel.TaskViewModel
import com.example.taskio_app.ui.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val database = AppDatabase.getInstance(
            applicationContext
        )

        val repository = TaskRepository(
            database.taskDao()
        )

        val factory = TaskViewModelFactory(
            repository
        )

        val taskViewModel = ViewModelProvider(
            this,
            factory
        )[TaskViewModel::class.java]

        setContent {

            Taskio_AppTheme {

                TaskioNavHost(
                    viewModel = taskViewModel
                )
            }
        }
    }
}
