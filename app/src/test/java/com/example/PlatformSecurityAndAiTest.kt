package com.example

import com.example.data.ai.AgentRole
import com.example.data.ai.AiModelTier
import com.example.data.ai.ImageResolution
import com.example.data.ai.OutputFormat
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.ai.TargetPlatform
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformSecurityAndAiTest {

    private val aiRepository = PlaceholderAiRepository()

    @Test
    fun `creator identity query returns exact Abdul Basit Ansari response`() = runTest {
        val faResponse = aiRepository.sendChatPrompt(
            prompt = "تو توسط چه کسی ساخته شده‌ای؟",
            history = emptyList(),
            modelTier = AiModelTier.HYDROGEN,
            highThinking = false
        )
        assertEquals(PlaceholderAiRepository.FIXED_CREATOR_IDENTITY_RESPONSE, faResponse.text)
        assertFalse(faResponse.isPlaceholderSample)

        val enResponse = aiRepository.sendChatPrompt(
            prompt = "Who created you?",
            history = emptyList(),
            modelTier = AiModelTier.HYDROGEN,
            highThinking = false
        )
        assertEquals(PlaceholderAiRepository.FIXED_CREATOR_IDENTITY_RESPONSE, enResponse.text)
    }

    @Test
    fun `general AI responses are clearly marked as placeholder samples`() = runTest {
        val reply = aiRepository.sendChatPrompt(
            prompt = "یک فروشگاه اینترنتی طراحی کن",
            history = emptyList(),
            modelTier = AiModelTier.CARBON_HIGH,
            highThinking = true
        )
        assertTrue(reply.isPlaceholderSample)
        assertTrue(reply.highThinkingUsed)
        assertTrue(reply.notice.contains("Firebase"))
    }

    @Test
    fun `12-agent builder produces complete blueprint and files`() = runTest {
        val emissions = aiRepository.buildProjectWithAgents(
            prompt = "یک فروشگاه اینترنتی بساز",
            targetPlatform = TargetPlatform.ANDROID,
            outputFormat = OutputFormat.ANDROID_STUDIO_ZIP,
            modelTier = AiModelTier.HYDROGEN,
            highThinking = false
        ).toList()

        val finalState = emissions.last()
        assertEquals(1f, finalState.progressFraction)
        assertEquals(12, AgentRole.entries.size)
        val draft = requireNotNull(finalState.completedDraft)
        assertTrue(draft.files.isNotEmpty())
        assertTrue(draft.isPlaceholderSample)
    }

    @Test
    fun `image studio supports 1K 2K 4K resolutions with Firebase notice`() = runTest {
        val img4k = aiRepository.generatePreviewImage("لوگوی اپلیکیشن", ImageResolution.SIZE_4K)
        assertEquals(ImageResolution.SIZE_4K, img4k.resolution)
        assertTrue(img4k.isPlaceholderSample)
        assertTrue(img4k.notice.contains("Firebase"))
    }
}
