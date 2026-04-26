package com.workout.workout_trainer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.convex.android.ConvexNum

/**
 * The specific prescription for an exercise on a given template day.
 * Maps to the `template_exercises` table in Convex.
 */
@Serializable
data class TemplateExercise(
    /**
     * Convex document ID.
     */
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    /** Foreign key reference to the parent WorkoutTemplate */
    @SerialName("workout_template_id")
    val workoutTemplateId: String,

    /** Foreign key reference to the Exercise being performed */
    @SerialName("exercise_id")
    val exerciseId: String,

    /**
     * Group ID for supersets.
     * Exercises with the same group_id in the same template are grouped as a superset.
     */
    @SerialName("group_id")
    val groupId: String? = null,

    /** Minimum weight for this prescription (nullable for bodyweight exercises) */
    @SerialName("min_weight")
    @ConvexNum
    val minWeight: Double? = null,

    /** Maximum weight for this prescription */
    @SerialName("max_weight")
    @ConvexNum
    val maxWeight: Double? = null,

    /** Minimum reps for this prescription */
    @SerialName("min_reps")
    val minReps: Int? = null,

    /**
     * Maximum reps for this prescription.
     * Use -1 to denote AMRAP (As Many Reps As Possible).
     */
    @SerialName("max_reps")
    val maxReps: Int? = null,

    /** Number of sets for this prescription */
    val sets: Int? = null,

    /** Duration in seconds (for cardio/timed holds) */
    val duration: Int? = null,

    /** Distance in km/miles (for cardio) */
    @ConvexNum
    val distance: Double? = null,

    /** The order of the exercise within the workout (for sequencing) */
    val order: Int,

    /** Optional notes about this prescription */
    val notes: String? = null
)

/**
 * Request to create a new TemplateExercise.
 */
@Serializable
data class CreateTemplateExerciseRequest(
    @SerialName("workout_template_id")
    val workoutTemplateId: String,

    @SerialName("exercise_id")
    val exerciseId: String,

    @SerialName("group_id")
    val groupId: String? = null,

    @SerialName("min_weight")
    @ConvexNum
    val minWeight: Double? = null,

    @SerialName("max_weight")
    @ConvexNum
    val maxWeight: Double? = null,

    @SerialName("min_reps")
    val minReps: Int? = null,

    @SerialName("max_reps")
    val maxReps: Int? = null,

    val sets: Int? = null,

    val duration: Int? = null,

    @ConvexNum
    val distance: Double? = null,

    val order: Int,

    val notes: String? = null
)

/**
 * Request to update an existing TemplateExercise.
 */
@Serializable
data class UpdateTemplateExerciseRequest(
    @SerialName("group_id")
    val groupId: String? = null,

    @SerialName("min_weight")
    @ConvexNum
    val minWeight: Double? = null,

    @SerialName("max_weight")
    @ConvexNum
    val maxWeight: Double? = null,

    @SerialName("min_reps")
    val minReps: Int? = null,

    @SerialName("max_reps")
    val maxReps: Int? = null,

    val sets: Int? = null,

    val duration: Int? = null,

    @ConvexNum
    val distance: Double? = null,

    val order: Int? = null,

    val notes: String? = null
)

/**
 * Checks if the max_reps value indicates AMRAP.
 */
fun TemplateExercise.isAmrap(): Boolean = maxReps == -1

/**
 * Gets a user-friendly rep range string (e.g., "8-12", "8-AMRAP", "12").
 */
fun TemplateExercise.getRepRangeDisplay(): String = when {
    minReps == null && maxReps == null -> ""
    minReps == null && maxReps != null -> if (isAmrap()) "AMRAP" else maxReps.toString()
    maxReps == null -> "$minReps+"
    isAmrap() -> "$minReps-AMRAP"
    else -> "$minReps-$maxReps"
}