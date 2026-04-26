package com.workout.workout_trainer.data

import com.workout.workout_trainer.data.repository.ExerciseRepository
import com.workout.workout_trainer.data.repository.ProgramRepository
import com.workout.workout_trainer.data.repository.ProgramWeekRepository
import com.workout.workout_trainer.data.repository.SessionExerciseRepository
import com.workout.workout_trainer.data.repository.TemplateExerciseRepository
import com.workout.workout_trainer.data.repository.WorkoutSessionRepository
import com.workout.workout_trainer.data.repository.WorkoutTemplateRepository
import dev.convex.android.ConvexClient

/**
 * Container for all workout data repositories.
 * Provides a single access point for all data operations.
 */
class WorkoutRepositoryModule(convex: ConvexClient) {

    val programs: ProgramRepository = ProgramRepository(convex)
    val programWeeks: ProgramWeekRepository = ProgramWeekRepository(convex)
    val workoutTemplates: WorkoutTemplateRepository = WorkoutTemplateRepository(convex)
    val exercises: ExerciseRepository = ExerciseRepository(convex)
    val templateExercises: TemplateExerciseRepository = TemplateExerciseRepository(convex)
    val workoutSessions: WorkoutSessionRepository = WorkoutSessionRepository(convex)
    val sessionExercises: SessionExerciseRepository = SessionExerciseRepository(convex)
}