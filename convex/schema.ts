import { defineSchema, defineTable } from "convex/server";
import { v } from "convex/values";

export default defineSchema({
  programs: defineTable({
    name: v.string(),
    description: v.optional(v.string()),
    created_at: v.optional(v.number()),
    updated_at: v.optional(v.number()),
  }),
  programWeeks: defineTable({
    program_id: v.id("programs"),
    week_number: v.number(),
    notes: v.optional(v.string()),
  }).index("by_program", ["program_id"]),
  workoutTemplates: defineTable({
    program_week_id: v.id("programWeeks"),
    day_of_week: v.number(),
    name: v.string(),
    notes: v.optional(v.string()),
  }).index("by_week", ["program_week_id"]),
  templateExercises: defineTable({
    workout_template_id: v.id("workoutTemplates"),
    exercise_id: v.id("exercises"),
    group_id: v.optional(v.string()),
    min_weight: v.optional(v.number()),
    max_weight: v.optional(v.number()),
    min_reps: v.optional(v.number()),
    max_reps: v.optional(v.number()),
    sets: v.optional(v.number()),
    duration: v.optional(v.number()),
    distance: v.optional(v.number()),
    order: v.number(),
    notes: v.optional(v.string()),
  }).index("by_template", ["workout_template_id"]),
  exercises: defineTable({
    name: v.string(),
    main_body_part: v.string(),
    other_body_parts: v.optional(v.array(v.string())),
    equipment: v.string(),
    is_unilateral: v.optional(v.boolean()),
    notes: v.optional(v.string()),
  }),
  workoutSessions: defineTable({
    workout_template_id: v.optional(v.id("workoutTemplates")),
    date: v.number(),
    duration: v.optional(v.number()),
    notes: v.optional(v.string()),
  }),
  sessionExercises: defineTable({
    workout_session_id: v.id("workoutSessions"),
    exercise_id: v.id("exercises"),
    group_id: v.optional(v.string()),
    actual_weights: v.array(v.number()),
    actual_reps: v.array(v.number()),
    duration: v.optional(v.array(v.number())),
    distance: v.optional(v.array(v.number())),
    order: v.number(),
    notes: v.optional(v.string()),
  }).index("by_session", ["workout_session_id"])
});