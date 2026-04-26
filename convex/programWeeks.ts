import { query } from "./_generated/server";
import { v } from "convex/values";

export const listByProgram = query({
  args: { programId: v.id("programs") },
  handler: async (ctx, args) => {
    return await ctx.db
      .query("programWeeks")
      .withIndex("by_program", (q) => q.eq("program_id", args.programId))
      .collect();
  },
});

export const get = query({
  args: { id: v.id("programWeeks") },
  handler: async (ctx, args) => {
    return await ctx.db.get(args.id);
  },
});
