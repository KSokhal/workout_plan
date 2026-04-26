package com.workout.workout_trainer.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.workout.workout_trainer.data.model.Program
import com.workout.workout_trainer.data.model.ProgramWeek
import com.workout.workout_trainer.data.model.TemplateExercise
import com.workout.workout_trainer.data.model.WorkoutTemplate
import com.workout.workout_trainer.data.repository.ProgramRepository
import com.workout.workout_trainer.data.repository.ProgramWeekRepository
import com.workout.workout_trainer.data.repository.TemplateExerciseRepository
import com.workout.workout_trainer.data.repository.WorkoutTemplateRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ProgramExplorerViewModel(
    private val programRepo: ProgramRepository,
    private val weekRepo: ProgramWeekRepository,
    private val templateRepo: WorkoutTemplateRepository,
    private val exerciseRepo: TemplateExerciseRepository
) : ViewModel() {

    private val _selectedProgramId = MutableStateFlow<String?>(null)
    val selectedProgramId = _selectedProgramId.asStateFlow()

    private val _selectedWeekId = MutableStateFlow<String?>(null)
    val selectedWeekId = _selectedWeekId.asStateFlow()

    private val _selectedTemplateId = MutableStateFlow<String?>(null)
    val selectedTemplateId = _selectedTemplateId.asStateFlow()

    val programs: StateFlow<List<Program>> = programRepo.subscribeToAllPrograms()
        .map { result -> result.getOrNull() ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val weeks: StateFlow<List<ProgramWeek>> = _selectedProgramId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else weekRepo.subscribeToProgramWeeks(id).map { it.getOrNull() ?: emptyList() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val templates: StateFlow<List<WorkoutTemplate>> = _selectedWeekId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else templateRepo.subscribeToTemplatesForWeek(id).map { it.getOrNull() ?: emptyList() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val exercises: StateFlow<List<TemplateExercise>> = _selectedTemplateId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else exerciseRepo.subscribeToTemplateExercises(id).map { it.getOrNull() ?: emptyList() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectProgram(program: Program?) {
        _selectedProgramId.value = program?.id
        _selectedWeekId.value = null
        _selectedTemplateId.value = null
    }

    fun selectWeek(week: ProgramWeek?) {
        _selectedWeekId.value = week?.id
        _selectedTemplateId.value = null
    }

    fun selectTemplate(template: WorkoutTemplate?) {
        _selectedTemplateId.value = template?.id
    }
}