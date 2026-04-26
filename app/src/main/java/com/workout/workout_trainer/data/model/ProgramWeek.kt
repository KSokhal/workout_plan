package com.workout.workout_trainer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a specific week within a program, providing the ordered progression.
 * Maps to the `program_weeks` table in Convex.
 */
@Serializable
data class ProgramWeek(
    /**
     * Convex document ID.
     */
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    /** Foreign key reference to the parent Program */
    @SerialName("program_id")
    val programId: String,

    /** Week number in the program sequence (e.g., 1, 2, 3) */
    @SerialName("week_number")
    val weekNumber: Int,

    /** Optional notes for this week */
    val notes: String? = null
)

/**
 * Request to create a new ProgramWeek.
 */
@Serializable
data class CreateProgramWeekRequest(
    @SerialName("program_id")
    val programId: String,

    @SerialName("week_number")
    val weekNumber: Int,

    val notes: String? = null
)

/**
 * Request to update an existing ProgramWeek.
 */
@Serializable
data class UpdateProgramWeekRequest(
    @SerialName("week_number")
    val weekNumber: Int? = null,

    val notes: String? = null
)