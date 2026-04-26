package com.workout.workout_trainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.workout.workout_trainer.data.WorkoutRepositoryModule
import com.workout.workout_trainer.ui.explore.ProgramExplorerViewModel
import com.workout.workout_trainer.ui.history.HistoryViewModel

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<WorkoutViewModel>()
    private val exploreViewModel by lazy {
        val app = application as WorkoutTrainerApplication
        val module = WorkoutRepositoryModule(app.convex)
        ProgramExplorerViewModel(
            programRepo = module.programs,
            weekRepo = module.programWeeks,
            templateRepo = module.workoutTemplates,
            exerciseRepo = module.templateExercises
        )
    }
    private val historyViewModel by lazy {
        val app = application as WorkoutTrainerApplication
        val module = WorkoutRepositoryModule(app.convex)
        HistoryViewModel(sessionRepo = module.workoutSessions)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkoutTrainerApp(
                workoutViewModel = viewModel,
                exploreViewModel = exploreViewModel,
                historyViewModel = historyViewModel
            )
        }
    }
}
