package com.workout.workout_trainer.data.repository

import com.workout.workout_trainer.data.model.WorkoutTemplate
import com.workout.workout_trainer.data.model.CreateWorkoutTemplateRequest
import com.workout.workout_trainer.data.model.UpdateWorkoutTemplateRequest
import dev.convex.android.ConvexClient
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing WorkoutTemplates in Convex.
 */
class WorkoutTemplateRepository(private val convex: ConvexClient) {

    /**
     * Subscribe to all workout templates for a specific program week.
     */
    fun subscribeToTemplatesForWeek(weekId: String): Flow<Result<List<WorkoutTemplate>>> {
        return convex.subscribe(
            "workoutTemplates:listByWeek",
            args = mapOf("programWeekId" to weekId)
        )
    }

    /**
     * Subscribe to a specific workout template by ID.
     */
    fun subscribeToTemplate(templateId: String): Flow<Result<WorkoutTemplate?>> {
        return convex.subscribe(
            "workoutTemplates:get",
            args = mapOf("id" to templateId)
        )
    }

    /**
     * Subscribe to the full workout template with all template exercises.
     * Returns a structured view with nested data.
     */
    fun subscribeToFullTemplate(templateId: String): Flow<Result<Map<String, Any>?>> {
        return convex.subscribe(
            "workoutTemplates:getFull",
            args = mapOf("id" to templateId)
        )
    }

    /**
     * Create a new workout template.
     */
    suspend fun createTemplate(request: CreateWorkoutTemplateRequest): String {
        return convex.mutation<String>("workoutTemplates:create", args = mapOf(
            "program_week_id" to request.programWeekId,
            "day_of_week" to request.dayOfWeek,
            "name" to request.name,
            "notes" to request.notes
        ))
    }

    /**
     * Update an existing workout template.
     */
    suspend fun updateTemplate(templateId: String, request: UpdateWorkoutTemplateRequest) {
        val args = mutableMapOf<String, Any?>("id" to templateId)
        request.dayOfWeek?.let { args["day_of_week"] = it }
        request.name?.let { args["name"] = it }
        request.notes?.let { args["notes"] = it }

        convex.mutation<Unit>("workoutTemplates:update", args = args)
    }

    /**
     * Delete a workout template.
     */
    suspend fun deleteTemplate(templateId: String) {
        convex.mutation<Unit>("workoutTemplates:delete", args = mapOf("id" to templateId))
    }
}