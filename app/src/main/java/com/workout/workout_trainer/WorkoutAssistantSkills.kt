package com.workout.workout_trainer

import java.util.Locale

data class WorkoutAssistantSkill(
    val id: String,
    val label: String,
    val description: String,
    val instructions: String,
)

data class DeterministicAssistantAnswer(
    val text: String,
)

private data class IndexedExercise(
    val day: DayPlanData,
    val phase: PhaseTableData,
    val row: ExerciseRowData,
)

private data class ParsedTrainingMaxRequest(
    val lift: String?,
    val weightKg: Double,
    val reps: Int,
)

object WorkoutAssistantSkills {
    private val plan = WorkoutPlanData.plan

    private val skills = listOf(
        WorkoutAssistantSkill(
            id = "overview",
            label = "Plan Overview",
            description = "Use for the high-level goal, equipment logic, and block structure.",
            instructions = "Use this skill for broad summaries, design logic, equipment choices, and block-level structure. Prefer concise summaries over dumping the full plan.",
        ),
        WorkoutAssistantSkill(
            id = "day-templates",
            label = "Day Templates",
            description = "Use for Monday, Wednesday, Friday, phase structure, sets, reps, and exercise order.",
            instructions = "Use this skill when the user asks what happens on a given day, how the sessions are ordered, or what sets, reps, and targets belong to a session or phase.",
        ),
        WorkoutAssistantSkill(
            id = "exercise-rationale",
            label = "Exercise Rationale",
            description = "Use for why a specific exercise, cable, machine, barbell, or calisthenics choice exists in the plan.",
            instructions = "Use this skill for 'why this exercise', equipment-comparison questions, or rationale questions. Prefer the exact rationale attached to the relevant exercise.",
        ),
        WorkoutAssistantSkill(
            id = "progression",
            label = "Progression Rules",
            description = "Use for AMRAP, training max progression, calisthenics progression, and weekly fatigue management.",
            instructions = "Use this skill for progression, AMRAP, adding weight, TM updates, calisthenics progressions, and fatigue-management questions.",
        ),
        WorkoutAssistantSkill(
            id = "intensity-guide",
            label = "Intensity Guide",
            description = "Use for week-by-week loading, block transitions, and week-specific percentages.",
            instructions = "Use this skill for week-specific loading questions, block transition questions, and anything that mentions week numbers or percentage of TM.",
        ),
        WorkoutAssistantSkill(
            id = "deload",
            label = "Deload Protocol",
            description = "Use for week 7, 14, 21 deloads and fatigue-management guidance.",
            instructions = "Use this skill when the user asks about deload timing, deload execution, testing, or elevated fatigue.",
        ),
        WorkoutAssistantSkill(
            id = "calculator",
            label = "Training Max Calculator",
            description = "Use for 1RM, training max, and block starting load calculations.",
            instructions = "Use this skill for the calculator formula and calculated outputs. If the user provides a clear weight x reps request, the app may answer deterministically using the same formula as the UI calculator.",
        ),
    )

    private val indexedExercises: List<IndexedExercise> by lazy {
        plan.days.flatMap { day ->
            day.phases.flatMap { phase ->
                phase.rows.map { row ->
                    IndexedExercise(day = day, phase = phase, row = row)
                }
            }
        }
    }

    private val exerciseAliases = mapOf(
        "Barbell Back Squat" to listOf("back squat", "squat", "bb squat"),
        "Barbell Bench Press" to listOf("bench", "bench press"),
        "Weighted Pull-Up" to listOf("pull up", "pull-up", "weighted pull up", "weighted pull-up"),
        "Barbell Hip Thrust" to listOf("hip thrust"),
        "High Cable Fly / Incline Cable Fly" to listOf("cable fly", "incline cable fly", "high cable fly"),
        "Leg Press" to listOf("leg press"),
        "Cable Lateral Raise" to listOf("lateral raise", "cable lateral raise"),
        "Cable Face Pull" to listOf("face pull"),
        "Conventional Deadlift" to listOf("deadlift", "conventional deadlift"),
        "Barbell Overhead Press" to listOf("overhead press", "ohp"),
        "Weighted Parallel Bar Dip" to listOf("dip", "dips", "weighted dip", "weighted dips"),
        "Lying Hamstring Curl" to listOf("hamstring curl", "lying hamstring curl", "leg curl"),
        "Barbell Shrug" to listOf("shrug", "barbell shrug", "trap shrug"),
        "Barbell Pendlay Row" to listOf("pendlay row", "row"),
        "Front Squat or Paused Back Squat" to listOf("front squat", "paused squat", "paused back squat"),
        "Leg Extension" to listOf("leg extension"),
        "DB or Cable Rear Delt Fly" to listOf("rear delt fly", "rear delt"),
        "EZ Bar Curl" to listOf("ez curl", "ez bar curl"),
        "Cable Overhead Tricep Extension (rope)" to listOf("overhead tricep extension", "overhead triceps extension"),
        "Copenhagen Plank" to listOf("copenhagen plank", "copenhagen"),
        "Ab Wheel Rollout" to listOf("ab wheel", "rollout", "ab wheel rollout"),
        "Hanging Leg Raise (progress to L-sit)" to listOf("leg raise", "hanging leg raise", "l sit", "l-sit"),
        "KB Swing (Russian)" to listOf("kb swing", "kettlebell swing"),
    )

    fun systemInstruction(): String = buildString {
        appendLine("You are the workout-plan assistant for a single fixed program.")
        appendLine("Answer only from the routed workout-plan context provided in the user message.")
        appendLine("If the context does not contain the answer, say that it is not specified in the plan.")
        appendLine("Keep responses concise, practical, and specific to the plan.")
        appendLine()
        appendLine("Available skills:")
        skills.forEach { skill -> appendLine("- ${skill.id}: ${skill.description}") }
    }

    fun needsFollowUpContext(prompt: String): Boolean {
        val normalized = normalize(prompt)
        if (normalized.length > 48) {
            return false
        }
        return normalized == "why" ||
            normalized == "why?" ||
            normalized.startsWith("and ") ||
            normalized.startsWith("what about") ||
            normalized.startsWith("how about") ||
            normalized.startsWith("that ") ||
            normalized.startsWith("those ") ||
            normalized.startsWith("it ") ||
            normalized.startsWith("they ") ||
            normalized.startsWith("this ") ||
            normalized.startsWith("is that") ||
            normalized.startsWith("does that")
    }

    fun maybeHandleDeterministically(prompt: String): DeterministicAssistantAnswer? {
        val normalized = normalize(prompt)
        val parsed = parseTrainingMaxRequest(prompt)
        val asksForCalculation =
            normalized.contains("training max") ||
                normalized.contains("one rep max") ||
                Regex("\\b1rm\\b").containsMatchIn(normalized) ||
                Regex("\\btm\\b").containsMatchIn(normalized) ||
                normalized.contains("calculate") ||
                normalized.contains("start load") ||
                normalized.contains("block 1 start") ||
                normalized.contains("block 2 start") ||
                (parsed != null && normalized.split(' ').size <= 8)
        if (!asksForCalculation) {
            return null
        }

        val resolvedParsed = parsed ?: return null
        val result = WorkoutPlanData.calculateTrainingMax(resolvedParsed.weightKg, resolvedParsed.reps)
        val label = resolvedParsed.lift ?: "That lift"
        return DeterministicAssistantAnswer(
            text = buildString {
                appendLine("$label from ${formatWeight(resolvedParsed.weightKg)}kg x ${resolvedParsed.reps}:")
                appendLine("- Est. 1RM: ${formatWeight(result.oneRepMax)}kg")
                appendLine("- Training Max (90%): ${formatWeight(result.trainingMax)}kg")
                appendLine("- Block 1 start (65% TM): ${formatWeight(result.blockOneStart)}kg")
                appendLine("- Block 2 start (75% TM): ${formatWeight(result.blockTwoStart)}kg")
                append("Uses the plan's Epley formula with 2.5kg rounding.")
            },
        )
    }

    fun buildRoutedPrompt(userPrompt: String, followUpUserPrompt: String? = null): String {
        val useFollowUp = followUpUserPrompt != null && needsFollowUpContext(userPrompt)
        val routingText = buildString {
            append(userPrompt)
            if (useFollowUp) {
                append(' ')
                append(followUpUserPrompt)
            }
        }
        val normalized = normalize(routingText)

        val selectedSkills = LinkedHashMap<String, WorkoutAssistantSkill>()
        val contexts = LinkedHashSet<String>()

        val matchedDays = findDays(normalized)
        val matchedExercises = findExercises(normalized)
        val matchedWeek = findWeek(normalized)
        val matchedBlock = findBlock(normalized)

        if (matchedDays.isNotEmpty()) {
            selectSkill("day-templates", selectedSkills)
            matchedDays.forEach { contexts += buildDayContext(it) }
        }

        if (matchedExercises.isNotEmpty()) {
            if (normalized.contains("why") || normalized.contains("rationale") || normalized.contains("instead")) {
                selectSkill("exercise-rationale", selectedSkills)
            } else {
                selectSkill("day-templates", selectedSkills)
            }
            matchedExercises.forEach { contexts += buildExerciseContext(it) }
        }

        if (
            normalized.contains("progress") ||
                normalized.contains("amrap") ||
                normalized.contains("add weight") ||
                normalized.contains("training max") ||
                normalized.contains("calisthenics") ||
                normalized.contains("fatigue")
        ) {
            selectSkill("progression", selectedSkills)
            contexts += buildProgressionContext()
        }

        if (matchedWeek != null || normalized.contains("percent") || normalized.contains("intensity") || normalized.contains("block 1") || normalized.contains("block 2") || normalized.contains("block 3")) {
            selectSkill("intensity-guide", selectedSkills)
            contexts += buildIntensityContext(matchedWeek)
        }

        if (
            normalized.contains("deload") ||
                matchedWeek in setOf(7, 14, 21)
        ) {
            selectSkill("deload", selectedSkills)
            contexts += buildDeloadContext()
        }

        if (
            normalized.contains("equipment") ||
                normalized.contains("barbell") ||
                normalized.contains("cable") ||
                normalized.contains("machine") ||
                normalized.contains("overview") ||
                normalized.contains("goal") ||
                normalized.contains("philosophy")
        ) {
            selectSkill("overview", selectedSkills)
            contexts += buildOverviewContext()
        }

        if (matchedBlock != null) {
            selectSkill("overview", selectedSkills)
            contexts += buildBlockContext(matchedBlock)
        }

        if (normalized.contains("calculator") || normalized.contains("epley") || normalized.contains("1rm") || normalized.contains("training max") || Regex("\\btm\\b").containsMatchIn(normalized)) {
            selectSkill("calculator", selectedSkills)
            contexts += buildCalculatorContext()
        }

        if (selectedSkills.isEmpty()) {
            selectSkill("overview", selectedSkills)
            contexts += buildOverviewContext()
        }

        return buildString {
            appendLine("User request:")
            appendLine(userPrompt)
            if (useFollowUp) {
                appendLine()
                appendLine("Previous user request for reference:")
                appendLine(followUpUserPrompt)
            }
            appendLine()
            appendLine("Selected workout-plan skills:")
            selectedSkills.values.forEach { skill -> appendLine("- ${skill.label}: ${skill.description}") }
            appendLine()
            appendLine("Skill instructions:")
            selectedSkills.values.forEach { skill ->
                appendLine("## ${skill.label}")
                appendLine(skill.instructions)
            }
            appendLine()
            appendLine("Retrieved workout-plan context:")
            contexts.take(5).forEach { context ->
                appendLine(context)
                appendLine()
            }
            append("Answer only from the retrieved workout-plan context above.")
        }
    }

    private fun selectSkill(id: String, selectedSkills: LinkedHashMap<String, WorkoutAssistantSkill>) {
        val skill = skills.firstOrNull { it.id == id } ?: return
        selectedSkills.putIfAbsent(id, skill)
    }

    private fun findDays(searchText: String): List<DayPlanData> {
        val matches = linkedSetOf<DayPlanData>()
        if (containsTerm(searchText, "monday") || containsTerm(searchText, "mon") || containsTerm(searchText, "day a")) {
            matches += plan.days.first { it.code == "MON" }
        }
        if (containsTerm(searchText, "wednesday") || containsTerm(searchText, "wed") || containsTerm(searchText, "day b")) {
            matches += plan.days.first { it.code == "WED" }
        }
        if (containsTerm(searchText, "friday") || containsTerm(searchText, "fri") || containsTerm(searchText, "day c")) {
            matches += plan.days.first { it.code == "FRI" }
        }
        return matches.toList()
    }

    private fun findExercises(searchText: String): List<IndexedExercise> {
        return indexedExercises.filter { indexedExercise ->
            buildExerciseSearchTerms(indexedExercise.row).any { term ->
                term.length >= 4 && containsTerm(searchText, term)
            }
        }
    }

    private fun buildExerciseSearchTerms(row: ExerciseRowData): Set<String> {
        val terms = linkedSetOf<String>()
        val normalizedName = normalize(row.name)
        if (normalizedName.length >= 4) {
            terms += normalizedName
        }
        val withoutParentheses = normalize(row.name.replace(Regex("\\(.*?\\)"), " "))
        if (withoutParentheses.length >= 4) {
            terms += withoutParentheses
        }
        row.name.split("/", "→").map { normalize(it) }.filter { it.length >= 4 }.forEach { terms += it }
        exerciseAliases[row.name].orEmpty().map(::normalize).forEach { alias ->
            if (alias.length >= 4) {
                terms += alias
            }
        }
        return terms
    }

    private fun findWeek(searchText: String): Int? =
        Regex("\\bweek\\s*(\\d{1,2})\\b").find(searchText)?.groupValues?.getOrNull(1)?.toIntOrNull()

    private fun findBlock(searchText: String): BlockData? {
        return when {
            searchText.contains("block 1") || searchText.contains("volume") -> plan.blocks[0]
            searchText.contains("block 2") || searchText.contains("strength") -> plan.blocks[1]
            searchText.contains("block 3") || searchText.contains("peak") -> plan.blocks[2]
            else -> null
        }
    }

    private fun buildOverviewContext(): String = buildString {
        appendLine("### Plan overview")
        appendLine("${plan.titleLine1} ${plan.titleLine2}")
        appendLine(plan.titleLine3)
        appendLine("Goal: ${plan.headerChips.firstOrNull { it.label == "Goal" }?.value.orEmpty()}")
        appendLine("Level: ${plan.headerChips.firstOrNull { it.label == "Level" }?.value.orEmpty()}")
        appendLine("Duration: ${plan.headerChips.firstOrNull { it.label == "Duration" }?.value.orEmpty()}")
        appendLine("Framework: ${plan.headerChips.firstOrNull { it.label == "Framework" }?.value.orEmpty()}")
        appendLine("Design logic: ${plan.philosophyText}")
        appendLine("Equipment logic:")
        plan.equipmentCards.forEach { card -> appendLine("- ${card.title}: ${card.body}") }
        appendLine("Blocks:")
        plan.blocks.forEach { block -> appendLine("- ${block.tag}: ${block.title}") }
    }

    private fun buildBlockContext(block: BlockData): String = buildString {
        appendLine("### ${block.tag}")
        appendLine("Title: ${block.title}")
        block.rows.forEach { row -> appendLine("- ${row.label}: ${row.value}") }
    }

    private fun buildDayContext(day: DayPlanData): String = buildString {
        appendLine("### ${day.title}")
        appendLine(day.subtitle)
        day.phases.forEach { phase ->
            appendLine("- ${phase.title} (${phase.subtitle})")
            phase.rows.forEach { row ->
                appendLine("  - ${row.name}: ${row.sets} sets, ${row.reps} reps, target ${row.target}. Note: ${row.note}")
            }
        }
    }

    private fun buildExerciseContext(indexedExercise: IndexedExercise): String = buildString {
        val row = indexedExercise.row
        appendLine("### ${row.name}")
        appendLine("Day: ${indexedExercise.day.title}")
        appendLine("Phase: ${indexedExercise.phase.title} (${indexedExercise.phase.subtitle})")
        appendLine("Prescription: ${row.sets} sets, ${row.reps} reps, target ${row.target}")
        appendLine("Note: ${row.note}")
        if (row.rationale != null) {
            appendLine("Rationale: ${row.rationale}")
        }
    }

    private fun buildProgressionContext(): String = buildString {
        appendLine("### Progression rules")
        plan.progressionCards.forEach { card ->
            appendLine("- ${card.title}")
            card.items.forEach { appendLine("  - $it") }
        }
    }

    private fun buildIntensityContext(week: Int?): String = buildString {
        appendLine("### Intensity guide")
        val rows = if (week != null) {
            plan.intensityRows.filter { it.week == week.toString() }
        } else {
            plan.intensityRows
        }
        rows.forEach { row ->
            appendLine("- Week ${row.week}: ${row.block}, ${row.setsAndReps}, ${row.percent}, final set ${row.finalSet}, calisthenics ${row.calisthenics}")
        }
    }

    private fun buildDeloadContext(): String = buildString {
        appendLine("### Deload protocol")
        appendLine(plan.deloadSubtitle)
        appendLine(plan.deloadBody)
    }

    private fun buildCalculatorContext(): String = buildString {
        appendLine("### Training max calculator")
        appendLine(plan.calculatorIntro)
        appendLine("The app uses the Epley formula and rounds to the nearest 2.5kg.")
        appendLine("Block 1 start is 65% of TM. Block 2 start is 75% of TM.")
    }

    private fun parseTrainingMaxRequest(prompt: String): ParsedTrainingMaxRequest? {
        val regex = Regex(
            pattern = "(?i)(squat|bench(?:\\s+press)?|deadlift|overhead\\s+press|ohp|pendlay\\s+row|front\\s+squat)?[^0-9]{0,20}(\\d+(?:\\.\\d+)?)\\s*(?:kg)?\\s*(?:x|for)\\s*(\\d{1,2})\\s*(?:reps?)?",
        )
        val match = regex.find(prompt) ?: return null
        val lift = match.groupValues.getOrNull(1)?.trim().orEmpty().ifBlank { null }
        val weight = match.groupValues.getOrNull(2)?.toDoubleOrNull() ?: return null
        val reps = match.groupValues.getOrNull(3)?.toIntOrNull() ?: return null
        return ParsedTrainingMaxRequest(
            lift = lift?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() },
            weightKg = weight,
            reps = reps,
        )
    }

    private fun normalize(text: String): String =
        text
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

    private fun containsTerm(searchText: String, term: String): Boolean =
        Regex("(^| )${Regex.escape(term)}($| )").containsMatchIn(searchText)

    private fun formatWeight(value: Double): String {
        val rounded = (value * 10).toInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            rounded.toString()
        }
    }
}
