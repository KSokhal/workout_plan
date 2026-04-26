package com.workout.workout_trainer.data.repository

import com.workout.workout_trainer.data.model.TemplateExercise
import com.workout.workout_trainer.data.model.CreateTemplateExerciseRequest
import com.workout.workout_trainer.data.model.UpdateTemplateExerciseRequest
import dev.convex.android.ConvexClient
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing TemplateExercises in Convex.
 */
class TemplateExerciseRepository(private val convex: ConvexClient) {

    /**
     * Subscribe to all template exercises for a specific workout template.
     * Returns them ordered by their order field.
     */
    fun subscribeToTemplateExercises(templateId: String): Flow<Result<List<TemplateExercise>>> {
        return convex.subscribe(
            "templateExercises:listByTemplate",
            args = mapOf("workoutTemplateId" to templateId)
        )
    }

    /**
     * Subscribe to template exercises with full exercise details.
     */
    fun subscribeToFullTemplateExercises(templateId: String): Flow<Result<List<Map<String, Any>>>> {
        return convex.subscribe(
            "templateExercises:listFullByTemplate",
            args = mapOf("workoutTemplateId" to templateId)
        )
    }

    /**
     * Subscribe to a specific template exercise by ID.
     */
    fun subscribeToTemplateExercise(templateExerciseId: String): Flow<Result<TemplateExercise?>> {
        return convex.subscribe(
            "templateExercises:get",
            args = mapOf("id" to templateExerciseId)
        )
    }

    /**
     * Create a new template exercise.
     */
    suspend fun createTemplateExercise(request: CreateTemplateExerciseRequest): String {
        return convex.mutation<String>("templateExercises:create", args = mapOf(
            "workout_template_id" to request.workoutTemplateId,
            "exercise_id" to request.exerciseId,
            "group_id" to request.groupId,
            "min_weight" to request.minWeight,
            "max_weight" to request.maxWeight,
            "min_reps" to request.minReps,
            "max_reps" to request.maxReps,
            "sets" to request.sets,
            "duration" to request.duration,
            "distance" to request.distance,
            "order" to request.order,
            "notes" to request.notes
        ))
    }

    /**
     * Create multiple template exercises at once (for bulk import).
     */
    suspend fun createMultipleTemplateExercises(
        templateId: String,
        exercises: List<CreateTemplateExerciseRequest>
    ): List<String> {
        return convex.mutation<List<String>>(
            "templateExercises:createMultiple",
            args = mapOf(
                "workout_template_id" to templateId,
                "exercises" to exercises.map { req ->
                    mapOf(
                        "exercise_id" to req.exerciseId,
                        "group_id" to req.groupId,
                        "min_weight" to req.minWeight,
                        "max_weight" to req.maxWeight,
                        "min_reps" to req.minReps,
                        "max_reps" to req.maxReps,
                        "sets" to req.sets,
                        "duration" to req.duration,
                        "distance" to req.distance,
                        "order" to req.order,
                        "notes" to req.notes
                    )
                }
            )
        )
    }

    /**
     * Update an existing template exercise.
     */
    suspend fun updateTemplateExercise(
        templateExerciseId: String,
        request: UpdateTemplateExerciseRequest
    ) {
        val args = mutableMapOf<String, Any?>("id" to templateExerciseId)
        request.groupId?.let { args["group_id"] = it }
        request.minWeight?.let { args["min_weight"] = it }
        request.maxWeight?.let { args["max_weight"] = it }
        request.minReps?.let { args["min_reps"] = it }
        request.maxReps?.let { args["max_reps"] = it }
        request.sets?.let { args["sets"] = it }
        request.duration?.let { args["duration"] = it }
        request.distance?.let { args["distance"] = it }
        request.order?.let { args["order"] = it }
        request.notes?.let { args["notes"] = it }

        convex.mutation<Unit>("templateExercises:update", args = args)
    }

    /**
     * Delete a template exercise.
     */
    suspend fun deleteTemplateExercise(templateExerciseId: String) {
        convex.mutation<Unit>("templateExercises:delete", args = mapOf("id" to templateExerciseId))
    }

    /**
     * Reorder template exercises.
     */
    suspend fun reorderExercises(templateId: String, exerciseOrder: List<String>) {
        convex.mutation<Unit>("templateExercises:reorder", args = mapOf(
            "workout_template_id" to templateId,
            "exercise_order" to exerciseOrder
        ))
    }
}