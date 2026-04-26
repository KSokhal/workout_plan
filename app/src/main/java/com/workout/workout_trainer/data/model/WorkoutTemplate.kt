package com.workout.workout_trainer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A template for a single workout day within a program week.
 * Note: If a specific day_of_week (1-7) does not have a corresponding workout_template
 * for a given program_week, it is considered a rest day.
 *
 * Maps to the `workout_templates` table in Convex.
 */
@Serializable
data class WorkoutTemplate(
    /**
     * Convex document ID.
     */
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    /** Foreign key reference to the parent ProgramWeek */
    @SerialName("program_week_id")
    val programWeekId: String,

    /** Day of the week (1-7, where 1 = Monday) */
    @SerialName("day_of_week")
    val dayOfWeek: Int,

    /** Workout name, e.g., "Upper Body Power" */
    val name: String,

    /** Optional notes for this workout template */
    val notes: String? = null
)

/**
 * Request to create a new WorkoutTemplate.
 */
@Serializable
data class CreateWorkoutTemplateRequest(
    @SerialName("program_week_id")
    val programWeekId: String,

    @SerialName("day_of_week")
    val dayOfWeek: Int,

    val name: String,
    val notes: String? = null
)

/**
 * Request to update an existing WorkoutTemplate.
 */
@Serializable
data class UpdateWorkoutTemplateRequest(
    @SerialName("day_of_week")
    val dayOfWeek: Int? = null,

    val name: String? = null,
    val notes: String? = null
)