package com.workout.workout_trainer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChatAuthor {
    User,
    Assistant,
    System,
}

data class ChatMessage(
    val id: Long,
    val author: ChatAuthor,
    val text: String,
)

sealed interface AssistantUiState {
    data object Idle : AssistantUiState
    data object Loading : AssistantUiState
    data class Ready(val backend: String, val modelPath: String) : AssistantUiState
    data class Missing(val modelPath: String) : AssistantUiState
    data class Error(val message: String) : AssistantUiState
}

data class WorkoutUiState(
    val plan: TrainingPlanData = WorkoutPlanData.plan,
    val draft: String = "",
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = 1L,
            author = ChatAuthor.Assistant,
            text = "Ask about a workout day, exercise rationale, progression, deloads, or use a weight x reps question for the calculator.",
        ),
    ),
    val assistantState: AssistantUiState = AssistantUiState.Idle,
    val isSending: Boolean = false,
)

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val assistant = LiteRtLmWorkoutAssistant(application)
    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    private var nextMessageId = 2L

    fun updateDraft(value: String) {
        _uiState.update { it.copy(draft = value) }
    }

    fun ensureAssistantReady() {
        val currentState = _uiState.value.assistantState
        if (currentState is AssistantUiState.Ready || currentState is AssistantUiState.Loading) {
            return
        }

        viewModelScope.launch {
            bootstrapAssistant()
        }
    }

    fun sendDraft() {
        val prompt = _uiState.value.draft.trim()
        if (prompt.isEmpty() || _uiState.value.isSending) {
            return
        }

        val userMessage = ChatMessage(nextId(), ChatAuthor.User, prompt)
        val deterministicAnswer = WorkoutAssistantSkills.maybeHandleDeterministically(prompt)
        if (deterministicAnswer != null) {
            _uiState.update {
                it.copy(
                    draft = "",
                    messages = it.messages + userMessage + ChatMessage(nextId(), ChatAuthor.Assistant, deterministicAnswer.text),
                )
            }
            return
        }

        viewModelScope.launch {
            val assistantState = when (val state = _uiState.value.assistantState) {
                is AssistantUiState.Ready -> state
                else -> bootstrapAssistant()
            }
            if (assistantState !is AssistantUiState.Ready) {
                return@launch
            }

            val assistantPlaceholder = ChatMessage(nextId(), ChatAuthor.Assistant, "")
            val followUpContext = latestPriorUserPrompt()

            _uiState.update {
                it.copy(
                    draft = "",
                    isSending = true,
                    messages = it.messages + userMessage + assistantPlaceholder,
                )
            }

            try {
                var built = ""
                assistant.sendMessageStream(prompt, followUpContext).collect { chunk ->
                    built += chunk
                    updateMessage(assistantPlaceholder.id, built)
                }
                if (built.isBlank()) {
                    updateMessage(assistantPlaceholder.id, "No response was generated.")
                }
            } catch (throwable: Throwable) {
                updateMessage(
                    assistantPlaceholder.id,
                    throwable.message ?: "Failed to generate a response.",
                )
            } finally {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }

    private suspend fun bootstrapAssistant(): AssistantUiState {
        _uiState.update { it.copy(assistantState = AssistantUiState.Loading) }
        val newState = when (val result = assistant.ensureReady()) {
            is ModelBootstrapResult.Ready -> AssistantUiState.Ready(result.backend, result.modelPath)
            is ModelBootstrapResult.Missing -> AssistantUiState.Missing(result.modelPath)
            is ModelBootstrapResult.Failure -> AssistantUiState.Error(result.message)
        }
        _uiState.update { it.copy(assistantState = newState) }
        return newState
    }

    private fun updateMessage(id: Long, text: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { message ->
                    if (message.id == id) {
                        message.copy(text = text)
                    } else {
                        message
                    }
                },
            )
        }
    }

    private fun latestPriorUserPrompt(): String? =
        _uiState.value.messages
            .asReversed()
            .firstOrNull { it.author == ChatAuthor.User }
            ?.text

    private fun nextId(): Long = nextMessageId++

    override fun onCleared() {
        assistant.close()
        super.onCleared()
    }
}
