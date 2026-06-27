package com.sumuptool.domain.prompt

import com.sumuptool.domain.model.SummaryType
import kotlin.test.Test
import kotlin.test.assertTrue

class PromptTemplatesTest {

    @Test
    fun systemPromptsAlwaysIncludeRole() {
        SummaryType.entries.forEach { t ->
            val sys = PromptTemplates.systemPrompt(t)
            assertTrue(sys.contains("SumUp"), "Prompt for $t missing role context")
        }
    }

    @Test
    fun userPromptContainsSource() {
        val src = "Some sample text to summarize."
        val user = PromptTemplates.userPrompt(src, SummaryType.SHORT)
        assertTrue(user.contains(src))
    }

    @Test
    fun chunkInstructionsMentionChunkIndex() {
        val s = PromptTemplates.chunkInstructions(SummaryType.NORMAL, chunkIndex = 2, totalChunks = 5)
        assertTrue(s.contains("2"))
        assertTrue(s.contains("5"))
    }
}