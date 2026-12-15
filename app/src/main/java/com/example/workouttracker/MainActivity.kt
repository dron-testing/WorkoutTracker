package com.example.workouttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.workouttracker.data.WorkoutRepository
import com.example.workouttracker.ui.WorkoutApp
import com.example.workouttracker.ui.viewModel.WorkoutViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = WorkoutRepository(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            WorkoutViewModel.factory(repository)
        )[WorkoutViewModel::class.java]

        setContent {
            WorkoutApp(viewModel)
        }
    }
}