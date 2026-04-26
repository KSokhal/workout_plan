import { query, action } from "./_generated/server";
import { v } from "convex/values";

export const list = query({
  args: {},
  handler: async (ctx) => {
    return await ctx.db.query("exercises").collect();
  },
});

export const listByBodyPart = query({
  args: { bodyPart: v.string() },
  handler: async (ctx, args) => {
    const all = await ctx.db.query("exercises").collect();
    return all.filter(
      (e) =>
        e.main_body_part.toLowerCase().includes(args.bodyPart.toLowerCase()) ||
        (e.other_body_parts?.some((bp) =>
          bp.toLowerCase().includes(args.bodyPart.toLowerCase())
        ) ?? false)
    );
  },
});

export const listByEquipment = query({
  args: { equipment: v.string() },
  handler: async (ctx, args) => {
    const all = await ctx.db.query("exercises").collect();
    return all.filter((e) =>
      e.equipment.toLowerCase().includes(args.equipment.toLowerCase())
    );
  },
});

export const get = query({
  args: { id: v.id("exercises") },
  handler: async (ctx, args) => {
    return await ctx.db.get(args.id);
  },
});

export const search = action({
  args: { query: v.string() },
  handler: async (ctx, args) => {
    const q = args.query.toLowerCase();
    const all = await ctx.runQuery("exercises:list");
    return all.filter(
      (e) =>
        e.name.toLowerCase().includes(q) ||
        e.main_body_part.toLowerCase().includes(q) ||
        e.equipment.toLowerCase().includes(q)
    );
  },
});
