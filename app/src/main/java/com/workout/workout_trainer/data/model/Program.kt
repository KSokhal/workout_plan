package com.workout.workout_trainer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a full training cycle or block (e.g., "6-Week Hypertrophy Block").
 * Maps to the `programs` table in Convex.
 */
@Serializable
data class Program(
    /**
     * Convex document ID (unique identifier).
     * Named creationTime to avoid Kotlin field naming conflicts with _ prefix.
     */
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    /** Program name, e.g., "Push/Pull/Legs" */
    val name: String,

    /** Program description */
    val description: String? = null,

    @SerialName("created_at")
    val createdAt: Double? = null,

    @SerialName("updated_at")
    val updatedAt: Double? = null
)

/**
 * Request to create a new Program (without system-generated fields).
 */
@Serializable
data class CreateProgramRequest(
    val name: String,
    val description: String? = null
)

/**
 * Request to update an existing Program.
 */
@Serializable
data class UpdateProgramRequest(
    val name: String? = null,
    val description: String? = null
)