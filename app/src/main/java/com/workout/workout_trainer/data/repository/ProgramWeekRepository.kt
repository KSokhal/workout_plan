package com.workout.workout_trainer.data.repository

import com.workout.workout_trainer.data.model.ProgramWeek
import com.workout.workout_trainer.data.model.CreateProgramWeekRequest
import com.workout.workout_trainer.data.model.UpdateProgramWeekRequest
import dev.convex.android.ConvexClient
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing ProgramWeeks in Convex.
 */
class ProgramWeekRepository(private val convex: ConvexClient) {

    /**
     * Subscribe to all weeks for a specific program.
     */
    fun subscribeToProgramWeeks(programId: String): Flow<Result<List<ProgramWeek>>> {
        return convex.subscribe(
            "programWeeks:listByProgram",
            args = mapOf("programId" to programId)
        )
    }

    /**
     * Subscribe to a specific week by ID.
     */
    fun subscribeToWeek(weekId: String): Flow<Result<ProgramWeek?>> {
        return convex.subscribe(
            "programWeeks:get",
            args = mapOf("id" to weekId)
        )
    }

    /**
     * Create a new program week.
     */
    suspend fun createWeek(request: CreateProgramWeekRequest): String {
        return convex.mutation<String>("programWeeks:create", args = mapOf(
            "program_id" to request.programId,
            "week_number" to request.weekNumber,
            "notes" to request.notes
        ))
    }

    /**
     * Update an existing program week.
     */
    suspend fun updateWeek(weekId: String, request: UpdateProgramWeekRequest) {
        val args = mutableMapOf<String, Any?>("id" to weekId)
        request.weekNumber?.let { args["week_number"] = it }
        request.notes?.let { args["notes"] = it }

        convex.mutation<Unit>("programWeeks:update", args = args)
    }

    /**
     * Delete a program week.
     */
    suspend fun deleteWeek(weekId: String) {
        convex.mutation<Unit>("programWeeks:delete", args = mapOf("id" to weekId))
    }

    /**
     * Reorder weeks in a program (e.g., after inserting or deleting a week).
     */
    suspend fun reorderWeeks(programId: String, weekOrder: List<String>) {
        convex.mutation<Unit>("programWeeks:reorder", args = mapOf(
            "program_id" to programId,
            "week_order" to weekOrder
        ))
    }
}