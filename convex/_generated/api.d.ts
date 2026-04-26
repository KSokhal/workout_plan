/* eslint-disable */
/**
 * Generated `api` utility.
 *
 * THIS CODE IS AUTOMATICALLY GENERATED.
 *
 * To regenerate, run `npx convex dev`.
 * @module
 */

import type * as exercises from "../exercises.js";
import type * as programWeeks from "../programWeeks.js";
import type * as programs from "../programs.js";
import type * as seed from "../seed.js";
import type * as sessionExercises from "../sessionExercises.js";
import type * as templateExercises from "../templateExercises.js";
import type * as workoutSessions from "../workoutSessions.js";
import type * as workoutTemplates from "../workoutTemplates.js";

import type {
  ApiFromModules,
  FilterApi,
  FunctionReference,
} from "convex/server";

declare const fullApi: ApiFromModules<{
  exercises: typeof exercises;
  programWeeks: typeof programWeeks;
  programs: typeof programs;
  seed: typeof seed;
  sessionExercises: typeof sessionExercises;
  templateExercises: typeof templateExercises;
  workoutSessions: typeof workoutSessions;
  workoutTemplates: typeof workoutTemplates;
}>;

/**
 * A utility for referencing Convex functions in your app's public API.
 *
 * Usage:
 * ```js
 * const myFunctionReference = api.myModule.myFunction;
 * ```
 */
export declare const api: FilterApi<
  typeof fullApi,
  FunctionReference<any, "public">
>;

/**
 * A utility for referencing Convex functions in your app's internal API.
 *
 * Usage:
 * ```js
 * const myFunctionReference = internal.myModule.myFunction;
 * ```
 */
export declare const internal: FilterApi<
  typeof fullApi,
  FunctionReference<any, "internal">
>;

export declare const components: {};
