# Retrieval Research

## Context

The current assistant already fixed the original token-overflow issue by avoiding full-plan prompt stuffing and by using fresh LiteRT-LM conversations per question. However, the current routing logic is still brittle for natural phrasing because it relies too heavily on hand-written query detection.

Example failure mode:

- `how many chest exercises does it have`

This kind of question is not really a model-capability problem. It is a retrieval and interpretation problem:

- retrieval must surface the right evidence
- exact or aggregate questions should often be answered deterministically

## Constraints

- Android app
- Kotlin codebase
- on-device LiteRT-LM with Gemma 4 E2B
- fully offline
- fixed, relatively small workout-plan corpus
- low engineering overhead preferred
- must remain easy to debug and maintain

## Current Architecture Strengths And Weaknesses

### Strengths

- Prompt size is bounded.
- The model no longer carries a growing full-plan conversation.
- Calculator requests can be answered deterministically.
- The app remains fully offline and simple to operate.

### Weaknesses

- Query routing is fragile because it depends on explicit phrase matching.
- Aggregate questions such as counts and summaries are not modeled well yet.
- The app does not have a proper retrieval layer; it has routing logic with some retrieval-like behavior.
- Natural variations in phrasing can miss the relevant context even when the data exists locally.

## Research Findings

## 1. LiteRT-LM And Gemma 4

Official LiteRT-LM and Gemma 4 documentation shows:

- LiteRT-LM supports fresh conversations, system prompts, tools, and constrained decoding.
- Gemma 4 supports function calling and long-context configurations.
- Long context support does not mean full-app-state prompt stuffing is good architecture.

The practical lesson is that context should still be kept small and targeted, especially on mobile.

## 2. Google AI Edge Gallery

The Google AI Edge Gallery was the most relevant architecture reference.

Key observations:

- Gallery's Agent Skills feature does not front-load all capability details into the initial prompt.
- It keeps the base prompt small.
- It advertises compact skill descriptions first.
- It loads detailed capability context only when needed.
- It relies on deterministic tools to actually execute work.

Important takeaway for this app:

- bounded prompts and on-demand context are the right overall shape
- but Gallery's JS skill runtime is not necessary for a fixed workout-plan app

## 3. Google AI Edge RAG

Google AI Edge has supported on-device RAG on Android using:

- chunking
- local embedders
- SQLite-backed vector storage
- retrieval chains

However, the older AI Edge RAG SDK documentation is now marked deprecated in favor of the newer LiteRT and LiteRT-LM direction.

That means vector RAG is viable, but it is not the obvious lowest-friction choice for a small fixed local corpus.

## 4. EmbeddingGemma And On-Device Semantic Retrieval

EmbeddingGemma is explicitly designed for on-device semantic retrieval and search.

What it would help with:

- paraphrases
- concept matching
- questions that do not share exact vocabulary with the indexed content

What it would not solve by itself:

- exact counts
- exact structured lookups
- calculator math
- domain definitions such as what should count as a "chest exercise"

So embeddings can improve recall, but they do not replace deterministic logic.

## 5. SQLite FTS5 / BM25

SQLite FTS5 is a very strong fit for local-first mobile search.

Capabilities from official SQLite and Android docs:

- BM25 ranking
- phrase queries
- prefix queries
- NEAR queries
- column filters
- external-content indexing

Recent Android Room docs also indicate Room 3 alpha includes an `Fts5` annotation, which lowers the integration cost if the project wants SQLite-backed lexical search without custom extension plumbing.

Why this matters here:

- the app already lives in an offline mobile environment
- the corpus is small
- exact lexical retrieval is cheap and robust
- SQLite is a natural fit for persistent local search

## 6. Local-First Search Patterns In Practice

The broader ecosystem research showed a consistent pattern across local-first and mobile apps:

- exact or structured filtering first
- lexical retrieval next
- semantic retrieval only when needed
- hybrid fusion only if the corpus or query variety demands it

This showed up in examples like:

- SQLite FTS5-based local search systems
- Obsidian-style hybrid retrieval stacks
- local SQLite + vector hybrid architectures
- mobile RAG tutorials that use embeddings only after chunking and retrieval design are already in place

The repeated theme was that retrieval quality problems are usually solved by layering the retrieval funnel, not by jumping straight to a larger model or more prompt context.

## Solution Families Considered

## Option A: Keep Regex / Hand-Routed Skills

Pros:

- simplest to start
- no storage/indexing layer

Cons:

- brittle to natural phrasing
- hard to scale cleanly
- weak for aggregate questions

Decision:

- not recommended as the long-term architecture

## Option B: Embedding / Vector Retrieval First

Pros:

- better semantic recall
- handles paraphrases better than lexical-only search

Cons:

- second model
- vector storage/indexing layer
- more integration work
- does not solve exact counts or explicit domain rules

Decision:

- useful future option, but too much complexity for the current problem size

## Option C: Metadata-Aware Lexical Retrieval + Deterministic Answers

Pros:

- lightest robust solution
- no second model required
- easy to debug
- strong fit for a fixed structured corpus
- keeps the app fully offline and simple

Cons:

- weaker semantic recall than embeddings on paraphrase-heavy queries
- still needs alias handling and careful chunking

Decision:

- best immediate fit for this app

## Option D: Hybrid Retrieval (BM25 + Vectors + Fusion)

Pros:

- strongest recall across exact and semantic queries
- production-proven pattern in many retrieval systems

Cons:

- more moving parts
- more storage and compute
- unnecessary overhead for the current single-plan scope

Decision:

- best future expansion if lexical retrieval proves insufficient

## Recommended Architecture

The best next step for this app is:

1. deterministic exact-answer layer
2. metadata-aware chunked retrieval layer
3. SQLite FTS5 / BM25 lexical search
4. Gemma 4 used only for grounded synthesis over retrieved chunks

This means:

- counts and calculator-style questions should be answered in Kotlin where possible
- natural-language retrieval should come from a real search index, not hand-written routing alone
- Gemma should not be responsible for searching the whole plan or inventing counting rules

## Why This Is Better Than Embeddings First

For this app today:

- the corpus is small
- the data is already structured
- exact questions matter a lot
- engineering simplicity matters

So the highest-ROI change is not embeddings first. It is replacing brittle routing with a real retrieval layer backed by metadata and lexical search.

If that still leaves too many misses, embeddings can be added later as a semantic recall layer.

## Recommended Retrieval Funnel

### Layer 1: Deterministic exact handlers

Use code for:

- training max / 1RM calculations
- count questions
- list questions
- exact day / week / block lookups
- explicit exercise lookups

### Layer 2: Metadata-aware lexical retrieval

Chunk the plan into retrievable units such as:

- overview
- blocks
- days
- phases
- exercises
- rationales
- muscle coverage
- progression rules
- intensity rows
- deload
- calculator rules

Each chunk should have metadata such as:

- type
- day
- week
- block
- exercise
- muscle group
- aliases

### Layer 3: Gemma synthesis

For questions that are not handled deterministically:

- retrieve top relevant chunks
- create a fresh LiteRT-LM conversation
- answer only from those chunks

## When To Add Embeddings Later

Embeddings become worth the complexity when the app expands into:

- multiple plans
- workout logs
- notes
- imported documents
- broader freeform personal knowledge

At that point, the likely architecture becomes:

- deterministic exact answers
- BM25 lexical retrieval
- embedding retrieval
- RRF or similar fusion
- Gemma synthesis

## Recommended Decision

For the current app, the best next architecture is:

- **deterministic answers + metadata-aware chunking + SQLite FTS5 retrieval**

Not:

- more regex routing
- full vector RAG first
- larger prompt stuffing

## Useful Source Directions

The following source families informed this recommendation:

- official LiteRT-LM and Gemma 4 documentation
- Google AI Edge Gallery source and blogs
- AI Edge RAG Android documentation
- EmbeddingGemma documentation
- official SQLite FTS5 documentation
- Android Room FTS5 API reference
- local-first hybrid retrieval writeups using SQLite FTS5 and vector search

The consistent conclusion across them was that the best solution is usually a layered retrieval funnel, not a single magic search method.
