package com.workout.workout_trainer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The central dictionary of all available movements.
 * Maps to the `exercises` table in Convex.
 */
@Serializable
data class Exercise(
    /**
     * Convex document ID.
     */
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    /** Exercise name, e.g., "Barbell Bench Press" */
    val name: String,

    /** Primary body part worked, e.g., "Chest" */
    @SerialName("main_body_part")
    val mainBodyPart: String,

    /** Other body parts also involved */
    @SerialName("other_body_parts")
    val otherBodyParts: List<String> = emptyList(),

    /** Equipment required, e.g., "Barbell", "Dumbbell", "Machine", "Bodyweight" */
    val equipment: String,

    /** Whether this is a unilateral exercise (performed per-side) */
    @SerialName("is_unilateral")
    val isUnilateral: Boolean = false,

    /** Optional notes about the exercise */
    val notes: String? = null
)

/**
 * Request to create a new Exercise.
 */
@Serializable
data class CreateExerciseRequest(
    val name: String,

    @SerialName("main_body_part")
    val mainBodyPart: String,

    @SerialName("other_body_parts")
    val otherBodyParts: List<String> = emptyList(),

    val equipment: String,

    @SerialName("is_unilateral")
    val isUnilateral: Boolean = false,

    val notes: String? = null
)

/**
 * Request to update an existing Exercise.
 */
@Serializable
data class UpdateExerciseRequest(
    val name: String? = null,

    @SerialName("main_body_part")
    val mainBodyPart: String? = null,

    @SerialName("other_body_parts")
    val otherBodyParts: List<String>? = null,

    val equipment: String? = null,

    @SerialName("is_unilateral")
    val isUnilateral: Boolean? = null,

    val notes: String? = null
)