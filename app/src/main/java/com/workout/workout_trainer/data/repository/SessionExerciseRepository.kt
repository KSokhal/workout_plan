package com.workout.workout_trainer.data.repository

import com.workout.workout_trainer.data.model.SessionExercise
import com.workout.workout_trainer.data.model.CreateSessionExerciseRequest
import com.workout.workout_trainer.data.model.UpdateSessionExerciseRequest
import dev.convex.android.ConvexClient
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing SessionExercises (the actual performed sets) in Convex.
 */
class SessionExerciseRepository(private val convex: ConvexClient) {

    /**
     * Subscribe to all session exercises for a specific workout session.
     * Returns them ordered by their order field.
     */
    fun subscribeToSessionExercises(sessionId: String): Flow<Result<List<SessionExercise>>> {
        return convex.subscribe(
            "sessionExercises:listBySession",
            args = mapOf("workoutSessionId" to sessionId)
        )
    }

    /**
     * Subscribe to session exercises with full exercise details.
     */
    fun subscribeToFullSessionExercises(sessionId: String): Flow<Result<List<Map<String, Any>>>> {
        return convex.subscribe(
            "sessionExercises:listFullBySession",
            args = mapOf("workoutSessionId" to sessionId)
        )
    }

    /**
     * Subscribe to a specific session exercise by ID.
     */
    fun subscribeToSessionExercise(sessionExerciseId: String): Flow<Result<SessionExercise?>> {
        return convex.subscribe(
            "sessionExercises:get",
            args = mapOf("id" to sessionExerciseId)
        )
    }

    /**
     * Create a new session exercise.
     */
    suspend fun createSessionExercise(request: CreateSessionExerciseRequest): String {
        return convex.mutation<String>("sessionExercises:create", args = mapOf(
            "workout_session_id" to request.workoutSessionId,
            "exercise_id" to request.exerciseId,
            "group_id" to request.groupId,
            "actual_weights" to request.actualWeights,
            "actual_reps" to request.actualReps,
            "duration" to request.duration,
            "distance" to request.distance,
            "order" to request.order,
            "notes" to request.notes
        ))
    }

    /**
     * Create multiple session exercises at once.
     */
    suspend fun createMultipleSessionExercises(
        sessionId: String,
        exercises: List<CreateSessionExerciseRequest>
    ): List<String> {
        return convex.mutation<List<String>>(
            "sessionExercises:createMultiple",
            args = mapOf(
                "workout_session_id" to sessionId,
                "exercises" to exercises.map { req ->
                    mapOf(
                        "exercise_id" to req.exerciseId,
                        "group_id" to req.groupId,
                        "actual_weights" to req.actualWeights,
                        "actual_reps" to req.actualReps,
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
     * Update an existing session exercise.
     */
    suspend fun updateSessionExercise(
        sessionExerciseId: String,
        request: UpdateSessionExerciseRequest
    ) {
        val args = mutableMapOf<String, Any?>("id" to sessionExerciseId)
        request.groupId?.let { args["group_id"] = it }
        request.actualWeights?.let { args["actual_weights"] = it }
        request.actualReps?.let { args["actual_reps"] = it }
        request.duration?.let { args["duration"] = it }
        request.distance?.let { args["distance"] = it }
        request.order?.let { args["order"] = it }
        request.notes?.let { args["notes"] = it }

        convex.mutation<Unit>("sessionExercises:update", args = args)
    }

    /**
     * Record a completed set for a session exercise.
     * Appends the weight and reps to the existing arrays.
     */
    suspend fun recordSet(
        sessionExerciseId: String,
        weight: Double,
        reps: Int,
        duration: Int? = null,
        distance: Double? = null
    ) {
        convex.mutation<Unit>("sessionExercises:recordSet", args = mapOf(
            "id" to sessionExerciseId,
            "weight" to weight,
            "reps" to reps,
            "duration" to duration,
            "distance" to distance
        ))
    }

    /**
     * Delete a session exercise.
     */
    suspend fun deleteSessionExercise(sessionExerciseId: String) {
        convex.mutation<Unit>("sessionExercises:delete", args = mapOf("id" to sessionExerciseId))
    }

    /**
     * Reorder session exercises within a workout.
     */
    suspend fun reorderSessionExercises(
        sessionId: String,
        exerciseOrder: List<String>
    ) {
        convex.mutation<Unit>("sessionExercises:reorder", args = mapOf(
            "workout_session_id" to sessionId,
            "exercise_order" to exerciseOrder
        ))
    }
}