# Assistant Architecture Findings

## Problem Observed

The first assistant implementation injected the entire workout plan into LiteRT-LM as a single long `systemInstruction` and kept one stateful conversation alive across turns.

That caused prompt growth on every message and produced token limit failures such as:

- `max tokens allowed 6169 >= 4096`

Even though Gemma 4 E2B can support larger contexts in some runtimes, the practical on-device Android setup here still benefits from keeping prompts compact and bounded.

## LiteRT-LM And Gemma 4 Findings

From the official LiteRT-LM and Gemma 4 docs:

- LiteRT-LM Android supports stateful conversations, system prompts, tools, and constrained decoding.
- Gemma 4 supports function calling and native system instructions.
- The LiteRT Community model card for `gemma-4-E2B-it-litert-lm` documents up to `32k` context support in LiteRT-LM.

Important architectural takeaway:

- Supporting larger context does not mean "put the whole app state into the prompt every turn" is the best design.

## What Google AI Edge Gallery Does

The Google AI Edge Gallery "Agent Skills" feature is the most relevant reference implementation.

### Core pattern

Gallery does **not** inject every skill's full instructions into the initial prompt.

Instead it uses this pattern:

1. Keep the base system prompt small.
2. Append only the available skill names and short descriptions.
3. Let the model select a relevant skill.
4. Load the chosen skill's full instructions on demand.
5. Execute work through deterministic tools like `load_skill`, `run_js`, and `run_intent`.

Relevant source references:

- `skills/README.md`
- `Android/.../customtasks/agentchat/AgentChatTaskModule.kt`
- `Android/.../customtasks/agentchat/AgentTools.kt`
- `Android/.../customtasks/agentchat/SkillManagerViewModel.kt`

### Why that matters

This pattern keeps initial prompts small and moves detailed context loading to the moment it is actually needed.

### Gallery also shows two different agent styles

1. **Agent Skills**
   - flexible
   - skill catalog + on-demand loading
   - can dispatch to JS or native intents

2. **Mobile Actions**
   - narrow typed tools
   - deterministic native execution
   - better for structured app actions

For a fixed workout-plan app, the Mobile Actions style of deterministic execution is a better fit than Gallery's JS skill runtime.

## Architectural Decision For This App

This app now uses a **Gallery-inspired but simpler** architecture:

1. Small static system prompt
2. Built-in local workout skills
3. Deterministic Kotlin routing and context loading
4. Fresh LiteRT-LM conversation per question
5. Deterministic calculator handling for clear `weight x reps` requests

This keeps the useful idea from Gallery:

- modular skills
- on-demand context
- compact prompts

Without adopting the parts that are unnecessary for this app:

- remote/community skill loading
- hidden WebView JS execution
- arbitrary native intent execution

## Why Deterministic Local Skills Won Here

The workout plan is:

- a single fixed dataset
- already modeled as structured Kotlin data
- highly predictable in shape: days, weeks, blocks, exercises, progression, deload, calculator

Because of that, deterministic routing is a better first architecture than full tool autonomy or embedding-based RAG.

Benefits:

- lower token usage
- lower latency
- better reliability offline
- easier debugging
- no hidden execution paths

## Current Assistant Flow

### 1. Deterministic calculator short-circuit

If the user asks a clear training-max question with a pattern like:

- `bench 100kg x 8`
- `calculate TM from 140 x 5`

the app answers directly from Kotlin using the same calculator logic as the UI.

### 2. Skill routing

For all other prompts, the app maps the question onto one or more local skills such as:

- `overview`
- `day-templates`
- `exercise-rationale`
- `progression`
- `intensity-guide`
- `deload`
- `calculator`

### 3. Retrieved context assembly

The app pulls only the relevant slices of the plan, for example:

- one day card
- one exercise rationale
- one week intensity row
- the progression section

### 4. Fresh conversation

The app creates a fresh LiteRT-LM conversation for each question instead of reusing one growing chat session.

That prevents prompt-history buildup from becoming the main source of token overflow.

## Why Not Full RAG Yet

Embedding or vector RAG is not necessary yet.

It would be justified later when the app includes:

- workout logs
- user notes
- multiple plans
- nutrition records
- imported documents

For the current scope, deterministic skill routing over structured local data is simpler and more reliable.

## Why Not JS Skills Like Gallery

Gallery uses JS skills because it is a general-purpose showcase app that lets users load community skills and execute arbitrary logic in a sandboxed mobile-friendly way.

This workout app does not need that.

The data and behavior are already owned locally inside the app, so Kotlin-side routing and retrieval are the cleaner solution.

## Resulting Tradeoff

### What improved

- prompt size is much smaller
- token overflow risk is dramatically reduced
- calculator answers are exact
- plan answers are grounded in the relevant section only
- the assistant is easier to reason about and maintain

### What we intentionally gave up

- full multi-turn accumulating memory inside the model conversation

The UI still shows chat history, but model inference is intentionally bounded per turn.

If richer follow-up handling is needed later, the next step should be a tiny rolling summary or selected prior-turn carryover, not restoring a large ever-growing conversation.

## Files Implementing The New Design

- `app/src/main/java/com/workout/workout_trainer/WorkoutAssistantSkills.kt`
- `app/src/main/java/com/workout/workout_trainer/LiteRtLmWorkoutAssistant.kt`
- `app/src/main/java/com/workout/workout_trainer/WorkoutViewModel.kt`

## Summary

The best architectural decision for this app is:

- **skills architecture, yes**
- **full-plan prompt stuffing, no**
- **deterministic local routing, yes**
- **fresh bounded LiteRT-LM turns, yes**
- **JS/WebView skill runtime, no for this app right now**

This mirrors the most important lesson from Google AI Edge Gallery: keep the initial prompt small, load detailed capability context only when needed, and let deterministic app code do the structured parts.
