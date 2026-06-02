# Workout Trainer

Native Android app for following structured strength-training programs. Users do **Sessions** against a **Program** they've authored; the app prescribes targets and records what actually happened.

## Language

**Program**:
A full training cycle made up of ordered **Program Weeks**, grouped into **Blocks** (e.g., a 21-week Volume → Strength → Peak programme). The canonical domain term in code and docs.
_User-facing alias_: "Plan" (used as the tab label and in conversational UI copy).
_Avoid in code_: plan, cycle, block (as a synonym for Program)

**Block**:
A multi-week phase inside a **Program** that defines the prescription *policy*: target rep range, working-set counts, %TM intensity range per **Tier**, rest periods, and focus (e.g., Volume, Strength, Peak, Deload). Each **Program Week** belongs to exactly one Block. Concrete prescriptions for a session are computed from the Block × Tier × user's **Training Max** — not stored per-exercise.
_Avoid_: phase, mesocycle, cycle

**Program Week**:
One numbered week inside a **Program**, belonging to one **Block**, containing **Workout Templates** for some days of the week.
_Avoid_: week-plan

**Workout Template**:
The prescription for a single day inside a **Program Week** — the exercises, target sets, and target reps/weight the user is meant to do. A day with no Workout Template is a rest day.
_Avoid_: day plan, workout, template-day

**Template Exercise**:
A prescribed slot inside a **Workout Template**: the **Exercise**, its **Tier**, its position/order, and any **Superset** grouping. Concrete numbers (sets, reps, target weight) are derived from the **Block** the slot's **Program Week** belongs to — not stored on the Template Exercise itself.
_Avoid_: prescribed exercise, planned exercise

**Tier**:
A classification on a **Template Exercise** that determines which Block-level prescription applies to it. **T1** = primary compound lift (Block defines %TM, sets, reps, rest); **T2** = secondary strength accessory, supersetted within T1 rest; **T3** = hypertrophy / isolation work.
_Avoid_: category, slot, type

**Training Max**:
A per-**Exercise** working maximum the user keeps for primary lifts, used as the basis for computing **T1** target weights via Block %TM. Typically ~90% of true 1RM. Abbreviated **TM**.
_Avoid_: 1RM, working max, e1RM

**Exercise**:
A movement in the central catalogue (e.g., "Barbell Bench Press"), independent of any program.
_Avoid_: lift, movement

**Session**:
A real instance of a user doing a workout on a specific date, optionally linked to a **Workout Template**. Forked from the template so edits in the Session never mutate the template.
_Avoid_: workout instance, execution, log entry (for the whole thing)

**Session Exercise**:
An exercise actually performed inside a **Session** — holds the **Set**s the user logged, in the order performed.
_Avoid_: executed exercise, performed exercise

**Set**:
A single (weight, reps) pair the user actually performed. A Set exists in a **Session Exercise** only after it has been logged with real weight and reps. Targets from the **Template Exercise** are not Sets — they are prescriptions to compare against.
_Avoid_: rep, attempt, work set (as a synonym)

**Superset**:
Two or more **Template Exercises** (or **Session Exercises**) sharing a group identifier, intended to be performed back-to-back.
_Avoid_: pair, circuit

**AMRAP**:
"As Many Reps As Possible" — a target on a **Template Exercise** indicating the user should push the final set to failure. Represented in data by a target `max_reps` of `-1`.
_Avoid_: max set, failure set

## Relationships

- A **Program** has many ordered **Program Weeks**, partitioned into **Blocks**
- A **Block** spans a contiguous range of **Program Weeks** within one **Program**
- A **Program Week** belongs to exactly one **Block**
- A **Program Week** has zero or more **Workout Templates**, at most one per weekday
- A **Workout Template** has many **Template Exercises**
- A **Template Exercise** references one **Exercise**
- A **Session** optionally references the **Workout Template** it was forked from
- A **Session** has many **Session Exercises**
- A **Session Exercise** references one **Exercise** and holds zero or more **Set**s

## Example dialogue

> **Dev:** "When the user taps an exercise card and types `bench 100x8`, does that update the **Template Exercise** or the **Session Exercise**?"
> **Designer:** "The **Session Exercise** — and it appends one **Set** of (100, 8) to it. The **Template Exercise** is the prescription; it doesn't change unless we explicitly promote the change back."

> **Dev:** "What if there is no logged **Set** for an exercise the template prescribes three for?"
> **Designer:** "Then the user just didn't do it. The card shows three target rows from the **Template Exercise** for reference, but only logged **Set**s count."

## Flagged ambiguities

- "set" was used loosely to mean both "a target on the template" and "an actual performed set" — resolved: a **Set** only exists when actually performed; targets live on the **Template Exercise** and are not Sets.
- "block" was used in code/docs to mean **Program** (a "6-Week Hypertrophy Block") — resolved: a **Block** is a phase *inside* a Program, not the Program itself. Multiple Blocks form a Program.
- "prescription" lives in two places in the current code: numeric fields on `templateExercises` (sets / min_reps / max_reps / weights) *and* in `programWeeks.notes` strings like `"Block: Volume | T1 Intensity: 65%"`. These are duplicative and partly inconsistent — the canonical source should be the **Block** + **Tier** + **Training Max** for computed numbers, with `templateExercises` carrying only the things that vary per slot (Exercise, Tier, order, Superset group, slot-specific overrides).
- "T1/T2/T3" appear in `templateExercises.group_id` strings (e.g., `"superset_t1"`), conflating **Tier** with **Superset** group identity — these are different concepts and should be separate fields.
