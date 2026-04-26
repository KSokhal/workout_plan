import { query } from "./_generated/server";
import { v } from "convex/values";

export const listByWeek = query({
  args: { programWeekId: v.id("programWeeks") },
  handler: async (ctx, args) => {
    return await ctx.db
      .query("workoutTemplates")
      .withIndex("by_week", (q) => q.eq("program_week_id", args.programWeekId))
      .collect();
  },
});

export const get = query({
  args: { id: v.id("workoutTemplates") },
  handler: async (ctx, args) => {
    return await ctx.db.get(args.id);
  },
});

export const getFull = query({
  args: { id: v.id("workoutTemplates") },
  handler: async (ctx, args) => {
    const template = await ctx.db.get(args.id);
    if (!template) return null;

    const exercises = await ctx.db
      .query("templateExercises")
      .withIndex("by_template", (q) => q.eq("workout_template_id", args.id))
      .collect();

    const exercisesWithDetails = await Promise.all(
      exercises.map(async (ex) => {
        const exercise = await ctx.db.get(ex.exercise_id);
        return { ...ex, exercise };
      })
    );

    return { ...template, exercises: exercisesWithDetails };
  },
});
