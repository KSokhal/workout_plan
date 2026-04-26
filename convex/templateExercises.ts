import { query } from "./_generated/server";
import { v } from "convex/values";

export const listByTemplate = query({
  args: { workoutTemplateId: v.id("workoutTemplates") },
  handler: async (ctx, args) => {
    return await ctx.db
      .query("templateExercises")
      .withIndex("by_template", (q) =>
        q.eq("workout_template_id", args.workoutTemplateId)
      )
      .order("asc")
      .collect();
  },
});

export const listFullByTemplate = query({
  args: { workoutTemplateId: v.id("workoutTemplates") },
  handler: async (ctx, args) => {
    const templateExercises = await ctx.db
      .query("templateExercises")
      .withIndex("by_template", (q) =>
        q.eq("workout_template_id", args.workoutTemplateId)
      )
      .collect();

    const results = await Promise.all(
      templateExercises.map(async (te) => {
        const exercise = await ctx.db.get(te.exercise_id);
        return { ...te, exercise };
      })
    );

    return results;
  },
});

export const get = query({
  args: { id: v.id("templateExercises") },
  handler: async (ctx, args) => {
    return await ctx.db.get(args.id);
  },
});
