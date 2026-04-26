import { mutation } from "./_generated/server";
import { v } from "convex/values";
// @ts-ignore
import data from "./workout_seed.json";

function removeNulls(obj: any) {
  return Object.fromEntries(Object.entries(obj).filter(([_, v]) => v !== null));
}

export const run = mutation({
  args: {},
  handler: async (ctx) => {
    // 0. Clear existing data
    const sessionExercises = await ctx.db.query("sessionExercises").collect();
    for (const se of sessionExercises) await ctx.db.delete(se._id);

    const workoutSessions = await ctx.db.query("workoutSessions").collect();
    for (const ws of workoutSessions) await ctx.db.delete(ws._id);

    const templateExercises = await ctx.db.query("templateExercises").collect();
    for (const te of templateExercises) await ctx.db.delete(te._id);

    const workoutTemplates = await ctx.db.query("workoutTemplates").collect();
    for (const wt of workoutTemplates) await ctx.db.delete(wt._id);

    const programWeeks = await ctx.db.query("programWeeks").collect();
    for (const pw of programWeeks) await ctx.db.delete(pw._id);

    const programs = await ctx.db.query("programs").collect();
    for (const p of programs) await ctx.db.delete(p._id);

    const exercises = await ctx.db.query("exercises").collect();
    for (const ex of exercises) await ctx.db.delete(ex._id);

    // Map of fake string IDs to real Convex IDs
    const idMap = new Map<string, any>();
    
    // 1. Insert Exercises
    for (const ex of data.exercises) {
      const doc = removeNulls({ ...ex });
      const oldId = doc.id;
      delete doc.id;
      const newId = await ctx.db.insert("exercises", doc);
      idMap.set(oldId, newId);
    }
    
    // 2. Insert Programs
    for (const p of data.programs) {
      const doc = removeNulls({ ...p });
      const oldId = doc.id;
      delete doc.id;
      const newId = await ctx.db.insert("programs", doc);
      idMap.set(oldId, newId);
    }
    
    // 3. Insert Program Weeks
    for (const pw of data.program_weeks) {
      const doc = removeNulls({ ...pw });
      const oldId = doc.id;
      delete doc.id;
      doc.program_id = idMap.get(doc.program_id);
      const newId = await ctx.db.insert("programWeeks", doc);
      idMap.set(oldId, newId);
    }
    
    // 4. Insert Workout Templates
    for (const wt of data.workout_templates) {
      const doc = removeNulls({ ...wt });
      const oldId = doc.id;
      delete doc.id;
      doc.program_week_id = idMap.get(doc.program_week_id);
      const newId = await ctx.db.insert("workoutTemplates", doc);
      idMap.set(oldId, newId);
    }
    
    // 5. Insert Template Exercises
    for (const te of data.template_exercises) {
      const doc = removeNulls({ ...te });
      delete doc.id;
      doc.workout_template_id = idMap.get(doc.workout_template_id);
      doc.exercise_id = idMap.get(doc.exercise_id);
      await ctx.db.insert("templateExercises", doc);
    }

    return { success: true };
  }
});
