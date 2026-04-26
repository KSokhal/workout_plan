package com.workout.workout_trainer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.convex.android.ConvexNum

/**
 * The actual sets, reps, and weights performed by the user.
 * Maps to the `session_exercises` table in Convex.
 *
 * Note: Because session_exercises are independent entries linked only by
 * workout_session_id, users can skip planned exercises, add new ones, or
 * rearrange the order during a live workout without altering the underlying template.
 */
@Serializable
data class SessionExercise(
    /**
     * Convex document ID.
     */
    @SerialName("_id")
    val id: String,

    @SerialName("_creationTime")
    val creationTime: Double,

    /** Foreign key reference to the parent WorkoutSession */
    @SerialName("workout_session_id")
    val workoutSessionId: String,

    /** Foreign key reference to the Exercise being performed */
    @SerialName("exercise_id")
    val exerciseId: String,

    /**
     * Group ID to maintain superset groupings from the template.
     * Can also be set manually for ad-hoc supersets.
     */
    @SerialName("group_id")
    val groupId: String? = null,

    /**
     * Actual weights used for each set.
     * The array length determines the number of sets performed.
     * e.g., [50.0, 55.0, 60.0] means 3 sets with increasing weight.
     */
    @SerialName("actual_weights")
    @ConvexNum
    val actualWeights: List<Double> = emptyList(),

    /**
     * Actual reps performed for each set.
     * Maps 1-to-1 with actual_weights.
     * e.g., [10, 8, 6] for 3 sets.
     */
    @SerialName("actual_reps")
    val actualReps: List<Int> = emptyList(),

    /**
     * Duration for each interval (for cardio/timed exercises).
     * Potentially multiple intervals.
     */
    val duration: List<Int>? = null,

    /**
     * Distance for each interval (for cardio).
     * Potentially multiple intervals.
     */
    @ConvexNum
    val distance: List<Double>? = null,

    /** The actual order the exercise was performed in */
    val order: Int,

    /** Optional notes about this performed exercise */
    val notes: String? = null
)

/**
 * Request to create a new SessionExercise.
 */
@Serializable
data class CreateSessionExerciseRequest(
    @SerialName("workout_session_id")
    val workoutSessionId: String,

    @SerialName("exercise_id")
    val exerciseId: String,

    @SerialName("group_id")
    val groupId: String? = null,

    @SerialName("actual_weights")
    @ConvexNum
    val actualWeights: List<Double> = emptyList(),

    @SerialName("actual_reps")
    val actualReps: List<Int> = emptyList(),

    val duration: List<Int>? = null,

    @ConvexNum
    val distance: List<Double>? = null,

    val order: Int,

    val notes: String? = null
)

/**
 * Request to update an existing SessionExercise.
 */
@Serializable
data class UpdateSessionExerciseRequest(
    @SerialName("group_id")
    val groupId: String? = null,

    @SerialName("actual_weights")
    @ConvexNum
    val actualWeights: List<Double>? = null,

    @SerialName("actual_reps")
    val actualReps: List<Int>? = null,

    val duration: List<Int>? = null,

    @ConvexNum
    val distance: List<Double>? = null,

    val order: Int? = null,

    val notes: String? = null
)

/**
 * Extension function to calculate the total volume for a session exercise.
 * Volume = sum of (weight * reps) for each set.
 */
fun SessionExercise.calculateTotalVolume(): Double {
    if (actualWeights.size != actualReps.size) return 0.0
    return actualWeights.zip(actualReps) { weight, reps -> weight * reps }.sum()
}

/**
 * Extension function to get the number of sets performed.
 */
fun SessionExercise.getSetCount(): Int = actualWeights.size.coerceAtMost(actualReps.size)

/**
 * Extension function to check if all sets achieved the target reps.
 */
fun SessionExercise.didCompleteAllSets(targetReps: Int): Boolean {
    return actualReps.all { it >= targetReps }
}

/**
 * Extension function to get the best set (highest weight * reps product).
 */
fun SessionExercise.getBestSet(): Pair<Double, Int>? {
    if (actualWeights.isEmpty() || actualReps.isEmpty()) return null
    var bestIndex = 0
    var bestProduct = actualWeights[0] * actualReps[0]

    for (i in 1 until minOf(actualWeights.size, actualReps.size)) {
        val product = actualWeights[i] * actualReps[i]
        if (product > bestProduct) {
            bestProduct = product
            bestIndex = i
        }
    }

    return actualWeights[bestIndex] to actualReps[bestIndex]
}