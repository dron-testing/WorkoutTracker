package com.example.workouttracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.workouttracker.model.WorkoutAction
import com.example.workouttracker.ui.viewModel.WorkoutUiState

@Composable
fun WorkoutHomeScreen(
    state: WorkoutUiState,
    onAdd: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onReset: () -> Unit,
    onOpenSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Трекер тренировок", style = MaterialTheme.typography.headlineMedium)
        }

        if (state.userName.isNotBlank()) {
            item { Text("Привет, ${state.userName}!") }
        }

        item {
            Text(
                text = "${state.progress} из ${state.dailyGoal} повторений сегодня",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            LinearProgressIndicator(
                progress = { state.progressFraction },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onReset, enabled = state.progress > 0) {
                    Text("Сбросить")
                }
                OutlinedButton(onClick = onOpenSettings) {
                    Text("Настройки")
                }
            }
        }

        item {
            Text("Быстрые действия", style = MaterialTheme.typography.titleLarge)
        }

        items(state.actions, key = { it.id }) { action ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenDetails(action.id) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(action.title, style = MaterialTheme.typography.titleMedium)
                        Text("Подробнее", style = MaterialTheme.typography.bodySmall)
                    }

                    Button(onClick = { onAdd(action.id) }) {
                        Text("+${action.repetitions}")
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutDetailsScreen(
    action: WorkoutAction?,
    onShare: (WorkoutAction) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = onBack) { Text("Назад") }

        if (action == null) {
            Text("Упражнение не найдено")
        } else {
            Text(action.title, style = MaterialTheme.typography.headlineMedium)
            Text(action.description)
            Text("Быстрое добавление: +${action.repetitions} повт.")
            Button(onClick = { onShare(action) }) {
                Text("Поделиться")
            }
        }
    }
}

@Composable
fun WorkoutSettingsScreen(
    state: WorkoutUiState,
    onSave: (String, Int, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(state.userName) }
    var goalText by rememberSaveable { mutableStateOf(state.dailyGoal.toString()) }
    var darkTheme by rememberSaveable { mutableStateOf(state.darkTheme) }
    val goal = goalText.toIntOrNull()?.takeIf { it > 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(onClick = onBack) { Text("Назад") }
        Text("Настройки", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Имя") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = goalText,
            onValueChange = { goalText = it },
            label = { Text("Дневная цель в повторениях") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = goal == null,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Тёмная тема")
            Switch(checked = darkTheme, onCheckedChange = { darkTheme = it })
        }

        Button(
            enabled = goal != null,
            onClick = { goal?.let { onSave(name, it, darkTheme) } }
        ) {
            Text("Сохранить")
        }
    }
}