
package com.example.taskio_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.example.taskio_app.data.local.AppDatabase
import com.example.taskio_app.data.repository.TaskRepository
import com.example.taskio_app.navigation.TaskioNavHost
import com.example.taskio_app.ui.SplashScreen
import com.example.taskio_app.ui.theme.Taskio_AppTheme
import com.example.taskio_app.ui.viewmodel.TaskViewModel
import com.example.taskio_app.ui.viewmodel.TaskViewModelFactory
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.taskio_app.ui.statistics.StatisticsDetailScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = TaskRepository(database.taskDao())
        val factory = TaskViewModelFactory(repository)

        val taskViewModel = ViewModelProvider(
            this,
            factory
        )[TaskViewModel::class.java]

        setContent {
            Taskio_AppTheme(dynamicColor = false) {

                var showSplash by remember {
                    mutableStateOf(true)
                }

                if (showSplash) {
                    SplashScreen(
                        onFinished = {
                            showSplash = false
                        }
                    )
                } else {
                    TaskioNavHost(
                        viewModel = taskViewModel
                    )
                }
            }
        }
    }
}
