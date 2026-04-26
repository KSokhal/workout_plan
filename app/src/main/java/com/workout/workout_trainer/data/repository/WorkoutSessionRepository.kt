package com.workout.workout_trainer.data.repository

import com.workout.workout_trainer.data.model.WorkoutSession
import com.workout.workout_trainer.data.model.CreateWorkoutSessionRequest
import com.workout.workout_trainer.data.model.UpdateWorkoutSessionRequest
import dev.convex.android.ConvexClient
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing WorkoutSessions (the execution log) in Convex.
 */
class WorkoutSessionRepository(private val convex: ConvexClient) {

    /**
     * Subscribe to all workout sessions for the current user.
     * Ordered by date descending (most recent first).
     */
    fun subscribeToAllSessions(): Flow<Result<List<WorkoutSession>>> {
        return convex.subscribe("workoutSessions:list")
    }

    /**
     * Subscribe to workout sessions within a date range.
     */
    fun subscribeToSessionsByDateRange(
        startDate: Double,
        endDate: Double
    ): Flow<Result<List<WorkoutSession>>> {
        return convex.subscribe(
            "workoutSessions:listByDateRange",
            args = mapOf("startDate" to startDate, "endDate" to endDate)
        )
    }

    /**
     * Subscribe to sessions for a specific workout template.
     */
    fun subscribeToSessionsByTemplate(templateId: String): Flow<Result<List<WorkoutSession>>> {
        return convex.subscribe(
            "workoutSessions:listByTemplate",
            args = mapOf("workoutTemplateId" to templateId)
        )
    }

    /**
     * Subscribe to a specific workout session by ID.
     */
    fun subscribeToSession(sessionId: String): Flow<Result<WorkoutSession?>> {
        return convex.subscribe(
            "workoutSessions:get",
            args = mapOf("id" to sessionId)
        )
    }

    /**
     * Subscribe to a full workout session including all performed exercises.
     */
    fun subscribeToFullSession(sessionId: String): Flow<Result<Map<String, Any>?>> {
        return convex.subscribe(
            "workoutSessions:getFull",
            args = mapOf("id" to sessionId)
        )
    }

    /**
     * Create a new workout session.
     * Returns the ID of the created session.
     */
    suspend fun createSession(request: CreateWorkoutSessionRequest): String {
        return convex.mutation<String>("workoutSessions:create", args = mapOf(
            "workout_template_id" to request.workoutTemplateId,
            "date" to request.date,
            "duration" to request.duration,
            "notes" to request.notes
        ))
    }

    /**
     * Update an existing workout session.
     */
    suspend fun updateSession(sessionId: String, request: UpdateWorkoutSessionRequest) {
        val args = mutableMapOf<String, Any?>("id" to sessionId)
        request.duration?.let { args["duration"] = it }
        request.notes?.let { args["notes"] = it }

        convex.mutation<Unit>("workoutSessions:update", args = args)
    }

    /**
     * Delete a workout session.
     */
    suspend fun deleteSession(sessionId: String) {
        convex.mutation<Unit>("workoutSessions:delete", args = mapOf("id" to sessionId))
    }

    /**
     * Start a new workout session from a template.
     * Creates the session and copies all template exercises as session exercises.
     */
    suspend fun startSessionFromTemplate(
        templateId: String,
        date: Double
    ): String {
        return convex.mutation<String>(
            "workoutSessions:startFromTemplate",
            args = mapOf(
                "workout_template_id" to templateId,
                "date" to date
            )
        )
    }

    /**
     * Get workout statistics (total workouts, total volume, etc.) for a date range.
     */
    suspend fun getWorkoutStats(
        startDate: Double,
        endDate: Double
    ): Map<String, Any> {
        return convex.action<Map<String, Any>>(
            "workoutSessions:getStats",
            args = mapOf("startDate" to startDate, "endDate" to endDate)
        )
    }
}