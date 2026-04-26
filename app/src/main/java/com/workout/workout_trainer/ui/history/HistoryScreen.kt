package com.workout.workout_trainer.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.workout.workout_trainer.data.model.WorkoutSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
fun HistoryScreen(viewModel: HistoryViewModel, modifier: Modifier = Modifier) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Bg),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "HISTORY",
                color = Muted,
                style = monoStyle(fontSize = 12.sp, letterSpacing = 2.sp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Workout Log",
                color = Ink,
                style = displayStyle(fontSize = 32.sp, lineHeight = 36.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Border, thickness = 2.dp)
        }

        if (sessions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No workouts logged yet.",
                        color = Muted,
                        style = bodyStyle(fontSize = 14.sp)
                    )
                }
            }
        } else {
            items(sessions.sortedByDescending { it.date }) { session ->
                SessionCard(session)
            }
        }
    }
}

@Composable
private fun SessionCard(session: WorkoutSession) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    formatDate(session.date),
                    color = Ink,
                    style = bodyStyle(fontSize = 15.sp, weight = FontWeight.Medium)
                )
                session.duration?.let {
                    Text(
                        formatDuration(it),
                        color = AccentOrange,
                        style = monoStyle(fontSize = 12.sp, weight = FontWeight.Bold)
                    )
                }
            }
            session.workoutTemplateId?.let {
                Text(
                    "Template: ${it.takeLast(8)}",
                    color = Muted,
                    style = monoStyle(fontSize = 10.sp)
                )
            }
            session.notes?.let { note ->
                Divider(color = Border)
                Text(
                    note,
                    color = Muted2,
                    style = bodyStyle(fontSize = 12.sp)
                )
            }
        }
    }
}

private fun formatDate(timestamp: Double): String {
    return try {
        val date = Date(timestamp.toLong())
        SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(date)
    } catch (e: Exception) {
        "Unknown date"
    }
}

private fun formatDuration(seconds: Int): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return if (hours > 0) {
        "${hours}h ${minutes}m"
    } else {
        "${minutes}m"
    }
}
