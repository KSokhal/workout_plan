package com.workout.workout_trainer

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.LogSeverity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

sealed interface ModelBootstrapResult {
    data class Ready(val backend: String, val modelPath: String) : ModelBootstrapResult
    data class Missing(val modelPath: String) : ModelBootstrapResult
    data class Failure(val message: String) : ModelBootstrapResult
}

class LiteRtLmWorkoutAssistant(context: Context) {
    private val appContext = context.applicationContext
    private var engine: Engine? = null
    private var backendLabel: String? = null

    fun expectedModelPath(): String = modelFile().absolutePath

    suspend fun ensureReady(): ModelBootstrapResult = withContext(Dispatchers.IO) {
        val file = modelFile()
        if (!file.exists()) {
            return@withContext ModelBootstrapResult.Missing(file.absolutePath)
        }

        if (engine != null && backendLabel != null) {
            return@withContext ModelBootstrapResult.Ready(backendLabel.orEmpty(), file.absolutePath)
        }

        Engine.setNativeMinLogSeverity(LogSeverity.ERROR)

        val attempts = listOf(
            BackendAttempt("GPU") { Backend.GPU() },
            BackendAttempt("CPU") { Backend.CPU() },
        )

        val failures = mutableListOf<String>()
        for (attempt in attempts) {
            close()
            try {
                val newEngine = Engine(
                    EngineConfig(
                        modelPath = file.absolutePath,
                        backend = attempt.factory(),
                        cacheDir = appContext.cacheDir.path,
                    ),
                )
                newEngine.initialize()
                engine = newEngine
                backendLabel = attempt.label
                return@withContext ModelBootstrapResult.Ready(attempt.label, file.absolutePath)
            } catch (throwable: Throwable) {
                failures += "${attempt.label}: ${throwable.message ?: throwable::class.java.simpleName}"
            }
        }

        ModelBootstrapResult.Failure(
            message = failures.joinToString(separator = " | ").ifBlank { "Failed to initialize LiteRT-LM." },
        )
    }

    fun sendMessageStream(prompt: String, followUpUserPrompt: String? = null): Flow<String> = flow {
        val activeEngine = engine ?: error("Model is not initialized.")
        val routedPrompt = WorkoutAssistantSkills.buildRoutedPrompt(prompt, followUpUserPrompt)
        activeEngine.createConversation(
            ConversationConfig(
                systemInstruction = Contents.of(WorkoutAssistantSkills.systemInstruction()),
            ),
        ).use { conversation ->
            conversation.sendMessageAsync(routedPrompt).collect { emit(it.toString()) }
        }
    }.flowOn(Dispatchers.IO)

    fun close() {
        runCatching { engine?.close() }
        engine = null
        backendLabel = null
    }

    private fun modelFile(): File = File(
        requireNotNull(appContext.getExternalFilesDir(null)),
        MODEL_RELATIVE_PATH,
    )

    private data class BackendAttempt(
        val label: String,
        val factory: () -> Backend,
    )

    companion object {
        const val MODEL_RELATIVE_PATH = "models/gemma-4-e2b-it.litertlm"
    }
}
