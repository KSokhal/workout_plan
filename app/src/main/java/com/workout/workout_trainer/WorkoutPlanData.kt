package com.workout.workout_trainer

import kotlin.math.round

enum class AccentTone {
    Orange,
    Green,
    Blue,
    Brown,
    Muted,
    Ink,
}

data class HeaderChip(
    val label: String,
    val value: String,
)

data class KeyValueRow(
    val label: String,
    val value: String,
)

data class EquipmentCardData(
    val title: String,
    val body: String,
    val accent: AccentTone,
)

data class BlockData(
    val tag: String,
    val title: String,
    val accent: AccentTone,
    val rows: List<KeyValueRow>,
)

data class PlanTagData(
    val label: String,
    val accent: AccentTone,
    val togglesRationale: Boolean = false,
)

data class ExerciseRowData(
    val id: String,
    val icon: String,
    val name: String,
    val note: String,
    val sets: String,
    val reps: String,
    val target: String,
    val tags: List<PlanTagData> = emptyList(),
    val rationale: String? = null,
)

data class PhaseTableData(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: AccentTone,
    val headers: List<String>,
    val rows: List<ExerciseRowData>,
)

data class DayPlanData(
    val code: String,
    val title: String,
    val subtitle: String,
    val accent: AccentTone,
    val chips: List<PlanTagData>,
    val phases: List<PhaseTableData>,
)

data class MuscleCoverageRowData(
    val name: String,
    val source: String,
    val widthPercent: Int,
    val level: AccentTone,
)

data class MuscleCardData(
    val title: String,
    val rows: List<MuscleCoverageRowData>,
)

data class ProgressCardData(
    val title: String,
    val items: List<String>,
)

data class IntensityRowData(
    val week: String,
    val block: String,
    val setsAndReps: String,
    val percent: String,
    val finalSet: String,
    val calisthenics: String,
    val accent: AccentTone,
    val isDeload: Boolean = false,
)

data class TipData(
    val number: String,
    val title: String,
    val body: String,
)

data class TrainingMaxResult(
    val oneRepMax: Double,
    val trainingMax: Double,
    val blockOneStart: Double,
    val blockTwoStart: Double,
)

data class TrainingPlanData(
    val eyebrow: String,
    val titleLine1: String,
    val titleLine2: String,
    val titleLine3: String,
    val headerChips: List<HeaderChip>,
    val philosophyLabel: String,
    val philosophyText: String,
    val equipmentCards: List<EquipmentCardData>,
    val periodisationSubtitle: String,
    val blocks: List<BlockData>,
    val sessionsSubtitle: String,
    val days: List<DayPlanData>,
    val muscleCoverageSubtitle: String,
    val muscleCards: List<MuscleCardData>,
    val progressionSubtitle: String,
    val progressionCards: List<ProgressCardData>,
    val calculatorSubtitle: String,
    val calculatorIntro: String,
    val calculatorLifts: List<String>,
    val intensitySubtitle: String,
    val intensityRows: List<IntensityRowData>,
    val deloadSubtitle: String,
    val deloadTitle: String,
    val deloadBody: String,
    val tipsSubtitle: String,
    val tips: List<TipData>,
)

private fun tag(label: String, accent: AccentTone, togglesRationale: Boolean = false) =
    PlanTagData(label = label, accent = accent, togglesRationale = togglesRationale)

private fun roundToNearest2Point5(value: Double): Double = round(value / 2.5) * 2.5

object WorkoutPlanData {
    val plan = TrainingPlanData(
        eyebrow = "Custom Programme · Advanced · Full Commercial Gym · v3",
        titleLine1 = "YOUR",
        titleLine2 = "TRAINING PLAN",
        titleLine3 = "Mon · Wed · Fri · Full body · 21 weeks",
        headerChips = listOf(
            HeaderChip("Goal", "Hypertrophy + Health + Function"),
            HeaderChip("Level", "Advanced"),
            HeaderChip("Duration", "65–78 min"),
            HeaderChip("Framework", "SBS-adapted · GZCL-tiered"),
            HeaderChip("Calisthenics", "T2 skill-strength"),
        ),
        philosophyLabel = "Design logic",
        philosophyText = "Every exercise in this plan was chosen by asking one question first: what is the best tool for this specific movement pattern? Barbells anchor the primary compounds — squat, deadlift, bench, row, overhead press — because they demand full-body stabilisation and build the kind of strength that transfers outside the gym. Cables replace dumbbells for isolation work where constant tension through a full arc matters more than load. Machines step in only where they are genuinely superior to free weights: leg curl and leg extension provide isolated knee-flexion and extension that no free weight movement replicates cleanly, and the leg press adds quad volume without additional spinal compression after heavy squats. Calisthenics are not accessories — pull-ups and dips are primary skill-strength movements, trained with dedicated progression toward weighted variants, because relative strength and joint integrity compound over decades in a way that isolated machine work does not.",
        equipmentCards = listOf(
            EquipmentCardData(
                title = "Barbell (T1)",
                body = "Primary compounds only. Full-body demand, heaviest absolute loads, neurological adaptation. Squat, deadlift, bench, OHP, Pendlay row.",
                accent = AccentTone.Orange,
            ),
            EquipmentCardData(
                title = "Cable (T3 isolation)",
                body = "Replaces dumbbells where constant tension matters: flyes, curls, triceps, face pulls. Superior to free weights for isolation stimulus.",
                accent = AccentTone.Green,
            ),
            EquipmentCardData(
                title = "Machines (T3 selective)",
                body = "Leg curl, leg extension, leg press only. These three have no clean free-weight equivalent. All other machine options excluded.",
                accent = AccentTone.Blue,
            ),
            EquipmentCardData(
                title = "Calisthenics (T2)",
                body = "Weighted pull-ups, dips, archer push-ups. Programmed as skill-strength, not finishers. Longevity and relative strength compound over years.",
                accent = AccentTone.Muted,
            ),
        ),
        periodisationSubtitle = "3 × 7-week blocks · Volume → Strength → Peak · Deload at weeks 7, 14, 21",
        blocks = listOf(
            BlockData(
                tag = "Block 1 · Weeks 1–7",
                title = "VOLUME",
                accent = AccentTone.Green,
                rows = listOf(
                    KeyValueRow("%TM (T1)", "65–75%"),
                    KeyValueRow("Rep range", "8–12"),
                    KeyValueRow("T1 sets", "3 work + AMRAP"),
                    KeyValueRow("Calisthenics", "Bodyweight"),
                    KeyValueRow("T1 rest", "2–3 min"),
                    KeyValueRow("T3 rest", "60–90 sec"),
                    KeyValueRow("Focus", "Hypertrophy, technique"),
                ),
            ),
            BlockData(
                tag = "Block 2 · Weeks 8–14",
                title = "STRENGTH",
                accent = AccentTone.Blue,
                rows = listOf(
                    KeyValueRow("%TM (T1)", "75–82.5%"),
                    KeyValueRow("Rep range", "5–8"),
                    KeyValueRow("T1 sets", "4 work + AMRAP"),
                    KeyValueRow("Calisthenics", "+5–15kg weighted"),
                    KeyValueRow("T1 rest", "2.5–3.5 min"),
                    KeyValueRow("T3 rest", "60–90 sec"),
                    KeyValueRow("Focus", "Strength, skill load"),
                ),
            ),
            BlockData(
                tag = "Block 3 · Weeks 15–21",
                title = "PEAK",
                accent = AccentTone.Orange,
                rows = listOf(
                    KeyValueRow("%TM (T1)", "80–87.5%"),
                    KeyValueRow("Rep range", "3–6"),
                    KeyValueRow("T1 sets", "4–5 work + AMRAP"),
                    KeyValueRow("Calisthenics", "Max weighted"),
                    KeyValueRow("T1 rest", "3–4 min"),
                    KeyValueRow("T3 rest", "60–90 sec"),
                    KeyValueRow("Focus", "Peak expression"),
                ),
            ),
        ),
        sessionsSubtitle = "Click any exercise tag for selection rationale · T2 is supersetted within T1 rest periods",
        days = listOf(dayA(), dayB(), dayC()),
        muscleCoverageSubtitle = "Every major group — primary exercises listed",
        muscleCards = listOf(
            MuscleCardData(
                title = "Chest",
                rows = listOf(
                    MuscleCoverageRowData("Pec major (sternal)", "BB Bench · Dips", 90, AccentTone.Orange),
                    MuscleCoverageRowData("Pec major (clavicular)", "Cable Fly (high)", 72, AccentTone.Green),
                ),
            ),
            MuscleCardData(
                title = "Back",
                rows = listOf(
                    MuscleCoverageRowData("Latissimus dorsi", "Weighted Pull-Up · Row", 95, AccentTone.Orange),
                    MuscleCoverageRowData("Mid / rhomboids", "Pendlay Row", 85, AccentTone.Orange),
                    MuscleCoverageRowData("Upper trap", "BB Shrug", 75, AccentTone.Green),
                ),
            ),
            MuscleCardData(
                title = "Shoulders",
                rows = listOf(
                    MuscleCoverageRowData("Anterior delt", "BB OHP · Bench Press", 88, AccentTone.Orange),
                    MuscleCoverageRowData("Medial delt", "Cable Lateral Raise", 78, AccentTone.Green),
                    MuscleCoverageRowData("Posterior delt", "Rear Delt Fly · Face Pull", 82, AccentTone.Green),
                ),
            ),
            MuscleCardData(
                title = "Legs — Quad / Glute",
                rows = listOf(
                    MuscleCoverageRowData("Quadriceps", "BB Squat · Leg Press · Leg Ext", 95, AccentTone.Orange),
                    MuscleCoverageRowData("Glute max", "Hip Thrust · Squat · DL", 93, AccentTone.Orange),
                    MuscleCoverageRowData("Calves", "Single-leg Calf Raise", 70, AccentTone.Green),
                ),
            ),
            MuscleCardData(
                title = "Legs — Posterior",
                rows = listOf(
                    MuscleCoverageRowData("Hamstring (hip hinge)", "Deadlift · RDL pattern", 88, AccentTone.Orange),
                    MuscleCoverageRowData("Hamstring (knee flex)", "Lying Hamstring Curl", 78, AccentTone.Green),
                    MuscleCoverageRowData("Adductors", "Copenhagen Plank · Squat", 60, AccentTone.Muted),
                ),
            ),
            MuscleCardData(
                title = "Arms / Core",
                rows = listOf(
                    MuscleCoverageRowData("Biceps", "EZ Curl · Cable Incline Curl", 88, AccentTone.Orange),
                    MuscleCoverageRowData("Triceps", "Dips · Pushdown · OH Ext", 90, AccentTone.Orange),
                    MuscleCoverageRowData("Core (anti-extension)", "Ab Wheel · Leg Raise · Planks", 85, AccentTone.Orange),
                ),
            ),
        ),
        progressionSubtitle = "How to advance across all tiers — barbell, calisthenics, and isolation",
        progressionCards = listOf(
            ProgressCardData(
                title = "T1 Barbell — AMRAP autoregulation",
                items = listOf(
                    "Set Training Max (TM) at 90% of estimated 1RM for each lift.",
                    "Final working set each session is performed AMRAP — log the reps.",
                    "AMRAP ≥ top of rep target: add 2.5kg (upper body) or 5kg (lower body) to TM next session.",
                    "AMRAP = bottom of rep target: hold TM one more week before adding.",
                    "AMRAP below target: reduce TM by 10% and rebuild — this is data, not failure.",
                    "Block transitions: re-estimate TM from AMRAP data and reset intensity percentages.",
                ),
            ),
            ProgressCardData(
                title = "T2 Calisthenics — double progression",
                items = listOf(
                    "Start at bodyweight. When 3 sets hit the top rep target across all sets — add weight.",
                    "Pull-up: BW → +5 → +10 → +20kg → archer/commando pull-up.",
                    "Dip: BW → +5 → +15 → +25kg → ring dip.",
                    "Archer push-up: bodyweight → ring push-up → weighted ring push-up.",
                    "Never rush. These movements compound over years — patience is the strategy.",
                ),
            ),
            ProgressCardData(
                title = "T3 Isolation — rep range progression",
                items = listOf(
                    "Work within the prescribed rep range (e.g. 12–15).",
                    "When all sets reach the top of the range: increase by the smallest increment.",
                    "Cable and machine: use pin increments or add a band for micro-loading.",
                    "Never compromise form or ROM to reach a number — the eccentric is non-negotiable.",
                ),
            ),
            ProgressCardData(
                title = "Fatigue and weekly management",
                items = listOf(
                    "Mon / Wed / Fri gives 48–72 hrs between sessions — optimal for full-body recovery.",
                    "Deload every 7th week: T1 at 50–60% TM for 3×5, no AMRAP. T3 volume halved.",
                    "T2 calisthenics on deload weeks: bodyweight only, focus on movement quality.",
                    "If sessions consistently exceed 78 min: cut one T3 exercise, not the T2 calisthenics.",
                    "The KB finisher on Monday is always optional — skip freely if fatigued.",
                ),
            ),
        ),
        calculatorSubtitle = "Enter any working weight + rep count to calculate your TM and starting loads",
        calculatorIntro = "Uses the Epley formula to estimate your 1RM, then sets your Training Max at 90% — the conservative anchor that keeps every AMRAP set meaningful without grinding joints. Enter any weight you moved for multiple reps in recent training.",
        calculatorLifts = listOf("Squat", "Bench Press", "Deadlift", "Overhead Press", "Pendlay Row", "Front Squat"),
        intensitySubtitle = "T1 barbell percentages — calculated from your Training Max, not true 1RM",
        intensityRows = listOf(
            IntensityRowData("1", "Volume", "3×10", "65%", "AMRAP @65%", "Bodyweight, controlled", AccentTone.Green),
            IntensityRowData("2", "Volume", "3×10", "70%", "AMRAP @70%", "Bodyweight, push reps", AccentTone.Green),
            IntensityRowData("3", "Volume", "3×8", "72.5%", "AMRAP @72.5%", "Bodyweight, push reps", AccentTone.Green),
            IntensityRowData("4", "Volume", "4×8", "70%", "AMRAP @70%", "Add small weight if 3×8 hit", AccentTone.Green),
            IntensityRowData("5", "Volume", "4×8", "72.5%", "AMRAP @72.5%", "Weighted", AccentTone.Green),
            IntensityRowData("6", "Volume", "4×6", "75%", "AMRAP @75%", "Weighted, progress load", AccentTone.Green),
            IntensityRowData("7", "Deload", "3×5", "55%", "No AMRAP", "Bodyweight only — quality", AccentTone.Green, isDeload = true),
            IntensityRowData("8", "Strength", "4×6", "75%", "AMRAP @75%", "Weighted", AccentTone.Blue),
            IntensityRowData("9", "Strength", "4×6", "77.5%", "AMRAP @77.5%", "Weighted", AccentTone.Blue),
            IntensityRowData("10", "Strength", "4×5", "80%", "AMRAP @80%", "Heavier weighted", AccentTone.Blue),
            IntensityRowData("11", "Strength", "4×5", "80%", "AMRAP @80%", "Heavier weighted", AccentTone.Blue),
            IntensityRowData("12", "Strength", "4×4", "82.5%", "AMRAP @82.5%", "Near max weight", AccentTone.Blue),
            IntensityRowData("13", "Strength", "5×4", "82.5%", "AMRAP @82.5%", "Near max weight", AccentTone.Blue),
            IntensityRowData("14", "Deload", "3×5", "55%", "No AMRAP", "Bodyweight — quality", AccentTone.Blue, isDeload = true),
            IntensityRowData("15", "Peak", "4×4", "82.5%", "AMRAP @82.5%", "Max weight", AccentTone.Orange),
            IntensityRowData("16", "Peak", "4×3", "85%", "AMRAP @85%", "Max weight", AccentTone.Orange),
            IntensityRowData("17", "Peak", "4×3", "85%", "AMRAP @85%", "Max weight", AccentTone.Orange),
            IntensityRowData("18", "Peak", "5×3", "85%", "AMRAP @85%", "Max weight", AccentTone.Orange),
            IntensityRowData("19", "Peak", "4×2", "87.5%", "AMRAP @87.5%", "Max weight", AccentTone.Orange),
            IntensityRowData("20", "Peak", "5×2", "87.5%", "AMRAP @87.5%", "Max weight", AccentTone.Orange),
            IntensityRowData("21", "Deload + Test", "3×5", "55%", "Optional 1RM test", "Bodyweight — reflect", AccentTone.Orange, isDeload = true),
        ),
        deloadSubtitle = "Weeks 7, 14, 21 — plus any week subjective fatigue is significantly elevated",
        deloadTitle = "Deloads are not optional",
        deloadBody = "Advanced lifters accumulate fatigue faster than their performance reflects — the bar keeps moving while systemic stress builds invisibly. On deload weeks: run all three sessions, reduce T1 barbell to 50–60% TM for 3×5 with no AMRAP, reduce T3 accessory volume by 50% (drop one set per exercise), and perform T2 calisthenics at bodyweight only with full attention to movement quality. Do not skip these weeks in the belief that the sessions feel too easy. After the Week 7 deload, re-estimate your TMs using the AMRAP data from the preceding six weeks and set updated training maxes for Block 2. The same process applies at Week 14 before Block 3. Week 21 is the end of the cycle — use it as a true 1RM test day if you want objective data, or simply rest and plan the next cycle.",
        tipsSubtitle = "The principles that determine whether this works over 21 weeks or just 4",
        tips = listOf(
            TipData("01", "The AMRAP drives everything", "Stop 1–2 reps before true failure. Grinding a near-miss skews your TM upward too aggressively and costs your joints far more than the extra rep is worth. Honest, repeatable AMRAP data is more valuable than a heroic single set."),
            TipData("02", "Superset T2 into T1 rest", "This is how 78 minutes stays 78 minutes. Pull-ups during squat rest, dips during deadlift rest, archer push-ups during row rest. The T2 movement is different enough from T1 that there is no performance interference."),
            TipData("03", "Never cut calisthenics for time", "If the session is running long, cut a T3 accessory set — never the T2 calisthenics. These are the longevity and functional strength foundation of the programme. Dropping a set of cable laterals costs you almost nothing. Dropping weighted pull-ups consistently costs you years."),
            TipData("04", "Full ROM on every rep, always", "Dead hang on pull-ups. Upper arm parallel on dips. Full depth on squats. Hip fully extended on hip thrusts. Partial reps feel productive but train you in a subset of the range where you were already strong. Full ROM is joint health compounding over decades."),
            TipData("05", "Cable tension means lengthened position", "For every cable isolation exercise — fly, curl, lateral raise, tricep — the critical rep is the one where the muscle is most stretched under load. Don't rush through the bottom. That's where the hypertrophy signal is strongest. Slow 2–3 sec eccentric on all cable work."),
            TipData("06", "Sleep and protein are sessions 4, 5, 6", "You train three times a week. You recover every day. 7–9 hours sleep and 1.6–2.2g protein per kg bodyweight are not optional additions to this programme — they are the programme. No periodisation scheme compensates for chronic under-recovery."),
        ),
    )

    fun calculateTrainingMax(weight: Double, reps: Int): TrainingMaxResult {
        val oneRepMax = roundToNearest2Point5(weight * (1 + reps / 30.0))
        val trainingMax = roundToNearest2Point5(oneRepMax * 0.9)
        return TrainingMaxResult(
            oneRepMax = oneRepMax,
            trainingMax = trainingMax,
            blockOneStart = roundToNearest2Point5(trainingMax * 0.65),
            blockTwoStart = roundToNearest2Point5(trainingMax * 0.75),
        )
    }

    fun buildAssistantContext(): String = buildString {
        appendLine("You are the workout-plan assistant for a single fixed program.")
        appendLine("Answer only from the plan below. If the plan does not say something, say that it is not specified in the plan.")
        appendLine()
        appendLine("Title: ${plan.titleLine1} ${plan.titleLine2}")
        appendLine(plan.titleLine3)
        appendLine()
        appendLine("Header chips:")
        plan.headerChips.forEach { appendLine("- ${it.label}: ${it.value}") }
        appendLine()
        appendLine("Design logic:")
        appendLine(plan.philosophyText)
        appendLine()
        appendLine("Equipment logic:")
        plan.equipmentCards.forEach {
            appendLine("- ${it.title}: ${it.body}")
        }
        appendLine()
        appendLine("Periodisation:")
        appendLine(plan.periodisationSubtitle)
        plan.blocks.forEach { block ->
            appendLine("- ${block.tag} / ${block.title}")
            block.rows.forEach { row -> appendLine("  - ${row.label}: ${row.value}") }
        }
        appendLine()
        appendLine("Session templates:")
        plan.days.forEach { day ->
            appendLine("Day ${day.code}: ${day.title}")
            appendLine(day.subtitle)
            day.phases.forEach { phase ->
                appendLine("  ${phase.title} - ${phase.subtitle}")
                phase.rows.forEach { row ->
                    appendLine("  - ${row.name}: sets ${row.sets}, reps ${row.reps}, target ${row.target}. Note: ${row.note}")
                    if (row.rationale != null) {
                        appendLine("    Rationale: ${row.rationale}")
                    }
                }
            }
            appendLine()
        }
        appendLine("Muscle coverage:")
        plan.muscleCards.forEach { card ->
            appendLine("- ${card.title}")
            card.rows.forEach { row -> appendLine("  - ${row.name}: ${row.source} (${row.widthPercent}%)") }
        }
        appendLine()
        appendLine("Progression rules:")
        plan.progressionCards.forEach { card ->
            appendLine("- ${card.title}")
            card.items.forEach { appendLine("  - $it") }
        }
        appendLine()
        appendLine("Training max calculator:")
        appendLine(plan.calculatorIntro)
        appendLine()
        appendLine("Intensity guide:")
        plan.intensityRows.forEach { row ->
            appendLine("- Week ${row.week}: ${row.block}, ${row.setsAndReps}, ${row.percent}, final set ${row.finalSet}, T2 ${row.calisthenics}")
        }
        appendLine()
        appendLine("Deload protocol:")
        appendLine(plan.deloadBody)
        appendLine()
        appendLine("Non-negotiables:")
        plan.tips.forEach { appendLine("- ${it.title}: ${it.body}") }
    }

    private fun dayA() = DayPlanData(
        code = "MON",
        title = "Day A — Squat · Horizontal Push · Glute Drive",
        subtitle = "Quad · Upper pec · Glute max · Lateral delt · Lats · Core",
        accent = AccentTone.Orange,
        chips = listOf(
            tag("Barbell", AccentTone.Orange),
            tag("Cable", AccentTone.Green),
            tag("Machine", AccentTone.Blue),
            tag("Calisthenics", AccentTone.Muted),
        ),
        phases = listOf(
            PhaseTableData(
                id = "day-a-warmup",
                title = "warm-up",
                subtitle = "8 min",
                accent = AccentTone.Muted,
                headers = listOf("Exercise", "Sets", "Reps", "Note"),
                rows = listOf(
                    ExerciseRowData("a-w1", "🤸", "Dead hang", "30 sec — decompress spine before loading", "2", "30 sec", "Spinal prep"),
                    ExerciseRowData("a-w2", "🤸", "Scapular pull-up", "Activate lats and depress scapulae before T1", "2", "8", "Lat activation"),
                    ExerciseRowData("a-w3", "🤸", "Goblet squat", "Light KB. Deep as possible, pause 1 sec at bottom", "2", "10", "Hip / ankle mob"),
                    ExerciseRowData("a-w4", "〰", "Band pull-apart", "Shoulder capsule prep before pressing", "2", "15", "Rotator cuff"),
                ),
            ),
            PhaseTableData(
                id = "day-a-t1",
                title = "T1 — barbell compounds",
                subtitle = "28–32 min (AMRAP final set each)",
                accent = AccentTone.Orange,
                headers = listOf("Exercise", "Sets", "Reps", "Intensity"),
                rows = listOf(
                    ExerciseRowData(
                        id = "a-t1-squat",
                        icon = "🏋",
                        name = "Barbell Back Squat",
                        note = "Brace hard, break at hips and knees simultaneously, full depth",
                        sets = "3–5",
                        reps = "Block reps",
                        target = "65–87% TM",
                        tags = listOf(tag("AMRAP", AccentTone.Orange), tag("why BB?", AccentTone.Blue, true)),
                        rationale = "The barbell back squat is irreplaceable here. It demands full-body co-ordination, axial loading that builds bone density, and a neurological demand no machine can replicate. The Smith machine removes the stabiliser demand that makes it functional. The leg press adds quad volume but not the same systemic training effect. This stays barbell.",
                    ),
                    ExerciseRowData(
                        id = "a-t1-bench",
                        icon = "🏋",
                        name = "Barbell Bench Press",
                        note = "Retract and depress scapulae. Controlled descent, leg drive on press",
                        sets = "3–5",
                        reps = "Block reps",
                        target = "65–87% TM",
                        tags = listOf(tag("AMRAP", AccentTone.Orange), tag("why BB?", AccentTone.Blue, true)),
                        rationale = "Barbell bench allows heavier absolute loads than dumbbells and requires greater chest stabilisation than a Smith machine. The T3 incline cable fly and cable crossover complement it by adding constant-tension upper chest isolation — the two tools work together rather than overlap.",
                    ),
                ),
            ),
            PhaseTableData(
                id = "day-a-t2",
                title = "T2 — calisthenics skill-strength",
                subtitle = "supersetted during T1 rest",
                accent = AccentTone.Muted,
                headers = listOf("Exercise", "Sets", "Reps", "Progression"),
                rows = listOf(
                    ExerciseRowData(
                        id = "a-t2-pullup",
                        icon = "🤸",
                        name = "Weighted Pull-Up",
                        note = "Dead hang start. Add weight when 3×8 achieved. Belt or DB between feet",
                        sets = "3",
                        reps = "5–8",
                        target = "BW → +5kg → +20kg+",
                        tags = listOf(tag("during squat rest", AccentTone.Green), tag("why not pulldown?", AccentTone.Blue, true)),
                        rationale = "A lat pulldown is a machine approximation of a pull-up. The pull-up requires the body to move through space, which demands far greater scapular control, core engagement, and stabiliser activation. For an advanced lifter who wants functional longevity, weighted pull-ups train relative strength — the ability to move your own bodyweight — which lat pulldowns cannot provide. The lat pulldown is useful for beginners or drop sets; for this programme it would be a downgrade.",
                    ),
                ),
            ),
            PhaseTableData(
                id = "day-a-t3",
                title = "T3 — accessories",
                subtitle = "18–22 min",
                accent = AccentTone.Blue,
                headers = listOf("Exercise", "Sets", "Reps", "Target"),
                rows = listOf(
                    ExerciseRowData(
                        id = "a-t3-hipthrust",
                        icon = "🏋",
                        name = "Barbell Hip Thrust",
                        note = "Bar padded across hips, upper back on bench. Full hip extension, 1-sec squeeze at top",
                        sets = "3",
                        reps = "10–12",
                        target = "Glute max (peak)",
                        tags = listOf(tag("why BB?", AccentTone.Blue, true)),
                        rationale = "The hip thrust produces peak glute activation at full hip extension — a position that squats and lunges never reach. The barbell allows progressive overloading far beyond what a machine hip thrust typically offers. This is the only exercise in the plan that directly targets this contractile position.",
                    ),
                    ExerciseRowData(
                        id = "a-t3-fly",
                        icon = "〰",
                        name = "High Cable Fly / Incline Cable Fly",
                        note = "Set cables high. Full stretch at bottom, hands touch at top. Constant tension throughout arc",
                        sets = "3",
                        reps = "12–15",
                        target = "Chest, upper pec",
                        tags = listOf(tag("why cable not DB?", AccentTone.Blue, true)),
                        rationale = "A dumbbell fly loses tension at the top of the movement. A cable fly maintains tension through the entire arc because the resistance vector always pulls toward the cable anchor. For chest isolation stimulus this is a meaningful difference, especially for the stretched position where most muscle damage and growth stimulus occurs.",
                    ),
                    ExerciseRowData(
                        id = "a-t3-legpress",
                        icon = "⚙",
                        name = "Leg Press",
                        note = "Feet shoulder-width, mid-plate. Full depth without lower back rounding. Supplemental quad volume",
                        sets = "3",
                        reps = "10–15",
                        target = "Quad volume",
                        tags = listOf(tag("why machine?", AccentTone.Blue, true)),
                        rationale = "After heavy squats, the spinal erectors and stabilisers are fatigued. The leg press allows additional quad volume with zero additional spinal compression — it continues the training stimulus without the same recovery cost. This is the only case where the machine version is genuinely superior to more barbell squats. Limited to 3 sets; this is a complement to squats, not a replacement.",
                    ),
                    ExerciseRowData(
                        id = "a-t3-lateral",
                        icon = "〰",
                        name = "Cable Lateral Raise",
                        note = "Single arm, cable at lowest pulley. Tension at bottom of range where DB provides none",
                        sets = "3",
                        reps = "12–15",
                        target = "Medial delt",
                        tags = listOf(tag("why cable not DB?", AccentTone.Blue, true)),
                        rationale = "A dumbbell lateral raise has zero tension at the start. A cable lateral raise from a low pulley loads the medial delt through the full range including the stretched bottom position. This is where most hypertrophy stimulus is concentrated. Cable wins clearly here.",
                    ),
                    ExerciseRowData(
                        id = "a-t3-facepull",
                        icon = "〰",
                        name = "Cable Face Pull",
                        note = "Rope attachment, eye height. External rotation emphasis. Never skip this",
                        sets = "2",
                        reps = "15–20",
                        target = "Rear delt, cuff",
                    ),
                ),
            ),
            PhaseTableData(
                id = "day-a-finisher",
                title = "optional finisher",
                subtitle = "5 min max — only if energy allows",
                accent = AccentTone.Brown,
                headers = listOf("Exercise", "Sets", "Reps", "Purpose"),
                rows = listOf(
                    ExerciseRowData(
                        id = "a-fin-kb",
                        icon = "🔔",
                        name = "KB Swing (Russian)",
                        note = "Hip hinge power. Not done if T1 or T3 left you genuinely fatigued. Optional — skip freely",
                        sets = "3",
                        reps = "15",
                        target = "Hip power, conditioning",
                    ),
                ),
            ),
        ),
    )

    private fun dayB() = DayPlanData(
        code = "WED",
        title = "Day B — Hinge · Vertical Push · Hamstring · Trap",
        subtitle = "Posterior chain · Overhead strength · Hamstring isolation · Upper trap · Calf · Dip skill",
        accent = AccentTone.Green,
        chips = listOf(
            tag("Barbell", AccentTone.Orange),
            tag("Machine", AccentTone.Blue),
            tag("Cable", AccentTone.Green),
            tag("Calisthenics", AccentTone.Muted),
        ),
        phases = listOf(
            PhaseTableData(
                id = "day-b-warmup",
                title = "warm-up",
                subtitle = "8 min",
                accent = AccentTone.Muted,
                headers = listOf("Exercise", "Sets", "Reps", "Note"),
                rows = listOf(
                    ExerciseRowData("b-w1", "🤸", "Cat-cow + thoracic rotation", "10 cat-cows then 10 rotations each side — spinal prep for hinge", "1", "10 + 10/side", "Spinal mobility"),
                    ExerciseRowData("b-w2", "🤸", "90/90 hip stretch", "Both hip positions. Key for deadlift hip mobility", "1", "60 sec/side", "Hip capsule"),
                    ExerciseRowData("b-w3", "🏋", "Romanian deadlift (bar only)", "Empty bar — groove the hinge pattern before loading", "2", "10", "Hinge pattern"),
                    ExerciseRowData("b-w4", "〰", "Band pull-apart + W-raise", "Superset: 12 pull-aparts into 10 W-raises — shoulder pre-hab before OHP", "2", "12 + 10", "Shoulder prep"),
                ),
            ),
            PhaseTableData(
                id = "day-b-t1",
                title = "T1 — barbell compounds",
                subtitle = "28–32 min",
                accent = AccentTone.Orange,
                headers = listOf("Exercise", "Sets", "Reps", "Intensity"),
                rows = listOf(
                    ExerciseRowData(
                        id = "b-t1-deadlift",
                        icon = "🏋",
                        name = "Conventional Deadlift",
                        note = "Reset every rep. Full tension before pull. Hinge, don't squat it",
                        sets = "2–4",
                        reps = "Block reps",
                        target = "65–87% TM",
                        tags = listOf(tag("AMRAP", AccentTone.Orange), tag("why BB?", AccentTone.Blue, true)),
                        rationale = "The conventional deadlift is the most complete posterior chain movement that exists. It taxes the entire kinetic chain from hands to feet, builds grip strength that no machine can replicate, and the psychological demand of pulling from a dead stop builds a quality of mental toughness that compounds over years. The Smith machine deadlift is a fundamentally different and inferior exercise.",
                    ),
                    ExerciseRowData(
                        id = "b-t1-ohp",
                        icon = "🏋",
                        name = "Barbell Overhead Press",
                        note = "Bar contacts upper chest at bottom. Brace hard. Slight layback at top is acceptable",
                        sets = "3–5",
                        reps = "Block reps",
                        target = "65–87% TM",
                        tags = listOf(tag("AMRAP", AccentTone.Orange)),
                    ),
                ),
            ),
            PhaseTableData(
                id = "day-b-t2",
                title = "T2 — calisthenics skill-strength",
                subtitle = "supersetted during T1 rest",
                accent = AccentTone.Muted,
                headers = listOf("Exercise", "Sets", "Reps", "Progression"),
                rows = listOf(
                    ExerciseRowData(
                        id = "b-t2-dip",
                        icon = "🤸",
                        name = "Weighted Parallel Bar Dip",
                        note = "Full ROM. Upper arm parallel to floor at bottom. Add weight at 3×10. Belt or DB",
                        sets = "3",
                        reps = "6–10",
                        target = "BW → +5kg → +30kg+",
                        tags = listOf(tag("during DL rest", AccentTone.Green)),
                    ),
                ),
            ),
            PhaseTableData(
                id = "day-b-t3",
                title = "T3 — accessories",
                subtitle = "18–22 min",
                accent = AccentTone.Blue,
                headers = listOf("Exercise", "Sets", "Reps", "Target"),
                rows = listOf(
                    ExerciseRowData(
                        id = "b-t3-hcurl",
                        icon = "⚙",
                        name = "Lying Hamstring Curl",
                        note = "Full stretch at bottom — don't cheat the range. Slow 3-sec eccentric",
                        sets = "3",
                        reps = "10–12",
                        target = "Hamstring (knee flex)",
                        tags = listOf(tag("why machine?", AccentTone.Blue, true)),
                        rationale = "Knee flexion under load cannot be replicated by a free weight exercise without compromising the movement. DB RDL trains the hamstring in the lengthened position but produces almost no stimulus in the shortened position. The lying hamstring curl is one of the few cases where the machine version has no viable free weight alternative. Critical for hamstring completeness and knee longevity.",
                    ),
                    ExerciseRowData(
                        id = "b-t3-shrug",
                        icon = "🏋",
                        name = "Barbell Shrug",
                        note = "Full depression at bottom, full elevation at top. No rolls — straight up. 1-sec hold",
                        sets = "3",
                        reps = "10–12",
                        target = "Upper trapezius",
                        tags = listOf(tag("why BB?", AccentTone.Blue, true)),
                        rationale = "The upper trapezius has no stimulus in any other exercise in this programme. Pendlay rows hit mid-trap; deadlifts hit trap isometrically. The barbell shrug allows heavier loading than any dumbbell option and is the most direct stimulus for the upper trap. Skipping direct trap work is one of the most common gaps in otherwise complete programmes.",
                    ),
                    ExerciseRowData(
                        id = "b-t3-curl",
                        icon = "〰",
                        name = "Cable Incline Curl (EZ bar or straight)",
                        note = "Incline cable curl on angled bench. Stretch at bottom, full supination at top. 2-sec eccentric",
                        sets = "3",
                        reps = "10–12",
                        target = "Bicep (stretch-biased)",
                    ),
                    ExerciseRowData(
                        id = "b-t3-pushdown",
                        icon = "〰",
                        name = "Cable Tricep Pushdown (rope)",
                        note = "Elbows fixed at sides. Full extension. Flare rope at bottom to hit all three heads",
                        sets = "3",
                        reps = "12–15",
                        target = "Tricep (all heads)",
                    ),
                    ExerciseRowData(
                        id = "b-t3-calf",
                        icon = "🤸",
                        name = "Single-leg Standing Calf Raise (step)",
                        note = "Full stretch at bottom every rep. Hold DB for load. Slow eccentric — calves respond to time under tension",
                        sets = "3",
                        reps = "15–20",
                        target = "Gastrocnemius, soleus",
                    ),
                    ExerciseRowData(
                        id = "b-t3-legraise",
                        icon = "🤸",
                        name = "Hanging Leg Raise (progress to L-sit)",
                        note = "Control the swing. Progress: knee raise → tucked → straight leg → L-sit hold",
                        sets = "3",
                        reps = "10–15",
                        target = "Core, hip flexors",
                    ),
                ),
            ),
        ),
    )

    private fun dayC() = DayPlanData(
        code = "FRI",
        title = "Day C — Row · Squat Variation · Rear Delt · Quad Iso",
        subtitle = "Horizontal pull · Upper back density · Quad isolation · Rear delt · Archer push-up skill · EZ curl",
        accent = AccentTone.Blue,
        chips = listOf(
            tag("Barbell", AccentTone.Orange),
            tag("Machine", AccentTone.Blue),
            tag("Cable", AccentTone.Green),
            tag("Calisthenics", AccentTone.Muted),
        ),
        phases = listOf(
            PhaseTableData(
                id = "day-c-warmup",
                title = "warm-up",
                subtitle = "8 min",
                accent = AccentTone.Muted,
                headers = listOf("Exercise", "Sets", "Reps", "Note"),
                rows = listOf(
                    ExerciseRowData("c-w1", "🤸", "Wall slides", "Arms on wall, slide up maintaining contact — thoracic extension and shoulder mobility", "2", "10", "Shoulder mob"),
                    ExerciseRowData("c-w2", "🤸", "Deep squat hold (BW)", "Hands out front for balance. Ankle and hip mobility for the squat variation to come", "2", "30 sec", "Ankle / hip"),
                    ExerciseRowData("c-w3", "🤸", "Pike push-up", "Shoulder warm-up. Keep hips high, head through at top", "2", "8", "Shoulder prep"),
                    ExerciseRowData("c-w4", "〰", "Band pull-apart", "Rear delt activation ahead of rowing", "2", "15", "Rear delt"),
                ),
            ),
            PhaseTableData(
                id = "day-c-t1",
                title = "T1 — barbell compounds",
                subtitle = "28–32 min",
                accent = AccentTone.Orange,
                headers = listOf("Exercise", "Sets", "Reps", "Intensity"),
                rows = listOf(
                    ExerciseRowData(
                        id = "c-t1-row",
                        icon = "🏋",
                        name = "Barbell Pendlay Row",
                        note = "Bar returns to floor each rep. Explosive pull to lower chest. Horizontal torso",
                        sets = "3–5",
                        reps = "Block reps",
                        target = "65–87% TM",
                        tags = listOf(tag("AMRAP", AccentTone.Orange), tag("why Pendlay?", AccentTone.Blue, true)),
                        rationale = "The Pendlay row has a dead stop each rep, which eliminates the momentum advantage of a standard bent-over row and ensures every rep is a true maximal horizontal pull. The reset also allows full lat stretch at the bottom — the lengthened position that drives most hypertrophy. A cable row provides similar constant tension but cannot be loaded as heavily as a barbell, and doesn't train the stabilisers the same way.",
                    ),
                    ExerciseRowData(
                        id = "c-t1-variation",
                        icon = "🏋",
                        name = "Front Squat or Paused Back Squat",
                        note = "Alternate monthly. Front squat = upright torso, massive quad demand. Paused = 2 sec at depth",
                        sets = "3–4",
                        reps = "Block reps",
                        target = "60–80% TM",
                        tags = listOf(tag("AMRAP", AccentTone.Orange), tag("why variation?", AccentTone.Blue, true)),
                        rationale = "Running the same squat pattern three days per week on an advanced lifter leads to rapid accommodation and CNS fatigue. The Friday squat variation provides a different loading stimulus: front squats shift more load to the quads and demand far greater thoracic extension and core bracing; paused squats eliminate the stretch reflex and increase time under tension. Both complement Monday's back squat rather than simply repeating it.",
                    ),
                ),
            ),
            PhaseTableData(
                id = "day-c-t2",
                title = "T2 — calisthenics skill-strength",
                subtitle = "supersetted during T1 rest",
                accent = AccentTone.Muted,
                headers = listOf("Exercise", "Sets", "Reps", "Progression"),
                rows = listOf(
                    ExerciseRowData(
                        id = "c-t2-archer",
                        icon = "🤸",
                        name = "Archer Push-Up → Ring Push-Up",
                        note = "Archer: wide stance, lean toward one arm, other arm straight. Progress to rings when 3×8/side mastered",
                        sets = "3",
                        reps = "6–10/side",
                        target = "Archer → Ring → Weighted ring",
                        tags = listOf(tag("during row rest", AccentTone.Green)),
                    ),
                ),
            ),
            PhaseTableData(
                id = "day-c-t3",
                title = "T3 — accessories",
                subtitle = "18–22 min",
                accent = AccentTone.Blue,
                headers = listOf("Exercise", "Sets", "Reps", "Target"),
                rows = listOf(
                    ExerciseRowData(
                        id = "c-t3-legext",
                        icon = "⚙",
                        name = "Leg Extension",
                        note = "Full extension, 1-sec hold at top. Slow eccentric. Terminal knee extension that no free weight provides",
                        sets = "3",
                        reps = "12–15",
                        target = "Quad (terminal ext.)",
                        tags = listOf(tag("why machine?", AccentTone.Blue, true)),
                        rationale = "The leg extension trains the rectus femoris in its shortened position — a stimulus that no barbell exercise provides. Squats load the quads at depth but near zero at full extension. The leg extension fills this gap, and research consistently shows superior quad hypertrophy from combining squat-pattern training with leg extensions versus either alone. It also strengthens the VMO, which supports knee tracking and long-term joint health.",
                    ),
                    ExerciseRowData(
                        id = "c-t3-reardelt",
                        icon = "〰",
                        name = "DB or Cable Rear Delt Fly",
                        note = "Chest supported on incline bench (DB) or bent-over cable. Elbows slightly bent, lead with elbows",
                        sets = "3",
                        reps = "12–15",
                        target = "Posterior delt",
                        tags = listOf(tag("why both fly AND face pull?", AccentTone.Blue, true)),
                        rationale = "Face pulls train the rear delt through external rotation — primarily the infraspinatus and teres minor. The rear delt fly trains the posterior deltoid through horizontal abduction — a different movement arc that produces different muscle fibre recruitment. Both are kept because they're not redundant: face pulls are shoulder health; rear delt flyes are rear delt mass and shape.",
                    ),
                    ExerciseRowData(
                        id = "c-t3-ez",
                        icon = "〰",
                        name = "EZ Bar Curl",
                        note = "Semi-supinated grip reduces wrist stress. Full stretch at bottom, full supination at top. 2-sec eccentric",
                        sets = "3",
                        reps = "8–10",
                        target = "Bicep (heavy)",
                        tags = listOf(tag("why EZ not DB?", AccentTone.Blue, true)),
                        rationale = "The EZ bar allows heavier loading than a dumbbell curl for most people, reduces radial deviation stress on the wrist compared to a straight bar, and allows both arms to be trained simultaneously for better progressive overload tracking. Better choice than DB for the primary bicep exercise; cable incline curl on Wednesday adds the stretch-biased complement.",
                    ),
                    ExerciseRowData(
                        id = "c-t3-ohext",
                        icon = "〰",
                        name = "Cable Overhead Tricep Extension (rope)",
                        note = "Cable behind head, elbows high and fixed. Long head of tricep is maximally stretched here — different stimulus from pushdown",
                        sets = "3",
                        reps = "12–15",
                        target = "Tricep long head",
                    ),
                    ExerciseRowData(
                        id = "c-t3-copenhagen",
                        icon = "🤸",
                        name = "Copenhagen Plank",
                        note = "Forearm on ground, top foot on bench. Adductor strength and hip stability. Progression: add a small hip dip",
                        sets = "2",
                        reps = "20–30 sec/side",
                        target = "Adductor, longevity",
                    ),
                    ExerciseRowData(
                        id = "c-t3-abwheel",
                        icon = "🤸",
                        name = "Ab Wheel Rollout",
                        note = "From knees first. Anti-extension core. The gold standard for core strength that transfers to all T1 lifts",
                        sets = "3",
                        reps = "8–10",
                        target = "Anti-extension core",
                    ),
                ),
            ),
        ),
    )
}
