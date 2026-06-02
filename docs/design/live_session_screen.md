# Live Session Screen — Design

## Problem

The app currently has three tabs (Plan, Explore, History) but **no surface where the user actually does a workout**. The plan is presented read-only; the structured data model already has independent `workoutSessions` and `sessionExercises` tables intended for ad-hoc mid-workout changes, but nothing in the UI creates or mutates them.

As a result the user reverted to copying the base plan into a plain notepad and updating it manually mid-session. The notepad is filling the missing UI: a mutable copy of today's plan they can scribble on without the app fighting them.

Specific pain points reported:
- Need to update / remove / reorder exercises mid-session.
- The prescribed plan is enforced as the only option, instead of being the starting point for that session.

## Goals

1. Replace the notepad. The session screen must be at least as fast and as flexible as plain text.
2. Keep the plan a starting suggestion, not a prison.
3. Capture structured session data as a *consequence* of editing, not a precondition.
4. Use Gemma 4 as an accelerator for unstructured → structured editing, never as the only path.

## Non-goals (for MVP)

- Rich history / progress / analytics views.
- Voice input (explicitly ruled out).
- Promoting structural session changes back into the template (parked entirely — revisit when the UX is proven).
- Modelling Block / Tier / Training Max as first-class entities (parked — prescriptions stay pre-baked in `templateExercises` for now).
- Cardio / duration / distance handling.

## Domain language

See `CONTEXT.md` for the full glossary. Key terms used below:

- **Program** (user-facing label: "Plan") — full training cycle of **Program Weeks** grouped into **Blocks**.
- **Block** — multi-week phase inside a Program (e.g., Volume / Strength / Peak / Deload) that defines the prescription *policy*.
- **Program Week** — one numbered week, belonging to one Block, holding **Workout Templates**.
- **Workout Template** — prescription for a single day inside a Program Week.
- **Template Exercise** — one prescribed slot inside a Workout Template.
- **Tier** (T1/T2/T3) — classification on a Template Exercise determining which Block-level prescription applies.
- **Session** — a real instance of doing a workout. Forked from a Workout Template; never mutates the template.
- **Session Exercise** — one exercise actually attempted inside a Session.
- **Set** — a single (weight, reps) pair the user actually performed. A Set exists only after being logged.
- **Superset** — two or more linked Template/Session Exercises sharing a group identifier.
- **AMRAP** — "as many reps as possible" target, encoded as `max_reps = -1`.

## Navigation

Three tabs:

| Tab | Role |
|---|---|
| **Today** | Live Session — primary surface for executing a workout. |
| **Plan** | Browse the Program: Weeks → Days → Exercises. Tap a Day → "Use as today's session." |
| **History** | List of past Sessions (read-only by default, with explicit Edit). |

The current static Plan screen (`WorkoutPlanScreen` / `WorkoutPlanData.kt`) is retired — execution moves to **Today**, reference/browsing moves to **Plan** (formerly Explore).

The existing "Ask about this plan" chat FAB and `WorkoutAssistantSkills.kt` skills are folded into Today's bottom NL command bar. No separate chat surface.

Internal/code term is **Program**; the user-facing tab label is "Plan."

## Today screen

### On open (step 1 — minimal flow)

- If there's an **in-progress** (not-yet-ended) Session for today: resume it.
- Otherwise: show the **picker**. User picks a Workout Template from the current Program; app forks on selection.
- **No guessing in step 1.** "Guess next session-day from most recent ended Session" is deferred until after the screen has been used in anger — premature heuristics tend to be wrong and annoying.
- "Fork" semantics (eager materialization): when a Session is forked from a Template, the app creates one `sessionExercise` row per `templateExercise`. No `Set` rows exist until the user logs them. All subsequent ops (log, swap, reorder, add, remove) mutate the session rows and the new `sets` table. The Template is never touched.

"In-progress for today" = `workoutSessions.ended_at_utc == null` AND `started_at_utc` falls within today's local calendar day (device TZ at query time).

### Stale-session cleanup (deferred)

Deferred until after step 1 has been used. The original rules — delete in-progress older than today with zero Sets, auto-end others at `max(set.logged_at_utc)` — still stand when implemented; they just don't run during step 1. Cost of deferral: stranded in-progress Session rows from missed workouts. Invisible to the user because Today filters by today's local calendar day.

### Header

```
◀  Week 3 · Day A — Squat / Push / Glute   ▶
```

- Date / template label tappable → small picker for current-week day selection.
- `◀` / `▶` step through prior / next session-days (mostly for sanity checks — actual history browsing happens in the History tab).

### Body — cards

Each `sessionExercise` renders as a card with:

- **Header:** exercise name, **Tier** chip (`T1` / `T2` / `T3`, read by parsing `group_id` for now), prescription summary (target sets × target rep range × target weight or `%TM`), and a **"per side"** chip if the underlying `exercise.is_unilateral`.
- **Reference rows:**
  - Target rows from the Template Exercise (e.g., `4 × 6–8 @ 100–110kg`). Read-only display.
  - **Last performed Set** (this Session → else most recent prior Session for this Exercise). Read-only display.
- **Logged Set rows:** each shows `weight × reps`, tappable to edit, long-press for delete.
- **`+ Add Set`** button on the card. Defaults for the new Set:
  1. Last logged Set in this Session Exercise, else
  2. Most recent logged Set across history for this Exercise, else
  3. Prescription targets, else
  4. Empty.
- **AMRAP marker:** if the prescription marks the last set as AMRAP, that slot displays an `AMRAP` badge. When logging an AMRAP set, the weight cell is prefilled per the rule above, the reps cell is empty and highlighted.

Card-level gestures:
- **Long-press → drag** to reorder.
- **Swipe-left → remove** with a snackbar undo (soft-delete inside the snackbar window so undo restores logged Sets too).
- **Tap a card** to mark it "focused" (used as the tiebreaker for NL targeting).
- **Long-press menu** includes "Unlink from superset" if the card has a `group_id`.

Footer:
- **`+ Add exercise`** — manual picker, drops a new `sessionExercise` at the end (or wherever NL placed it).
- **End Session** — hard end (see below).

### Pair Band (Supersets)

When two or more cards share a `group_id`, a **Pair Band** widget renders above them — a single quick-log row for the next round across all linked exercises:

```
┌─────────────────────────────────────────┐
│  ROUND 3                                │
│  Bench Press     [105] × [ 8] ↻         │
│  Pendlay Row     [ 75] × [10] ↻         │
│                              [✓ log]    │
└─────────────────────────────────────────┘
```

- Fields prefill per the same defaults rule as `+ Add Set` above.
- `↻` per-row swaps the prefill to prescription targets instead of carryover.
- `[✓ log]` appends one Set to each linked `sessionExercise`; round advances; Pair Band re-renders for the next round.
- The band disappears for an exercise once its prescribed set count is exhausted; remaining linked exercises continue showing the band with their unfinished rounds. (Handles uneven set counts — e.g., T1 has 4 sets, T2 has 3.)
- A single non-supersetted card has the same widget shape, just with one row — the Pair Band is the universal "log next set" affordance.

The Pair Band is the **deterministic hot path** for logging. NL is the **expressive long tail** (log-multiple, corrections, structural edits).

### NL command bar (bottom)

Persistent input. Sends typed text to Gemma 4 with a small structured tool surface.

MVP op set:

| Op | Example trigger |
|---|---|
| `logSet(exercise, weight, reps, [setIndex])` | `"bench 100x8"` |
| `logSets(exercise, [(w,r), ...])` | `"bench 100x8x3"` |
| `swapExercise(from, to)` | `"swap dips for incline DB press"` |
| `addExercise(name, sets, reps, weight?, position?)` | `"add cable crossover 3x12 at the end"` |
| `removeExercise(name)` | `"skip flies"` |
| `reorder(name, before/after, otherName)` | `"move RDLs before squats"` |
| `addNote(targetCardOrSession, text)` | unparseable / `"165kg felt easy"` |

Explicitly **not** in MVP NL:
- `editTargets` — would be a promote-to-template operation, which is parked.
- Meta-questions ("what's prescribed Wednesday?") — Plan tab covers reference browsing.

**Targeting rule:** inference first, focus (last-tapped card) as tiebreaker. If text names a matching exercise → that card wins. Else → focused card. Else → ambiguity modal.

**Failure / confirmation cascade:**
1. Confident parse + clean targeting → apply immediately, snackbar with interpretation chip + undo.
2. Confident parse + ambiguous targeting → small disambiguation modal, then back to (1).
3. Low confidence → snackbar reads *"parsed as: …  · keep / undo"*, default = keep, fade after 4s.
4. Unparseable → text becomes a note on the focused card or the Session itself, snackbar reads *"saved as note · undo"*.

## Set semantics (foundational)

A **Set** is a (weight, reps) pair that has been *performed*. Targets from the Template Exercise are not Sets — they are prescriptions to compare against. A `sessionExercise`'s logged Set count is the number of rows in the new `sets` table for that `sessionExercise`, regardless of how many were prescribed.

This means:
- Cards display target rows from the Template as reference, distinct from logged Set rows.
- "Mark a set done" doesn't exist as a separate flag; logging weight + reps *is* marking it done.
- An exercise with zero logged Sets is not "skipped" — the user simply hasn't logged any Sets yet. After **End Session**, the difference is moot for MVP purposes (no analytics).

## Session lifecycle

- **Forked on open** (eager materialization, see above).
- **Hard end:** tapping **End Session** stamps `ended_at_utc` on the `workoutSession` row. The Session becomes read-only in History.
- **Editing after end:** History entries display read-only by default. An explicit **Edit** button on a History entry unlocks full editing. No time limit, no soft-end fuzziness.
- **One in-progress Session per day.** Ended Sessions co-exist with new in-progress ones if the user genuinely starts a second workout the same day.

### Schema changes required for step 1

1. `workoutSessions`: **drop** `date` and `duration`. **Add** `started_at_utc: number` (set at fork time) and `ended_at_utc: optional(number)` (set on hard End). "In-progress" = `ended_at_utc == null`. "Today's" = `started_at_utc` falls within today's local calendar day at query time.
2. `sessionExercises`: **drop** `actual_weights`, `actual_reps`, `duration`, `distance`. These move to the new `sets` table.
3. **New table `sets`** — see [ADR 0001](../adr/0001-sets-as-rows.md). Shape:
   ```
   sets: {
     session_exercise_id: Id<"sessionExercises">,
     exercise_id: Id<"exercises">,            // denormalised for cross-session "last performed" lookup
     weight: number,
     reps: number,
     logged_at_utc: number,
     order: number,                           // explicit; not array position
     is_amrap_attempt: optional(boolean),
   }
   .index("by_session_exercise", ["session_exercise_id"])
   .index("by_exercise_logged_at", ["exercise_id", "logged_at_utc"])
   ```
4. **Tier and superset-group stay parked as parsed `group_id` strings** — a tiny `parseTier` / `parseSupersetGroup` helper isolates the parse so the eventual split (separate `tier` and `superset_group` columns) is a one-shot replace. See CONTEXT.md's "Flagged ambiguities" — the resolution there still applies; we just defer the schema work.

## Undo

Single-action **snackbar undo** after every mutating action. ~4s window. After dismiss → committed.

- One user-facing operation = one undoable action regardless of how many DB rows it touches. `"bench 100x8x3"` undoes three Sets as one. `"swap dips for incline DB"` undoes as one swap.
- Destructive ops (remove exercise) soft-delete inside the snackbar window so undo restores logged Sets. After window → hard delete.
- No persistent undo stack; no per-card undo trail. The cards are already mutable for any longer-tail "fix it later" need.

## Special exercise types

- **AMRAP:** badge on the prescribed slot; reps cell empty and highlighted on log. NL: `"bench AMRAP 12"`.
- **Unilateral:** chip on the card (`per side`); one Set = both sides at the given weight/reps. Asymmetric loads = deferred.
- **Tier (T1/T2/T3):** chip on the card; value parsed from `group_id` for now.
- **Cardio / duration / distance:** **out of MVP scope.** Schema fields exist but no UI.

## What MVP does *not* include

- Promote-to-template prompt / scope picker.
- Block / Tier / Training Max as first-class data (still pre-baked numbers + parsed strings).
- Meta-question routing in the NL bar.
- `editTargets` NL op.
- Cardio card variant.
- Asymmetric unilateral logging.
- Multi-Session-per-day defaults.
- Cross-program scheduling / soft cursor advancement automation beyond "guess next session-day from most recent ended Session."

These are deliberate punts to keep the iteration fast on the surface that actually matters — the dominant workout flow.

## Build order

1. **Today screen** — header + cards + per-set logging (no Pair Band yet, no NL). Minimal on-open flow (resume-if-in-progress-today, else picker — no guessing, no stale cleanup yet). Manual `+ Add exercise`, swipe-remove, drag-reorder, End Session. Targets are read from `templateExercises` and displayed alongside the carryover "last performed" lookup (queried from the new `sets` table by `exercise_id` + `logged_at_utc`). Schema changes from the "Schema changes required for step 1" section land in this step. **At this point the notepad workflow is already replaceable.**

   Before step 2: add stale-session cleanup and the guess-next-session-day default for the picker, informed by actual use of step 1.
2. **Pair Band** widget on top of (1) — including the non-supersetted single-row case.
3. **NL command bar** wired to Gemma with the MVP op set + failure cascade. Snackbar interpretation chips.
4. **Plan tab refactor** — repurpose Explore as the picker / browser; retire the static Plan view.
5. **History tab polish** — read-only by default + Edit affordance for opening an ended Session for mutation.

Stop after (5). Use the app for real workouts. Decide whether the next investment is promoting changes back to the template, modelling Block / Tier / TM as proper entities, or analytics. Don't decide that until the UX has been used.
