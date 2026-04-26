import { query, action } from "./_generated/server";
import { v } from "convex/values";

export const list = query({
  args: {},
  handler: async (ctx) => {
    return await ctx.db.query("workoutSessions").order("desc").collect();
  },
});

export const listByDateRange = query({
  args: { startDate: v.number(), endDate: v.number() },
  handler: async (ctx, args) => {
    const all = await ctx.db.query("workoutSessions").collect();
    return all.filter(
      (s) => s.date >= args.startDate && s.date <= args.endDate
    );
  },
});

export const listByTemplate = query({
  args: { workoutTemplateId: v.id("workoutTemplates") },
  handler: async (ctx, args) => {
    const all = await ctx.db.query("workoutSessions").collect();
    return all.filter(
      (s) => s.workout_template_id === args.workoutTemplateId
    );
  },
});

export const get = query({
  args: { id: v.id("workoutSessions") },
  handler: async (ctx, args) => {
    return await ctx.db.get(args.id);
  },
});

export const getFull = query({
  args: { id: v.id("workoutSessions") },
  handler: async (ctx, args) => {
    const session = await ctx.db.get(args.id);
    if (!session) return null;

    const sessionExercises = await ctx.db
      .query("sessionExercises")
      .withIndex("by_session", (q) =>
        q.eq("workout_session_id", args.id)
      )
      .collect();

    const exercisesWithDetails = await Promise.all(
      sessionExercises.map(async (se) => {
        const exercise = await ctx.db.get(se.exercise_id);
        return { ...se, exercise };
      })
    );

    return { ...session, exercises: exercisesWithDetails };
  },
});

export const getStats = action({
  args: { startDate: v.number(), endDate: v.number() },
  handler: async (ctx, args) => {
    const sessions = await ctx.runQuery("workoutSessions:listByDateRange", {
      startDate: args.startDate,
      endDate: args.endDate,
    });

    const totalWorkouts = sessions.length;
    const totalDuration = sessions.reduce(
      (sum, s) => sum + (s.duration ?? 0),
      0
    );

    return {
      totalWorkouts,
      totalDuration,
      averageDuration: totalWorkouts > 0 ? totalDuration / totalWorkouts : 0,
    };
  },
});
