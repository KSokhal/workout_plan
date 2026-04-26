package com.workout.workout_trainer.ui.explore

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.workout.workout_trainer.data.model.*

// Re-using the design language colors to match WorkoutTrainerApp.kt
private val Bg = Color(0xFFF5F2ED)
private val Ink = Color(0xFF1A1814)
private val SurfaceColor = Color(0xFFFFFFFF)
private val SurfaceAlt = Color(0xFFEEEAe3)
private val Border = Color(0xFFD8D2C8)
private val AccentOrange = Color(0xFFC8400A)
private val Muted = Color(0xFF7A7268)
private val Muted2 = Color(0xFF5A5248)

private fun displayStyle(fontSize: androidx.compose.ui.unit.TextUnit, lineHeight: androidx.compose.ui.unit.TextUnit) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Black,
    fontSize = fontSize,
    lineHeight = lineHeight,
)

private fun monoStyle(
    fontSize: androidx.compose.ui.unit.TextUnit,
    letterSpacing: androidx.compose.ui.unit.TextUnit = 0.sp,
    weight: FontWeight = FontWeight.Normal,
) = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = weight,
    fontSize = fontSize,
    letterSpacing = letterSpacing,
)

private fun bodyStyle(
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit = 18.sp,
    weight: FontWeight = FontWeight.Light,
) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = fontSize,
    lineHeight = lineHeight,
)

@Composable
fun ProgramExplorerScreen(viewModel: ProgramExplorerViewModel, modifier: Modifier = Modifier) {
    val programs by viewModel.programs.collectAsStateWithLifecycle()
    val weeks by viewModel.weeks.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()

    val selectedProgramId by viewModel.selectedProgramId.collectAsStateWithLifecycle()
    val selectedWeekId by viewModel.selectedWeekId.collectAsStateWithLifecycle()
    val selectedTemplateId by viewModel.selectedTemplateId.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Bg),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "PROGRAM EXPLORER",
                color = Muted,
                style = monoStyle(fontSize = 12.sp, letterSpacing = 2.sp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Available Programs",
                color = Ink,
                style = displayStyle(fontSize = 32.sp, lineHeight = 36.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Border, thickness = 2.dp)
        }

        items(programs, key = { it.id }) { program ->
            val isProgramSelected = program.id == selectedProgramId
            ProgramCard(
                program = program,
                isSelected = isProgramSelected,
                onClick = {
                    if (isProgramSelected) viewModel.selectProgram(null)
                    else viewModel.selectProgram(program)
                }
            )

            AnimatedVisibility(visible = isProgramSelected) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    weeks.forEach { week ->
                        val isWeekSelected = week.id == selectedWeekId
                        WeekCard(
                            week = week,
                            isSelected = isWeekSelected,
                            onClick = {
                                if (isWeekSelected) viewModel.selectWeek(null)
                                else viewModel.selectWeek(week)
                            }
                        )

                        AnimatedVisibility(visible = isWeekSelected) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                templates.forEach { template ->
                                    val isTemplateSelected = template.id == selectedTemplateId
                                    TemplateCard(
                                        template = template,
                                        isSelected = isTemplateSelected,
                                        onClick = {
                                            if (isTemplateSelected) viewModel.selectTemplate(null)
                                            else viewModel.selectTemplate(template)
                                        }
                                    )

                                    AnimatedVisibility(visible = isTemplateSelected) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (exercises.isEmpty()) {
                                                Text(
                                                    "No exercises found.",
                                                    color = Muted2,
                                                    style = bodyStyle(13.sp)
                                                )
                                            } else {
                                                exercises.forEach { exercise ->
                                                    ExerciseRow(exercise)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgramCard(program: Program, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Ink else SurfaceColor),
        border = BorderStroke(2.dp, Ink)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                program.name,
                color = if (isSelected) Bg else Ink,
                style = displayStyle(fontSize = 22.sp, lineHeight = 24.sp)
            )
            program.description?.let {
                Text(
                    it,
                    color = if (isSelected) Bg.copy(alpha = 0.7f) else Muted2,
                    style = bodyStyle(fontSize = 13.sp, lineHeight = 20.sp)
                )
            }
        }
    }
}

@Composable
private fun WeekCard(week: ProgramWeek, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) SurfaceAlt else SurfaceColor),
        border = BorderStroke(1.dp, if (isSelected) Ink else Border)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isSelected) AccentOrange else Bg)
                    .border(1.dp, Ink, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "W${week.weekNumber}",
                    color = if (isSelected) Color.White else Ink,
                    style = displayStyle(fontSize = 14.sp, lineHeight = 14.sp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Week ${week.weekNumber}", color = Ink, style = displayStyle(fontSize = 16.sp, lineHeight = 18.sp))
                week.notes?.let {
                    Text(it, color = Muted, style = monoStyle(fontSize = 11.sp))
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(template: WorkoutTemplate, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "DAY ${template.dayOfWeek}",
                    color = AccentOrange,
                    style = monoStyle(fontSize = 10.sp, letterSpacing = 1.sp, weight = FontWeight.Bold)
                )
                if (isSelected) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(AccentOrange))
                }
            }
            Text(template.name, color = Ink, style = bodyStyle(fontSize = 15.sp, weight = FontWeight.Bold))
            template.notes?.let {
                Text(it, color = Muted2, style = bodyStyle(fontSize = 12.sp))
            }
        }
    }
}

@Composable
private fun ExerciseRow(exercise: TemplateExercise) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceColor, RoundedCornerShape(4.dp))
            .border(1.dp, Border, RoundedCornerShape(4.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "${exercise.order}",
            color = Muted,
            style = monoStyle(fontSize = 12.sp, weight = FontWeight.Bold),
            modifier = Modifier.width(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Exercise ID: ${exercise.exerciseId}", // Real app would join exercise details later
                color = Ink,
                style = bodyStyle(fontSize = 14.sp, weight = FontWeight.Medium)
            )
            val details = buildString {
                exercise.sets?.let { append("$it Sets ") }
                if (exercise.getRepRangeDisplay().isNotEmpty()) {
                    append("× ${exercise.getRepRangeDisplay()} Reps ")
                }
                exercise.groupId?.let { append("• Superset $it") }
            }
            if (details.isNotBlank()) {
                Text(details, color = Muted2, style = monoStyle(fontSize = 11.sp))
            }
        }
    }
}
