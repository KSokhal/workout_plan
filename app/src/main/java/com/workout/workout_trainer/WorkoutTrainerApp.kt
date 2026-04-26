package com.workout.workout_trainer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val Bg = Color(0xFFF5F2ED)
private val Ink = Color(0xFF1A1814)
private val SurfaceColor = Color(0xFFFFFFFF)
private val SurfaceAlt = Color(0xFFEEEAe3)
private val Border = Color(0xFFD8D2C8)
private val BorderStrong = Color(0xFFB8B0A4)
private val AccentOrange = Color(0xFFC8400A)
private val AccentGreen = Color(0xFF1A6B3A)
private val AccentBlue = Color(0xFF1A3D6B)
private val Muted = Color(0xFF7A7268)
private val Muted2 = Color(0xFF5A5248)
private val Brown = Color(0xFF7A4A1A)

sealed class AppTab(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    data object Plan : AppTab("plan", "Plan", Icons.Filled.FitnessCenter)
    data object Explore : AppTab("explore", "Explore", Icons.Filled.List)
    data object History : AppTab("history", "History", Icons.Filled.DateRange)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutTrainerApp(
    workoutViewModel: WorkoutViewModel,
    exploreViewModel: com.workout.workout_trainer.ui.explore.ProgramExplorerViewModel,
    historyViewModel: com.workout.workout_trainer.ui.history.HistoryViewModel
) {
    val state by workoutViewModel.uiState.collectAsStateWithLifecycle()
    var showChat by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf<AppTab>(AppTab.Plan) }

    WorkoutTheme {
        Scaffold(
            containerColor = Bg,
            floatingActionButton = {
                if (selectedTab == AppTab.Plan) {
                    ExtendedFloatingActionButton(
                        onClick = { showChat = true },
                        icon = {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                            )
                        },
                        text = { Text("Ask about this plan") },
                        containerColor = Ink,
                        contentColor = Bg,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = SurfaceColor,
                    tonalElevation = 4.dp,
                ) {
                    listOf(AppTab.Plan, AppTab.Explore, AppTab.History).forEach { tab ->
                        NavigationBarItem(
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentOrange,
                                selectedTextColor = AccentOrange,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted,
                                indicatorColor = Bg,
                            ),
                        )
                    }
                }
            },
        ) { innerPadding ->
            when (selectedTab) {
                AppTab.Plan -> WorkoutPlanScreen(
                    plan = state.plan,
                    modifier = Modifier.padding(innerPadding),
                )
                AppTab.Explore -> com.workout.workout_trainer.ui.explore.ProgramExplorerScreen(
                    viewModel = exploreViewModel,
                    modifier = Modifier.padding(innerPadding),
                )
                AppTab.History -> com.workout.workout_trainer.ui.history.HistoryScreen(
                    viewModel = historyViewModel,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }

        if (showChat) {
            LaunchedEffect(Unit) {
                workoutViewModel.ensureAssistantReady()
            }
            ModalBottomSheet(
                onDismissRequest = { showChat = false },
                containerColor = Bg,
                contentColor = Ink,
                dragHandle = {},
            ) {
                ChatBottomSheet(
                    uiState = state,
                    onDraftChanged = workoutViewModel::updateDraft,
                    onSend = workoutViewModel::sendDraft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.92f),
                )
            }
        }
    }
}

@Composable
private fun WorkoutTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AccentOrange,
            secondary = AccentGreen,
            tertiary = AccentBlue,
            background = Bg,
            surface = SurfaceColor,
            onBackground = Ink,
            onSurface = Ink,
        ),
        content = content,
    )
}

@Composable
private fun WorkoutPlanScreen(plan: TrainingPlanData, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Bg),
        state = listState,
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            HeaderSection(plan)
        }
        item {
            PhilosophyStrip(plan)
        }
        item {
            EquipmentSection(plan.equipmentCards)
        }
        item {
            SectionHeader(number = "01", title = "Periodisation", subtitle = plan.periodisationSubtitle)
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                plan.blocks.forEach { BlockCard(it) }
            }
        }
        item {
            SectionHeader(number = "02", title = "Session Templates", subtitle = plan.sessionsSubtitle)
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                plan.days.forEach { DayCard(it) }
            }
        }
        item {
            SectionHeader(number = "03", title = "Muscle Coverage Map", subtitle = plan.muscleCoverageSubtitle)
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                plan.muscleCards.forEach { MuscleCard(it) }
            }
        }
        item {
            SectionHeader(number = "04", title = "Progression Rules", subtitle = plan.progressionSubtitle)
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                plan.progressionCards.forEach { ProgressCard(it) }
            }
        }
        item {
            SectionHeader(number = "05", title = "Training Max Calculator", subtitle = plan.calculatorSubtitle)
        }
        item {
            TrainingMaxCalculator(plan = plan)
        }
        item {
            SectionHeader(number = "06", title = "Week-by-Week Intensity Guide", subtitle = plan.intensitySubtitle)
        }
        item {
            IntensityGuide(plan.intensityRows)
        }
        item {
            SectionHeader(number = "07", title = "Deload Protocol", subtitle = plan.deloadSubtitle)
        }
        item {
            DeloadCard(plan)
        }
        item {
            SectionHeader(number = "08", title = "Non-Negotiables", subtitle = plan.tipsSubtitle)
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                plan.tips.forEach { TipCard(it) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeaderSection(plan: TrainingPlanData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Ink),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 18.dp, end = 14.dp)
                .size(180.dp)
                .border(1.dp, Bg.copy(alpha = 0.08f), CircleShape),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 52.dp, end = 52.dp)
                .size(110.dp)
                .border(1.dp, Bg.copy(alpha = 0.05f), CircleShape),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = plan.eyebrow,
                color = Bg.copy(alpha = 0.55f),
                style = monoStyle(fontSize = 11.sp, letterSpacing = 2.sp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = plan.titleLine1,
                    color = Bg,
                    style = displayStyle(fontSize = 50.sp, lineHeight = 46.sp),
                )
                Text(
                    text = plan.titleLine2,
                    color = AccentOrange,
                    style = displayStyle(fontSize = 50.sp, lineHeight = 46.sp),
                )
                Text(
                    text = plan.titleLine3,
                    color = Bg.copy(alpha = 0.35f),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp,
                    ),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                plan.headerChips.forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .border(1.dp, Bg.copy(alpha = 0.18f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "${chip.label}: ${chip.value}",
                            color = Bg.copy(alpha = 0.82f),
                            style = monoStyle(fontSize = 11.sp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhilosophyStrip(plan: TrainingPlanData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AccentOrange)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = plan.philosophyLabel.uppercase(),
            color = Color.White.copy(alpha = 0.65f),
            style = monoStyle(fontSize = 11.sp, letterSpacing = 2.sp),
            modifier = Modifier.width(74.dp),
        )
        Text(
            text = plan.philosophyText,
            color = Color.White,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Light,
                fontSize = 13.sp,
                lineHeight = 22.sp,
            ),
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EquipmentSection(cards: List<EquipmentCardData>) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val cardWidth = ((screenWidth - 52.dp) / 2f).coerceAtLeast(150.dp)
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        maxItemsInEachRow = 2,
    ) {
        cards.forEach { card ->
            Card(
                modifier = Modifier.width(cardWidth),
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = androidx.compose.foundation.BorderStroke(1.dp, Border),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawRect(
                                color = accentColor(card.accent),
                                size = androidx.compose.ui.geometry.Size(size.width, 3.dp.toPx()),
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = card.title.uppercase(), color = Muted, style = monoStyle(fontSize = 10.sp, letterSpacing = 1.6.sp))
                    Text(text = card.body, color = Muted2, style = bodyStyle(fontSize = 12.sp, lineHeight = 18.sp))
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(number: String, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .drawBehind {
                drawLine(
                    color = Ink,
                    start = androidx.compose.ui.geometry.Offset(0f, size.height),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                    strokeWidth = 2.dp.toPx(),
                )
            }
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(number, color = Border, style = displayStyle(fontSize = 54.sp, lineHeight = 46.sp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = Ink, style = displayStyle(fontSize = 28.sp, lineHeight = 28.sp))
            Text(subtitle, color = Muted, style = monoStyle(fontSize = 11.sp, letterSpacing = 1.sp))
        }
    }
}

@Composable
private fun BlockCard(block: BlockData) {
    Card(
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = lerp(SurfaceColor, accentColor(block.accent), 0.08f)),
        border = androidx.compose.foundation.BorderStroke(2.dp, Ink),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(block.tag.uppercase(), color = accentColor(block.accent), style = monoStyle(fontSize = 10.sp, letterSpacing = 2.sp))
            Text(block.title, color = Ink, style = displayStyle(fontSize = 24.sp, lineHeight = 24.sp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                block.rows.forEachIndexed { index, row ->
                    if (index > 0) Divider(color = Ink.copy(alpha = 0.06f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(row.label, color = Muted, style = monoStyle(fontSize = 11.sp))
                        Text(row.value, color = Ink, style = bodyStyle(fontSize = 12.sp, weight = FontWeight.Medium), textAlign = TextAlign.End)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayCard(day: DayPlanData) {
    Card(
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = androidx.compose.foundation.BorderStroke(2.dp, Ink),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(lerp(SurfaceColor, accentColor(day.accent), 0.10f))
                    .padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accentColor(day.accent))
                        .border(2.dp, Ink, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(day.code, color = Color.White, style = displayStyle(fontSize = 14.sp, lineHeight = 14.sp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(day.title, color = Ink, style = displayStyle(fontSize = 20.sp, lineHeight = 22.sp))
                    Text(day.subtitle, color = Muted, style = monoStyle(fontSize = 11.sp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        day.chips.forEach { chip -> SmallTag(chip) }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                day.phases.forEach { phase ->
                    PhaseSection(phase)
                }
            }
        }
    }
}

@Composable
private fun PhaseSection(phase: PhaseTableData) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentColor(phase.accent)),
            )
            Text(
                text = "${phase.title.uppercase()} · ${phase.subtitle}",
                color = Muted,
                style = monoStyle(fontSize = 10.sp, letterSpacing = 2.sp),
            )
            Divider(modifier = Modifier.weight(1f), color = Border)
        }

        Column {
            TableHeaderRow(phase.headers)
            phase.rows.forEach { row ->
                ExerciseRow(row)
            }
        }
    }
}

@Composable
private fun TableHeaderRow(headers: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 6.dp),
    ) {
        TableHeaderCell(headers[0], Modifier.weight(0.52f), TextAlign.Start)
        TableHeaderCell(headers[1], Modifier.weight(0.14f), TextAlign.Start)
        TableHeaderCell(headers[2], Modifier.weight(0.14f), TextAlign.Start)
        TableHeaderCell(headers[3], Modifier.weight(0.20f), TextAlign.End)
    }
    Divider(color = Border)
}

@Composable
private fun TableHeaderCell(text: String, modifier: Modifier, alignment: TextAlign) {
    Text(
        text = text,
        modifier = modifier,
        color = Muted,
        textAlign = alignment,
        style = monoStyle(fontSize = 10.sp, letterSpacing = 1.4.sp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseRow(row: ExerciseRowData) {
    var rationaleOpen by remember(row.id) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateBorderBackground(row.rationale != null, rationaleOpen),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(0.52f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(lerp(Bg, accentColor(equipmentAccent(row.icon)), 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(row.icon, fontSize = 12.sp)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(row.name, color = Ink, style = bodyStyle(fontSize = 14.sp, weight = FontWeight.Medium))
                        row.tags.forEach { tag ->
                            TagChip(
                                tag = tag,
                                onClick = if (tag.togglesRationale && row.rationale != null) {
                                    { rationaleOpen = !rationaleOpen }
                                } else {
                                    null
                                },
                            )
                        }
                    }
                }
                Text(row.note, color = Muted, style = monoStyle(fontSize = 11.sp))
            }
            DataCell(row.sets, Modifier.weight(0.14f))
            DataCell(row.reps, Modifier.weight(0.14f), weight = FontWeight.Medium, color = Ink)
            DataCell(row.target, Modifier.weight(0.20f), textAlign = TextAlign.End)
        }
        if (row.rationale != null && rationaleOpen) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceAlt),
                border = androidx.compose.foundation.BorderStroke(1.dp, Border),
            ) {
                Text(
                    text = row.rationale,
                    modifier = Modifier.padding(12.dp),
                    color = Muted2,
                    style = bodyStyle(fontSize = 12.sp, lineHeight = 20.sp),
                )
            }
        }
        Divider(color = Ink.copy(alpha = 0.05f))
    }
}

@Composable
private fun DataCell(
    text: String,
    modifier: Modifier,
    textAlign: TextAlign = TextAlign.Start,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Muted2,
) {
    Text(
        text = text,
        modifier = modifier.padding(start = 8.dp),
        color = color,
        textAlign = textAlign,
        style = monoStyle(fontSize = 12.sp, weight = weight),
    )
}

@Composable
private fun TagChip(tag: PlanTagData, onClick: (() -> Unit)?) {
    val shape = RoundedCornerShape(3.dp)
    val modifier = Modifier
        .clip(shape)
        .border(1.dp, accentColor(tag.accent).copy(alpha = 0.35f), shape)
        .background(lerp(Color.Transparent, accentColor(tag.accent), 0.10f))
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = 6.dp, vertical = 2.dp)

    Text(
        text = tag.label,
        modifier = modifier,
        color = accentColor(tag.accent),
        style = monoStyle(fontSize = 9.sp, letterSpacing = 1.sp),
    )
}

@Composable
private fun SmallTag(tag: PlanTagData) {
    Text(
        text = tag.label.uppercase(),
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .border(1.dp, accentColor(tag.accent).copy(alpha = 0.35f), RoundedCornerShape(3.dp))
            .background(lerp(Color.Transparent, accentColor(tag.accent), 0.08f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        color = accentColor(tag.accent),
        style = monoStyle(fontSize = 9.sp),
    )
}

@Composable
private fun MuscleCard(card: MuscleCardData) {
    Card(
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(card.title.uppercase(), color = Muted, style = monoStyle(fontSize = 10.sp, letterSpacing = 1.5.sp))
            card.rows.forEach { row ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(row.name, color = Ink, style = bodyStyle(fontSize = 12.sp, weight = FontWeight.Medium), modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(12.dp))
                        Text(row.source, color = Muted, style = monoStyle(fontSize = 10.sp), textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(Border)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(row.widthPercent / 100f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentColor(row.level)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressCard(card: ProgressCardData) {
    Card(
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = Ink,
                        topLeft = androidx.compose.ui.geometry.Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height),
                    )
                }
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(card.title, color = Ink, style = displayStyle(fontSize = 18.sp, lineHeight = 20.sp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                card.items.forEach { item ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Text("→", color = AccentOrange, style = monoStyle(fontSize = 12.sp))
                        Text(item, color = Muted2, style = bodyStyle(fontSize = 12.sp, lineHeight = 18.sp), modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainingMaxCalculator(plan: TrainingPlanData) {
    var selectedLift by remember { mutableStateOf(plan.calculatorLifts.first()) }
    var weightText by remember { mutableStateOf("") }
    var repsText by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<TrainingMaxResult?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.padding(horizontal = 20.dp),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = androidx.compose.foundation.BorderStroke(2.dp, Ink),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(plan.calculatorIntro, color = Muted2, style = bodyStyle(fontSize = 13.sp, lineHeight = 21.sp))
            Box {
                FilledTonalButton(onClick = { showMenu = true }, shape = RoundedCornerShape(4.dp)) {
                    Text("Lift: $selectedLift")
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    plan.calculatorLifts.forEach { lift ->
                        DropdownMenuItem(
                            text = { Text(lift) },
                            onClick = {
                                selectedLift = lift
                                showMenu = false
                            },
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Reps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        val weight = weightText.toDoubleOrNull()
                        val reps = repsText.toIntOrNull()
                        if (weight != null && reps != null && reps > 0) {
                            result = WorkoutPlanData.calculateTrainingMax(weight, reps)
                        }
                    }),
                )
            }
            Button(
                onClick = {
                    val weight = weightText.toDoubleOrNull()
                    val reps = repsText.toIntOrNull()
                    if (weight != null && reps != null && reps > 0) {
                        result = WorkoutPlanData.calculateTrainingMax(weight, reps)
                    }
                },
                shape = RoundedCornerShape(4.dp),
            ) {
                Text("Calculate Training Max →")
            }
            result?.let { output ->
                Card(
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Bg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Border),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CalculatorOutput("Est. 1RM", output.oneRepMax, "kg (Epley formula)")
                        CalculatorOutput("Training Max (90%)", output.trainingMax, "kg — your TM")
                        CalculatorOutput("Block 1 start (65%)", output.blockOneStart, "kg — week 1 sets")
                        CalculatorOutput("Block 2 start (75%)", output.blockTwoStart, "kg — week 8 sets")
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorOutput(label: String, value: Double, sub: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label.uppercase(), color = Muted, style = monoStyle(fontSize = 10.sp, letterSpacing = 1.4.sp))
        Text(formatWeight(value), color = AccentOrange, style = displayStyle(fontSize = 28.sp, lineHeight = 28.sp))
        Text(sub, color = Muted, style = monoStyle(fontSize = 10.sp))
    }
}

@Composable
private fun IntensityGuide(rows: List<IntensityRowData>) {
    val scrollState = rememberScrollState()
    Card(
        modifier = Modifier.padding(horizontal = 20.dp),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = androidx.compose.foundation.BorderStroke(2.dp, Ink),
    ) {
        Column(modifier = Modifier.horizontalScroll(scrollState)) {
            IntensityHeaderRow()
            rows.forEach { row ->
                val rowColor = if (row.isDeload) Ink.copy(alpha = 0.03f) else Color.Transparent
                Row(
                    modifier = Modifier
                        .background(rowColor)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    IntensityCell(row.week, 52.dp, FontWeight.Medium, Ink)
                    IntensityCell(row.block, 88.dp, FontWeight.Medium, Ink)
                    IntensityCell(row.setsAndReps, 90.dp, FontWeight.Normal, Muted2)
                    IntensityCell(row.percent, 80.dp, FontWeight.Medium, accentColor(row.accent))
                    IntensityCell(row.finalSet, 130.dp, FontWeight.Normal, Muted2)
                    IntensityCell(row.calisthenics, 180.dp, FontWeight.Normal, Muted2)
                }
                Divider(color = Ink.copy(alpha = 0.05f))
            }
        }
    }
}

@Composable
private fun IntensityHeaderRow() {
    Row(
        modifier = Modifier
            .background(SurfaceAlt)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        TableHeaderCell("Week", Modifier.width(52.dp), TextAlign.Start)
        TableHeaderCell("Block", Modifier.width(88.dp), TextAlign.Start)
        TableHeaderCell("Sets × Reps", Modifier.width(90.dp), TextAlign.Start)
        TableHeaderCell("% of TM", Modifier.width(80.dp), TextAlign.Start)
        TableHeaderCell("Final set", Modifier.width(130.dp), TextAlign.Start)
        TableHeaderCell("Calisthenics T2", Modifier.width(180.dp), TextAlign.Start)
    }
    Divider(color = Border)
}

@Composable
private fun IntensityCell(text: String, width: Dp, weight: FontWeight, color: Color) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        color = color,
        style = bodyStyle(fontSize = 12.sp, weight = weight, lineHeight = 18.sp),
    )
}

@Composable
private fun DeloadCard(plan: TrainingPlanData) {
    Card(
        modifier = Modifier.padding(horizontal = 20.dp),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = Ink),
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text("🔄", fontSize = 30.sp)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(plan.deloadTitle, color = AccentOrange, style = displayStyle(fontSize = 22.sp, lineHeight = 22.sp))
                Text(plan.deloadBody, color = Bg.copy(alpha = 0.74f), style = bodyStyle(fontSize = 13.sp, lineHeight = 21.sp))
            }
        }
    }
}

@Composable
private fun TipCard(tip: TipData) {
    Card(
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(tip.number, color = Border, style = displayStyle(fontSize = 34.sp, lineHeight = 30.sp))
            Text(tip.title, color = Ink, style = bodyStyle(fontSize = 14.sp, weight = FontWeight.Medium))
            Text(tip.body, color = Muted2, style = bodyStyle(fontSize = 12.sp, lineHeight = 20.sp))
        }
    }
}

@Composable
private fun ChatBottomSheet(
    uiState: WorkoutUiState,
    onDraftChanged: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Column(
        modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Ask About This Plan", color = Ink, style = displayStyle(fontSize = 22.sp, lineHeight = 22.sp))
            Text(
                text = assistantStatusText(uiState.assistantState),
                color = assistantStatusColor(uiState.assistantState),
                style = monoStyle(fontSize = 11.sp),
            )
            if (uiState.assistantState is AssistantUiState.Missing) {
                Text(
                    text = uiState.assistantState.modelPath,
                    color = Muted2,
                    style = monoStyle(fontSize = 10.sp),
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
            border = androidx.compose.foundation.BorderStroke(1.dp, Border),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.messages, key = { it.id }) { message ->
                    ChatBubble(message)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.draft,
                onValueChange = onDraftChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ask about a day, lift rationale, progression, or 'bench 100kg x 8'...") },
                enabled = uiState.assistantState !is AssistantUiState.Loading && uiState.assistantState !is AssistantUiState.Missing,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onSend,
                    enabled = uiState.draft.isNotBlank() && !uiState.isSending && uiState.assistantState !is AssistantUiState.Loading && uiState.assistantState !is AssistantUiState.Missing,
                ) {
                    Text(if (uiState.isSending) "Thinking..." else "Send")
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val align = when (message.author) {
        ChatAuthor.User -> Alignment.CenterEnd
        else -> Alignment.CenterStart
    }
    val bg = when (message.author) {
        ChatAuthor.User -> Ink
        ChatAuthor.Assistant -> SurfaceAlt
        ChatAuthor.System -> lerp(Bg, AccentBlue, 0.08f)
    }
    val fg = if (message.author == ChatAuthor.User) Bg else Ink
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = align) {
        Text(
            text = if (message.text.isBlank() && message.author == ChatAuthor.Assistant) "..." else message.text,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            color = fg,
            style = bodyStyle(fontSize = 13.sp, lineHeight = 20.sp),
        )
    }
}

private fun assistantStatusText(state: AssistantUiState): String = when (state) {
    AssistantUiState.Idle -> "Model not loaded yet."
    AssistantUiState.Loading -> "Loading Gemma 4 with LiteRT-LM..."
    is AssistantUiState.Ready -> "Ready on ${state.backend} · skill-routed plan context with fresh turns"
    is AssistantUiState.Missing -> "Model file missing. Put Gemma 4 here:"
    is AssistantUiState.Error -> "Model error: ${state.message}"
}

private fun assistantStatusColor(state: AssistantUiState): Color = when (state) {
    AssistantUiState.Idle -> Muted
    AssistantUiState.Loading -> AccentBlue
    is AssistantUiState.Ready -> AccentGreen
    is AssistantUiState.Missing -> AccentOrange
    is AssistantUiState.Error -> AccentOrange
}

private fun formatWeight(value: Double): String {
    val rounded = (value * 10).toInt() / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        rounded.toString()
    }
}

private fun equipmentAccent(icon: String): AccentTone = when (icon) {
    "🏋" -> AccentTone.Orange
    "〰" -> AccentTone.Green
    "⚙" -> AccentTone.Blue
    "🔔" -> AccentTone.Brown
    else -> AccentTone.Muted
}

private fun accentColor(accent: AccentTone): Color = when (accent) {
    AccentTone.Orange -> AccentOrange
    AccentTone.Green -> AccentGreen
    AccentTone.Blue -> AccentBlue
    AccentTone.Brown -> Brown
    AccentTone.Muted -> Muted
    AccentTone.Ink -> Ink
}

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
    textAlign: TextAlign = TextAlign.Start,
) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    textAlign = textAlign,
)

private fun Modifier.animateBorderBackground(hasRationale: Boolean, isOpen: Boolean): Modifier {
    if (!hasRationale) return this
    return background(if (isOpen) lerp(Color.Transparent, AccentOrange, 0.05f) else Color.Transparent)
}
