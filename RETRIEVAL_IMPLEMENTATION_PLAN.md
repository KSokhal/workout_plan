# Retrieval Implementation Plan

## Status

This document describes a future implementation plan only.

No retrieval rewrite is included by this document itself.

## Goal

Replace the current brittle query-routing approach with a retrieval architecture that is:

- more tolerant of natural phrasing
- still fully offline
- still lightweight on Android
- still bounded in prompt size
- easy to debug and extend later

## Non-Goals

- do not add a second embedding model in the first pass
- do not introduce vector storage in the first pass
- do not replace Gemma 4 as the generation model
- do not change the workout-plan UI itself

## Target Architecture

The target design is a three-layer pipeline:

1. deterministic exact-answer layer
2. metadata-aware lexical retrieval layer
3. Gemma 4 synthesis layer

## High-Level Flow

1. User asks a question.
2. Normalize the query and expand aliases.
3. Check if the question can be answered deterministically.
4. If yes, answer directly from Kotlin.
5. If no, run lexical retrieval over chunked plan content.
6. Build a compact context from top retrieved chunks.
7. Send only that context to Gemma 4 in a fresh LiteRT-LM conversation.

## Phase 1: Introduce Search Chunks

Create a structured searchable representation of the workout plan.

### New model

Add a chunk type similar to:

- `SearchChunk`
- `ChunkType`
- metadata fields

Suggested chunk fields:

- `id`
- `type`
- `title`
- `body`
- `keywords`
- `dayCode`
- `blockNumber`
- `weekNumber`
- `exerciseName`
- `muscleGroup`
- `aliases`

### Chunk sources

Build chunks from:

- overview
- each block
- each day
- each phase
- each exercise
- each exercise rationale
- each muscle coverage card
- each progression card
- each intensity row
- deload section
- calculator rules

## Phase 2: Add Domain Aliases And Metadata

Add normalization and alias expansion for workout vocabulary.

Examples:

- `pec`, `pecs` -> `chest`
- `ohp` -> `overhead press`
- `lats` -> `latissimus dorsi`
- `hammies` -> `hamstring`
- `pullup`, `pull-up` -> `pull up`

This should happen before deterministic checks and before retrieval.

## Phase 3: Deterministic Exact-Answer Layer

Add a service that answers questions that should not rely on the LLM.

### First deterministic categories

- calculator questions
- count questions
- list questions
- exact day lookups
- exact week / block lookups
- direct exercise lookups

### Examples

- `bench 100kg x 8`
- `how many chest exercises does it have`
- `which day has dips`
- `what happens in week 14`

### Important design decision

The code must define what each aggregate question means.

Example still to decide:

- should `how many chest exercises` count direct chest exercises only, or every movement that contributes to chest coverage?

Recommended initial definition:

- count direct chest exercises from the actual session templates only

## Phase 4: Add Lexical Retrieval Backend

Use SQLite FTS5 / BM25 as the first real retrieval layer.

### Why FTS5

- local and offline
- strong exact recall
- mature SQLite support
- lightweight compared with vector retrieval
- good enough for the current single-plan scope

### Retrieval inputs

- normalized query
- alias-expanded tokens
- optional metadata hints derived from the query

### Retrieval outputs

- top matching chunks
- ranked by lexical relevance
- optionally boosted by metadata matches

### Implementation note

The app can start with a simple in-memory chunk store if needed, but the intended stable backend is SQLite FTS5.

## Phase 5: Replace Current Routing With Retrieval-Driven Context

Replace the current query-to-skill detection logic with retrieval-driven context assembly.

The new prompt builder should:

- identify any deterministic answer first
- otherwise retrieve top 3-5 chunks
- derive a compact answer context from those chunks
- preserve a small system prompt
- use a fresh LiteRT-LM conversation per turn

The current bounded-turn design should remain.

## Phase 6: Evaluation Set

Create a small regression set of real prompts.

Suggested starter set:

- `how many chest exercises does it have`
- `what chest work is in this plan`
- `which exercises train rear delts`
- `which day has dips`
- `what happens in week 14`
- `why pull-ups instead of pulldowns`
- `how do I progress bench`
- `bench 100kg x 8`
- `how is hamstring work covered`

This set should be used to check retrieval quality after each iteration.

## Phase 7: Optional Future Hybrid Retrieval

Only if lexical retrieval still misses too many natural-language queries, add:

- a local embedding model
- vector retrieval
- hybrid BM25 + vector fusion using RRF

This should be treated as a later phase, not the first implementation step.

## Suggested File Responsibilities

Potential future files:

- `WorkoutSearchChunk.kt`
- `WorkoutKnowledgeIndex.kt`
- `WorkoutDeterministicAnswers.kt`
- `WorkoutRetriever.kt`
- `WorkoutQueryNormalizer.kt`

Existing files likely to change later:

- `app/src/main/java/com/workout/workout_trainer/WorkoutAssistantSkills.kt`
- `app/src/main/java/com/workout/workout_trainer/LiteRtLmWorkoutAssistant.kt`
- `app/src/main/java/com/workout/workout_trainer/WorkoutViewModel.kt`

## Acceptance Criteria

The retrieval rewrite is successful when:

- natural phrasing no longer depends on narrow regex routing
- exact and aggregate questions are answered deterministically when appropriate
- retrieved context stays compact
- Gemma answers remain grounded to the plan
- token-overflow behavior does not return
- the solution stays fully offline and lightweight

## Risks

- ambiguous aggregate definitions can still create inconsistent answers if not defined clearly
- poor chunk design can make even good retrieval behave badly
- alias coverage needs to be curated for workout vocabulary
- mixing too much deterministic logic into the LLM layer will recreate fragility

## Recommendation For Pickup Later

If this work is resumed later, implement in this order:

1. define aggregate question semantics
2. add chunk schema and metadata
3. add deterministic answer service
4. add lexical retrieval backend
5. replace routing with retrieval-driven context assembly
6. evaluate with real prompt set
7. only then consider embeddings
