package com.workout.workout_trainer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Tracks when a user actually performs a workout.
 * Maps to the `workout_sessions` table in Convex.
 */
@Serializable
data class WorkoutSession(
    /**
     * Convex document ID.
     */
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    /**
     * Foreign key reference to the planned template (if applicable).
     * Nullable to allow for ad-hoc workouts.
     */
    @SerialName("workout_template_id")
    val workoutTemplateId: String? = null,

    /** When the workout was performed (timestamp) */
    val date: Double,

    /** Total time taken for the workout in seconds */
    val duration: Int? = null,

    /** User's reflections on the workout (e.g., "Felt sluggish today") */
    val notes: String? = null
)

/**
 * Request to create a new WorkoutSession.
 */
@Serializable
data class CreateWorkoutSessionRequest(
    @SerialName("workout_template_id")
    val workoutTemplateId: String? = null,

    /** Timestamp for when the workout was performed */
    val date: Double,

    /** Duration in seconds */
    val duration: Int? = null,

    val notes: String? = null
)

/**
 * Request to update an existing WorkoutSession.
 */
@Serializable
data class UpdateWorkoutSessionRequest(
    val duration: Int? = null,
    val notes: String? = null
)

/**
 * WorkoutSession with full details including all performed exercises.
 */
@Serializable
data class WorkoutSessionWithExercises(
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    @SerialName("workout_template_id")
    val workoutTemplateId: String? = null,

    val date: Double,
    val duration: Int? = null,
    val notes: String? = null,

    /** List of exercises performed in this session */
    val exercises: List<SessionExerciseWithDetails> = emptyList()
)

/**
 * SessionExercise with full Exercise details.
 */
@Serializable
data class SessionExerciseWithDetails(
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    @SerialName("workout_session_id")
    val workoutSessionId: String,

    @SerialName("exercise_id")
    val exerciseId: String,

    @SerialName("exercise")
    val exercise: Exercise? = null,

    @SerialName("group_id")
    val groupId: String? = null,

    @SerialName("actual_weights")
    val actualWeights: List<Double> = emptyList(),

    @SerialName("actual_reps")
    val actualReps: List<Int> = emptyList(),

    val duration: List<Int>? = null,
    val distance: List<Double>? = null,

    val order: Int,
    val notes: String? = null
)