package com.example.workouttracker.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.workouttracker.data.WorkoutRepository
import com.example.workouttracker.model.DEFAULT_DAILY_GOAL
import com.example.workouttracker.model.WorkoutAction
import com.example.workouttracker.model.workoutActions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkoutUiState(
    val userName: String = "",
    val dailyGoal: Int = DEFAULT_DAILY_GOAL,
    val darkTheme: Boolean = true,
    val progress: Int = 0,
    val actions: List<WorkoutAction> = workoutActions,
    val isLoading: Boolean = true
) {
    val progressFraction: Float
        get() = (progress.toFloat() / dailyGoal).coerceIn(0f, 1f)
}

class WorkoutViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    val uiState: StateFlow<WorkoutUiState> = repository.workoutData
        .map { data ->
            WorkoutUiState(
                userName = data.userName,
                dailyGoal = data.dailyGoal,
                darkTheme = data.darkTheme,
                progress = data.progress,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorkoutUiState()
        )

    init {
        refreshDay()
    }

    fun addAction(actionId: String) {
        val action = workoutActions.find { it.id == actionId } ?: return

        viewModelScope.launch {
            repository.addRepetitions(action.repetitions)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
        }
    }

    fun refreshDay() {
        viewModelScope.launch {
            repository.refreshDay()
        }
    }

    fun saveSettings(userName: String, dailyGoal: Int, darkTheme: Boolean) {
        if (dailyGoal <= 0) return

        viewModelScope.launch {
            repository.saveSettings(userName, dailyGoal, darkTheme)
        }
    }

    companion object {
        fun factory(repository: WorkoutRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    WorkoutViewModel(repository)
                }
            }
    }
}