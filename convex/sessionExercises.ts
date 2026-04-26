import { query } from "./_generated/server";
import { v } from "convex/values";

export const listBySession = query({
  args: { workoutSessionId: v.id("workoutSessions") },
  handler: async (ctx, args) => {
    return await ctx.db
      .query("sessionExercises")
      .withIndex("by_session", (q) =>
        q.eq("workout_session_id", args.workoutSessionId)
      )
      .collect();
  },
});

export const listFullBySession = query({
  args: { workoutSessionId: v.id("workoutSessions") },
  handler: async (ctx, args) => {
    const sessionExercises = await ctx.db
      .query("sessionExercises")
      .withIndex("by_session", (q) =>
        q.eq("workout_session_id", args.workoutSessionId)
      )
      .collect();

    const results = await Promise.all(
      sessionExercises.map(async (se) => {
        const exercise = await ctx.db.get(se.exercise_id);
        return { ...se, exercise };
      })
    );

    return results;
  },
});

export const get = query({
  args: { id: v.id("sessionExercises") },
  handler: async (ctx, args) => {
    return await ctx.db.get(args.id);
  },
});
