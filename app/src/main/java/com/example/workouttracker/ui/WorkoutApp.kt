package com.example.workouttracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.workouttracker.ui.navigation.AppNavHost
import com.example.workouttracker.ui.viewModel.WorkoutViewModel

@Composable
fun WorkoutApp(viewModel: WorkoutViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.refreshDay()
        onPauseOrDispose { }
    }

    val colors = if (state.darkTheme) {
        darkColorScheme(
            primary = Color(0xFFFF7900),
            onPrimary = Color.Black,
            background = Color.Black,
            surface = Color.Black
        )
    } else {
        lightColorScheme(
            primary = Color(0xFFB54700),
            onPrimary = Color.White,
            background = Color.White,
            surface = Color.White
        )
    }

    MaterialTheme(colorScheme = colors) {
        Scaffold { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

            if (state.isLoading) {
                Box(modifier = contentModifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                AppNavHost(
                    state = state,
                    viewModel = viewModel,
                    modifier = contentModifier
                )
            }
        }
    }
}