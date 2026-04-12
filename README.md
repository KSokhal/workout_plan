# Workout Trainer

Native Kotlin Android app for the `training_plan.html` workout plan, rebuilt in Jetpack Compose and grounded with on-device LiteRT-LM chat.

## Implemented

- Compose recreation of the workout plan layout and styling
- Structured Kotlin workout-plan data source
- Expandable exercise rationale tags
- Training max calculator using the Epley formula and 2.5kg rounding
- LiteRT-LM integration for local Gemma 4 chat
- Bottom sheet assistant using skill-routed workout-plan context
- GPU-first model loading with CPU fallback

## Package Name

`com.workout.workout_trainer`

## Model Location

The app expects the model at this exact path on-device:

`/storage/emulated/0/Android/data/com.workout.workout_trainer/files/models/gemma-4-e2b-it.litertlm`

Internally this is resolved from:

`context.getExternalFilesDir(null)/models/gemma-4-e2b-it.litertlm`

## Push The Model To The Phone

Install the app once first, then push the model:

```bash
adb shell mkdir -p "/storage/emulated/0/Android/data/com.workout.workout_trainer/files/models"
adb push "gemma-4-e2b-it.litertlm" "/storage/emulated/0/Android/data/com.workout.workout_trainer/files/models/gemma-4-e2b-it.litertlm"
```

## Build

```bash
./gradlew assembleDebug
```

Debug APK output:

`app/build/outputs/apk/debug/app-debug.apk`

## Install On Device

```bash
./gradlew installDebug
```

Or manually:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Run Notes

- Open the app and scroll the full plan natively in Compose.
- Tap `Ask about this plan` to open the assistant bottom sheet.
- If the model file is missing, the bottom sheet shows the exact path it expects.
- The assistant answers from skill-routed sections of this workout plan instead of stuffing the full plan into one prompt.

## Architecture Notes

- Architecture findings and the reasoning behind the new assistant design are documented in `ARCHITECTURE_FINDINGS.md`.
- Retrieval research for the next assistant rewrite is documented in `RETRIEVAL_RESEARCH.md`.
- The future retrieval implementation plan is documented in `RETRIEVAL_IMPLEMENTATION_PLAN.md`.

## Project Structure

- `app/src/main/java/com/workout/workout_trainer/MainActivity.kt`
- `app/src/main/java/com/workout/workout_trainer/WorkoutTrainerApp.kt`
- `app/src/main/java/com/workout/workout_trainer/WorkoutPlanData.kt`
- `app/src/main/java/com/workout/workout_trainer/WorkoutAssistantSkills.kt`
- `app/src/main/java/com/workout/workout_trainer/WorkoutViewModel.kt`
- `app/src/main/java/com/workout/workout_trainer/LiteRtLmWorkoutAssistant.kt`

## Current Scope

This version focuses only on:

- reproducing the workout plan as an Android app
- loading a local Gemma 4 LiteRT-LM model from a known folder
- answering questions about the plan in a bottom sheet chat

Workout tracking, logging, and broader training features are not implemented yet.
