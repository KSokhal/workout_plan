# Handover — Workout App UX Rework

## What was decided

The current app failed the user (they reverted to a plain notepad). We grilled through the design and produced two new docs:

- `docs/design/live_session_screen.md` — full design for the new **Today** screen and supporting changes.
- `CONTEXT.md` — domain glossary (Program, Block, Tier, Training Max, Session, Set, etc.) with the schema's current ambiguities flagged.

Read both before continuing.

## Headline decisions

1. **New screen "Today"** is the primary surface. The current static Plan tab is retired.
2. **Navigation:** three tabs — **Today / Plan / History**. "Plan" is the user-facing label for what code calls **Program** (Explore tab, renamed). The chat FAB and `WorkoutAssistantSkills.kt` skills fold into Today's bottom NL bar.
3. **Set definition:** a Set is a `(weight, reps)` pair that has been *performed*. Targets from the Template are not Sets. Logging weight + reps *is* marking the set done.
4. **Session fork on open** (eager materialization): on screen open, copy every `templateExercise` into a `sessionExercise` row with empty `actual_weights / actual_reps`. All edits live on the session rows. Template is never mutated.
5. **Prescription stays pre-baked** in `templateExercises` for now. Block, Tier, and Training Max are *not* modelled as first-class entities — they remain awkward strings (`programWeeks.notes` like `"Block: Volume | T1 Intensity: 65%"`, `templateExercises.group_id` like `"superset_t1"`) until the UX is proven. This is a deliberate punt.
6. **Picker each time:** user picks which Template to do today. App guesses the next session-day from the most recent ended Session as a default; user overrides.
7. **Supersets:** rendered as **separate linked cards** with a **Pair Band** widget above them — a single quick-log row that commits one Set to each linked exercise in one tap. Pair Band is the deterministic hot path; NL bar is the expressive long tail.
8. **Hard End Session:** tapping End stamps `ended_at` and locks the Session read-only in History. Explicit **Edit** button on a History entry unlocks editing. Schema addition needed: `ended_at: number` on `workoutSessions`.
9. **Snackbar undo only.** Single-action, ~4s window. One user-facing operation = one undoable action. Destructive ops soft-delete inside the window.
10. **NL command bar MVP ops:** `logSet`, `logSets`, `swapExercise`, `addExercise`, `removeExercise`, `reorder`, `addNote`. Explicitly excluded: `editTargets` (would be promotion), meta-questions (Plan tab covers reference).
11. **NL failure cascade:** confident parse → apply + snackbar with interpretation chip + undo. Ambiguous → modal disambiguator. Unparseable → save as note + snackbar. NL targeting: inference first, focused card as tiebreaker.
12. **AMRAP** = badge + open reps cell. **Unilateral** = `per side` chip, one Set = both sides. **Cardio** = out of MVP scope. **Tier** = chip on card, parsed from `group_id` for now.

## What is parked (do not implement)

- Promote-to-template prompt / scope picker. Parked entirely.
- Modelling Block / Tier / Training Max as first-class data.
- Meta-question routing in the NL bar.
- `editTargets` NL op.
- Cardio / duration / distance UI.
- Asymmetric unilateral loading.
- Persistent undo stack, per-card undo trail.
- Analytics / progress views.

## Build order

See "Build order" section in `docs/design/live_session_screen.md`. The first three steps (Today screen → Pair Band → NL bar) cover the MVP; the next two (Plan refactor, History polish) round out the navigation rework.

## Context the next session needs

- **Schema:** `convex/schema.ts` is the source of truth for the data model. Note that several domain concepts (Block, Tier, Training Max, AMRAP-as-flag) leak into string fields rather than having proper columns. The design intentionally tolerates this for MVP.
- **Existing surfaces:** `app/src/main/java/com/workout/workout_trainer/WorkoutTrainerApp.kt` defines the current three-tab structure. `WorkoutPlanScreen` + `WorkoutPlanData.kt` are the static Plan view being retired. `ProgramExplorerScreen.kt` is the Explore tab being renamed to Plan. `HistoryScreen.kt` needs read-only / Edit affordance work.
- **Gemma integration:** `LiteRtLmWorkoutAssistant.kt` is the current model interface; `WorkoutAssistantSkills.kt` is the deterministic skill router. The NL command bar reuses the model interface but with a new tool-call surface scoped to the MVP op set above.
- **Reference plan:** `training_plan.html` is the user's actual training plan in its source form — useful for understanding what Block, Tier, AMRAP, and supersets look like in practice (especially lines 280–340 where Blocks and Tier semantics are spelled out).
- **User priorities (cross-cutting):**
  - Speed and ease of use above everything else. "Just get on with it."
  - Gemma is a power-up, never a single point of failure. Every NL capability has a touch equivalent.
  - Voice input is explicitly out.
  - Logging / history is low priority "for now" — don't over-invest until the user asks.
  - Iterate on the UX before investing in schema cleanup or analytics.

## Prompt to start the next session

> I'm continuing UX work on my workout app. The full design is in `docs/design/live_session_screen.md` and the domain glossary is in `CONTEXT.md`. The handover summary is in `docs/design/HANDOVER.md`.
>
> Load the `grill-with-docs` skill so we can keep stress-testing decisions against the existing domain model and update `CONTEXT.md` / ADRs inline as we go.
>
> Start by reading those three documents in full. Don't propose changes to the parked decisions — they were deliberate trade-offs to keep the iteration cycle short.
>
> When you've read them, tell me which step from the build order you think we should start on and what you'd need from me to begin. Don't write code yet.
