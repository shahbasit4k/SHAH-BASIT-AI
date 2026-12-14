package com.example.data.ai

import kotlinx.coroutines.flow.Flow

interface AiRepository {
    val isPlaceholderMode: Boolean

    suspend fun sendChatPrompt(
        prompt: String,
        history: List<Pair<String, String>>,
        modelTier: AiModelTier,
        highThinking: Boolean
    ): AiChatResponse

    fun buildProjectWithAgents(
        prompt: String,
        targetPlatform: TargetPlatform,
        outputFormat: OutputFormat,
        modelTier: AiModelTier,
        highThinking: Boolean,
        existingProjectContext: String? = null
    ): Flow<AgentBuildProgress>

    suspend fun generateVoiceTurn(transcript: String): AiVoiceTurnResponse

    suspend fun synthesizeSpeech(text: String, expressive: Boolean): AiTtsResult

    suspend fun generatePreviewImage(
        prompt: String,
        resolution: ImageResolution
    ): AiImageResult
}
