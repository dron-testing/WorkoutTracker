package com.example.workouttracker.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.workouttracker.model.DEFAULT_DAILY_GOAL
import com.example.workouttracker.model.WorkoutData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.workoutDataStore by preferencesDataStore(
    name = "workout_tracker"
)

class WorkoutRepository(context: Context) {

    private val dataStore = context.applicationContext.workoutDataStore

    private object Keys {
        val userName = stringPreferencesKey("user_name")
        val dailyGoal = intPreferencesKey("daily_goal")
        val darkTheme = booleanPreferencesKey("dark_theme")
        val progress = intPreferencesKey("progress")
        val progressDate = stringPreferencesKey("progress_date")
    }

    val workoutData: Flow<WorkoutData> = dataStore.data.map { preferences ->
        val today = LocalDate.now().toString()

        WorkoutData(
            userName = preferences[Keys.userName].orEmpty(),
            dailyGoal = preferences[Keys.dailyGoal] ?: DEFAULT_DAILY_GOAL,
            darkTheme = preferences[Keys.darkTheme] ?: true,
            progress = if (preferences[Keys.progressDate] == today) {
                preferences[Keys.progress] ?: 0
            } else {
                0
            }
        )
    }

    suspend fun addRepetitions(repetitions: Int) {
        require(repetitions > 0)

        dataStore.edit { preferences ->
            val today = LocalDate.now().toString()
            val currentProgress = if (preferences[Keys.progressDate] == today) {
                preferences[Keys.progress] ?: 0
            } else {
                0
            }

            preferences[Keys.progress] = currentProgress + repetitions
            preferences[Keys.progressDate] = today
        }
    }

    suspend fun resetProgress() {
        dataStore.edit { preferences ->
            preferences[Keys.progress] = 0
            preferences[Keys.progressDate] = LocalDate.now().toString()
        }
    }

    suspend fun refreshDay() {
        dataStore.edit { preferences ->
            val today = LocalDate.now().toString()
            if (preferences[Keys.progressDate] != today) {
                preferences[Keys.progress] = 0
                preferences[Keys.progressDate] = today
            }
        }
    }

    suspend fun saveSettings(userName: String, dailyGoal: Int, darkTheme: Boolean) {
        require(dailyGoal > 0)

        dataStore.edit { preferences ->
            preferences[Keys.userName] = userName.trim()
            preferences[Keys.dailyGoal] = dailyGoal
            preferences[Keys.darkTheme] = darkTheme
        }
    }
}