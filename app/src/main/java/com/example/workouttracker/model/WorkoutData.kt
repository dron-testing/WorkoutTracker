package com.example.workouttracker.model

const val DEFAULT_DAILY_GOAL = 30

data class WorkoutData(
    val userName: String = "",
    val dailyGoal: Int = DEFAULT_DAILY_GOAL,
    val darkTheme: Boolean = true,
    val progress: Int = 0
)