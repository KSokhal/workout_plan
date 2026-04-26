package com.workout.workout_trainer.data.repository

import com.workout.workout_trainer.data.model.Exercise
import com.workout.workout_trainer.data.model.CreateExerciseRequest
import com.workout.workout_trainer.data.model.UpdateExerciseRequest
import dev.convex.android.ConvexClient
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing Exercises (the central exercise dictionary) in Convex.
 */
class ExerciseRepository(private val convex: ConvexClient) {

    /**
     * Subscribe to all exercises.
     */
    fun subscribeToAllExercises(): Flow<Result<List<Exercise>>> {
        return convex.subscribe("exercises:list")
    }

    /**
     * Subscribe to exercises filtered by body part.
     */
    fun subscribeToExercisesByBodyPart(bodyPart: String): Flow<Result<List<Exercise>>> {
        return convex.subscribe(
            "exercises:listByBodyPart",
            args = mapOf("bodyPart" to bodyPart)
        )
    }

    /**
     * Subscribe to exercises filtered by equipment type.
     */
    fun subscribeToExercisesByEquipment(equipment: String): Flow<Result<List<Exercise>>> {
        return convex.subscribe(
            "exercises:listByEquipment",
            args = mapOf("equipment" to equipment)
        )
    }

    /**
     * Subscribe to a specific exercise by ID.
     */
    fun subscribeToExercise(exerciseId: String): Flow<Result<Exercise?>> {
        return convex.subscribe(
            "exercises:get",
            args = mapOf("id" to exerciseId)
        )
    }

    /**
     * Search exercises by name.
     */
    suspend fun searchExercises(query: String): List<Exercise> {
        return convex.action<List<Exercise>>(
            "exercises:search",
            args = mapOf("query" to query)
        )
    }

    /**
     * Create a new exercise.
     */
    suspend fun createExercise(request: CreateExerciseRequest): String {
        return convex.mutation<String>("exercises:create", args = mapOf(
            "name" to request.name,
            "main_body_part" to request.mainBodyPart,
            "other_body_parts" to request.otherBodyParts,
            "equipment" to request.equipment,
            "is_unilateral" to request.isUnilateral,
            "notes" to request.notes
        ))
    }

    /**
     * Update an existing exercise.
     */
    suspend fun updateExercise(exerciseId: String, request: UpdateExerciseRequest) {
        val args = mutableMapOf<String, Any?>("id" to exerciseId)
        request.name?.let { args["name"] = it }
        request.mainBodyPart?.let { args["main_body_part"] = it }
        request.otherBodyParts?.let { args["other_body_parts"] = it }
        request.equipment?.let { args["equipment"] = it }
        request.isUnilateral?.let { args["is_unilateral"] = it }
        request.notes?.let { args["notes"] = it }

        convex.mutation<Unit>("exercises:update", args = args)
    }

    /**
     * Delete an exercise.
     */
    suspend fun deleteExercise(exerciseId: String) {
        convex.mutation<Unit>("exercises:delete", args = mapOf("id" to exerciseId))
    }
}