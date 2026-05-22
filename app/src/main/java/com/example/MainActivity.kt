package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.data.database.AppDatabase
import com.example.data.repository.ProfileRepository
import com.example.ui.screens.MainApp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AimViewModel
import com.example.ui.viewmodel.AimViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room DB & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ProfileRepository(database.profileDao())

        // Initialize ViewModel via factory
        val factory = AimViewModelFactory(application, repository)
        val viewModel: AimViewModel by viewModels { factory }

        setContent {
            MyApplicationTheme {
                MainApp(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
