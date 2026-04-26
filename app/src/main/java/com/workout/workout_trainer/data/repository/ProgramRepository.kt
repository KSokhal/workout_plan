package com.workout.workout_trainer.data.repository

import com.workout.workout_trainer.data.model.Program
import com.workout.workout_trainer.data.model.CreateProgramRequest
import com.workout.workout_trainer.data.model.UpdateProgramRequest
import dev.convex.android.ConvexClient
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing Programs in Convex.
 * Uses real-time subscriptions via Kotlin Flows.
 */
class ProgramRepository(private val convex: ConvexClient) {

    /**
     * Subscribe to all programs.
     * Returns a Flow that automatically updates when data changes.
     */
    fun subscribeToAllPrograms(): Flow<Result<List<Program>>> {
        return convex.subscribe("programs:list")
    }

    /**
     * Subscribe to a specific program by ID.
     */
    fun subscribeToProgram(programId: String): Flow<Result<Program?>> {
        return convex.subscribe(
            "programs:get",
            args = mapOf("id" to programId)
        )
    }

    /**
     * Create a new program.
     * Returns the ID of the created program.
     */
    suspend fun createProgram(request: CreateProgramRequest): String {
        return convex.mutation<String>("programs:create", args = mapOf(
            "name" to request.name,
            "description" to request.description
        ))
    }

    /**
     * Update an existing program.
     */
    suspend fun updateProgram(programId: String, request: UpdateProgramRequest) {
        val args = mutableMapOf<String, Any?>("id" to programId)
        request.name?.let { args["name"] = it }
        request.description?.let { args["description"] = it }

        convex.mutation<Unit>("programs:update", args = args)
    }

    /**
     * Delete a program.
     */
    suspend fun deleteProgram(programId: String) {
        convex.mutation<Unit>("programs:delete", args = mapOf("id" to programId))
    }
}