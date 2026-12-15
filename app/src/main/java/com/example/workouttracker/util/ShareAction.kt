package com.example.workouttracker.util

import android.content.Context
import android.content.Intent
import com.example.workouttracker.model.WorkoutAction

fun shareWorkoutAction(context: Context, action: WorkoutAction) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(
            Intent.EXTRA_TEXT,
            "${action.title} — ${action.repetitions} повт. ${action.description}"
        )
    }

    context.startActivity(Intent.createChooser(intent, "Поделиться упражнением"))
}