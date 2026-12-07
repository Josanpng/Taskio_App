package com.example.taskio_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.taskio_app.navigation.TaskioNavHost
import com.example.taskio_app.ui.theme.Taskio_AppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            Taskio_AppTheme {

                TaskioNavHost()

            }
        }
    }
}