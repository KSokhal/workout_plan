# Workout App Data Model Plan

This document outlines the comprehensive data model for the workout application, accommodating advanced training concepts like AMRAP, supersets, rest days, cardio, unilateral exercises, and multi-week progressions.

## 1. Blueprint & Planning (The "Template" Side)

These tables define the structure of a training program, its progression over time, and the prescribed workouts for specific days.

### `programs`
Represents a full training cycle or block (e.g., "6-Week Hypertrophy Block").
* `id` (Primary Key)
* `name` (String) - e.g., "Push/Pull/Legs"
* `description` (Text)
* `created_at` (Timestamp)
* `updated_at` (Timestamp)

### `program_weeks`
Represents a specific week within a program, providing the ordered progression.
* `id` (Primary Key)
* `program_id` (Foreign Key -> `programs.id`)
* `week_number` (Integer) - e.g., 1, 2, 3
* `notes` (Text)

### `workout_templates`
(Formerly `DayPlan`) A template for a single workout day within a program week. 
*Note on Rest Days: If a specific `day_of_week` (1-7) does not have a corresponding `workout_template` for a given `program_week`, it is considered a rest day.*
* `id` (Primary Key)
* `program_week_id` (Foreign Key -> `program_weeks.id`)
* `day_of_week` (Integer, 1-7) - e.g., 1 for Monday
* `name` (String) - e.g., "Upper Body Power"
* `notes` (Text)

### `template_exercises`
(Formerly `DayPlanExercise`) The specific prescription for an exercise on a given template day.
* `id` (Primary Key)
* `workout_template_id` (Foreign Key -> `workout_templates.id`)
* `exercise_id` (Foreign Key -> `exercises.id`)
* `group_id` (String/UUID, Nullable) - Exercises with the same `group_id` in the same template are grouped as a superset.
* `min_weight` (Decimal, Nullable)
* `max_weight` (Decimal, Nullable)
* `min_reps` (Integer, Nullable)
* `max_reps` (Integer, Nullable) - Use `-1` to denote AMRAP (As Many Reps As Possible)
* `sets` (Integer, Nullable)
* `duration` (Integer, Nullable) - Duration in seconds (for cardio/timed holds)
* `distance` (Decimal, Nullable) - Distance in km/miles (for cardio)
* `order` (Integer) - The order of the exercise within the workout
* `notes` (Text)

---

## 2. Core Dictionary

### `exercises`
The central dictionary of all available movements.
* `id` (Primary Key)
* `name` (String) - e.g., "Barbell Bench Press"
* `main_body_part` (String) - e.g., "Chest"
* `other_body_parts` (Array of Strings) - e.g., ["Triceps", "Shoulders"]
* `equipment` (String) - e.g., "Barbell", "Dumbbell", "Machine", "Bodyweight"
* `is_unilateral` (Boolean) - `true` if the exercise is performed per-side (e.g., Lunges, Single-Arm Row).
* `notes` (Text)

---

## 3. Execution (The "Log" Side)

These tables track the historical record of what the user actually performed. They are copied from the templates but remain independent to allow for ad-hoc changes (skipping exercises, adding extra sets, changing weights).

### `workout_sessions`
(Formerly `DayExecution`) Tracks when a user actually performs a workout.
* `id` (Primary Key)
* `workout_template_id` (Foreign Key -> `workout_templates.id`, Nullable) - Links back to the planned template, if applicable.
* `date` (Timestamp) - When the workout was performed.
* `duration` (Integer, Nullable) - Total time taken for the workout.
* `notes` (Text) - User's reflections on the workout (e.g., "Felt sluggish today").

### `session_exercises`
(Formerly `ExecutionExercise`) The actual sets, reps, and weights performed by the user.
* `id` (Primary Key)
* `workout_session_id` (Foreign Key -> `workout_sessions.id`)
* `exercise_id` (Foreign Key -> `exercises.id`)
* `group_id` (String/UUID, Nullable) - To maintain superset groupings.
* `actual_weights` (Array of Decimals) - e.g., `[50, 55, 60]`. The array length determines the number of sets.
* `actual_reps` (Array of Integers) - e.g., `[10, 8, 6]`. Maps 1-to-1 with `actual_weights`.
* `duration` (Array of Integers, Nullable) - For cardio, potentially multiple intervals.
* `distance` (Array of Decimals, Nullable) - For cardio, potentially multiple intervals.
* `order` (Integer) - The actual order the exercise was performed in.
* `notes` (Text)

---

## Key Design Decisions Resolved

1.  **AMRAP:** Addressed via the `max_reps` field. A value of `-1` specifically flags the set as "As Many Reps As Possible".
2.  **Supersets:** Handled using a `group_id` on both the Template and Session exercises.
3.  **Rest Days:** Managed by the absence of a `workout_template` for a specific `day_of_week` within a `program_week`.
4.  **Cardio:** Supported through `duration` and `distance` fields that sit alongside traditional weight/reps fields.
5.  **Per-Side Exercises:** Identified by the `is_unilateral` flag on the core `exercises` table.
6.  **Progression:** Modeled hierarchically: `Program` -> `ProgramWeek` -> `WorkoutTemplate`, allowing for distinct week-over-week changes (e.g., increasing `min_weight` from Week 1 to Week 2).
7.  **Granular Set Logging:** `session_exercises` uses synchronized arrays (`actual_weights` and `actual_reps`) to accurately capture varying performance across multiple sets.
8.  **Ad-Hoc Modifications:** Because `session_exercises` are independent entries linked only by `workout_session_id`, users can skip planned exercises, add new ones, or rearrange the order during a live workout without altering the underlying template.