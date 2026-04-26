package com.workout.workout_trainer.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workout.workout_trainer.data.model.WorkoutSession
import com.workout.workout_trainer.data.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(
    private val sessionRepo: WorkoutSessionRepository
) : ViewModel() {

    val sessions: StateFlow<List<WorkoutSession>> = sessionRepo.subscribeToAllSessions()
        .map { result -> result.getOrNull() ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
