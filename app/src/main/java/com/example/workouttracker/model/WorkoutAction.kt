package com.example.workouttracker.model

data class WorkoutAction(
    val id: String,
    val title: String,
    val repetitions: Int,
    val description: String
)

val workoutActions = listOf(
    WorkoutAction(
        id = "pull_ups",
        title = "Подтягивания",
        repetitions = 3,
        description = "Упражнение на перекладине для мышц спины и рук."
    ),
    WorkoutAction(
        id = "push_ups",
        title = "Отжимания",
        repetitions = 10,
        description = "Упражнение для мышц груди, плеч и рук."
    ),
    WorkoutAction(
        id = "squats",
        title = "Приседания",
        repetitions = 15,
        description = "Упражнение для мышц ног и ягодиц."
    ),
    WorkoutAction(
        id = "crunches",
        title = "Скручивания",
        repetitions = 10,
        description = "Упражнение для мышц живота."
    )
)