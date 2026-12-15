package com.example.workouttracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.workouttracker.ui.screens.WorkoutDetailsScreen
import com.example.workouttracker.ui.screens.WorkoutHomeScreen
import com.example.workouttracker.ui.screens.WorkoutSettingsScreen
import com.example.workouttracker.ui.viewModel.WorkoutUiState
import com.example.workouttracker.ui.viewModel.WorkoutViewModel
import com.example.workouttracker.util.shareWorkoutAction
import kotlinx.serialization.Serializable

@Serializable
private object HomeRoute

@Serializable
private data class DetailsRoute(val actionId: String)

@Serializable
private object SettingsRoute

@Composable
fun AppNavHost(
    state: WorkoutUiState,
    viewModel: WorkoutViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier
    ) {
        composable<HomeRoute> {
            WorkoutHomeScreen(
                state = state,
                onAdd = viewModel::addAction,
                onOpenDetails = { id -> navController.navigate(DetailsRoute(id)) },
                onReset = viewModel::resetProgress,
                onOpenSettings = { navController.navigate(SettingsRoute) }
            )
        }

        composable<DetailsRoute> { entry ->
            val route = entry.toRoute<DetailsRoute>()
            val action = state.actions.find { it.id == route.actionId }

            WorkoutDetailsScreen(
                action = action,
                onShare = { shareWorkoutAction(context, it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable<SettingsRoute> {
            WorkoutSettingsScreen(
                state = state,
                onSave = { name, goal, darkTheme ->
                    viewModel.saveSettings(name, goal, darkTheme)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}