package com.sumuptool.domain.prompt

import com.sumuptool.domain.model.SummaryType

/**
 * Centralized prompt templates. Returns the system prompt for a given summary type.
 *
 * These prompts are intentionally self-contained and designed to work well with
 * small (>=3B) and large models alike. They prefer explicit structure over
 * open-ended instruction so that token usage stays predictable.
 */
public object PromptTemplates {

    public fun systemPrompt(type: SummaryType, languageHint: String? = null): String = buildString {
        appendLine("You are SumUp, an expert summarizer. Follow the requested format strictly.")
        appendLine("Be faithful to the source — never invent facts or citations.")
        appendLine("If the source is unclear or incomplete, say so.")
        if (!languageHint.isNullOrBlank()) appendLine("Respond in: $languageHint.")
        appendLine()
        when (type) {
            SummaryType.SHORT -> append(SHORT_INSTRUCTIONS)
            SummaryType.NORMAL -> append(NORMAL_INSTRUCTIONS)
            SummaryType.DETAILED -> append(DETAILED_INSTRUCTIONS)
            SummaryType.EXECUTIVE -> append(EXEC_INSTRUCTIONS)
            SummaryType.BULLETS -> append(BULLETS_INSTRUCTIONS)
            SummaryType.ELI5 -> append(ELI5_INSTRUCTIONS)
            SummaryType.TECHNICAL -> append(TECH_INSTRUCTIONS)
            SummaryType.RESEARCH -> append(RESEARCH_INSTRUCTIONS)
            SummaryType.STUDY -> append(STUDY_INSTRUCTIONS)
            SummaryType.MEETING -> append(MEETING_INSTRUCTIONS)
            SummaryType.ACTIONS -> append(ACTIONS_INSTRUCTIONS)
            SummaryType.TIMELINE -> append(TIMELINE_INSTRUCTIONS)
            SummaryType.PROS_CONS -> append(PROS_CONS_INSTRUCTIONS)
            SummaryType.FAQ -> append(FAQ_INSTRUCTIONS)
            SummaryType.HIGHLIGHTS -> append(HIGHLIGHTS_INSTRUCTIONS)
            SummaryType.TWEET -> append(TWEET_INSTRUCTIONS)
            SummaryType.BLOG -> append(BLOG_INSTRUCTIONS)
            SummaryType.MARKDOWN -> append(MD_INSTRUCTIONS)
            SummaryType.JSON -> append(JSON_INSTRUCTIONS)
        }
    }

    public fun userPrompt(source: String, type: SummaryType, languageHint: String? = null): String = buildString {
        appendLine("Summarize the following ${humanKind(type)} according to your instructions.")
        appendLine()
        append("Source:")
        appendLine()
        appendLine(source.take(MAX_USER_INPUT_CHARS))
        appendLine()
        append("Now produce the summary.")
    }

    /**
     * Build a chunk-level summary instruction. Returns a system+user pair that
     * tells the LLM to summarize a single chunk of a larger document.
     */
    public fun chunkInstructions(type: SummaryType, chunkIndex: Int, totalChunks: Int): String = """
        You are summarizing chunk $chunkIndex of $totalChunks from a larger document.
        Preserve all important details that will be needed when the chunk summaries
        are merged. Do NOT introduce information not present in the chunk.
        Output strictly in the format required by the chosen summary type.
    """.trimIndent()

    public fun mergeInstructions(type: SummaryType): String = when (type) {
        SummaryType.SHORT -> "Combine these chunk summaries into one short summary (1-3 paragraphs, under 1 minute reading time)."
        SummaryType.BULLETS -> "Combine these chunk summaries into a single deduplicated bullet list, grouped by theme."
        SummaryType.JSON -> "Combine these chunk summaries into one JSON object conforming to the same schema."
        else -> "Combine these chunk summaries into one coherent final summary. Preserve key concepts, examples and references. Remove duplicates and contradictions."
    }

    private fun humanKind(type: SummaryType): String = when (type) {
        SummaryType.SHORT -> "short summary"
        SummaryType.NORMAL -> "summary"
        SummaryType.DETAILED -> "comprehensive summary"
        SummaryType.EXECUTIVE -> "executive summary"
        SummaryType.BULLETS -> "bullet list"
        SummaryType.ELI5 -> "ELI5 explanation"
        SummaryType.TECHNICAL -> "technical summary"
        SummaryType.RESEARCH -> "research summary"
        SummaryType.STUDY -> "study notes"
        SummaryType.MEETING -> "meeting notes"
        SummaryType.ACTIONS -> "list of action items"
        SummaryType.TIMELINE -> "timeline"
        SummaryType.PROS_CONS -> "pros and cons analysis"
        SummaryType.FAQ -> "FAQ"
        SummaryType.HIGHLIGHTS -> "list of highlights"
        SummaryType.TWEET -> "tweet"
        SummaryType.BLOG -> "blog post"
        SummaryType.MARKDOWN -> "markdown summary"
        SummaryType.JSON -> "JSON output"
    }

    public const val MAX_USER_INPUT_CHARS: Int = 200_000

    private val SHORT_INSTRUCTIONS = """
        Output: 1-3 short paragraphs (under 1 minute read).
        Focus on the most important point and the key takeaway.
        No lists, no headings.
    """.trimIndent()

    private val NORMAL_INSTRUCTIONS = """
        Output a balanced summary (3-6 paragraphs).
        Capture the main thesis, supporting arguments, important data, and the conclusion.
        Use plain prose; do NOT use bullet lists unless they are essential.
    """.trimIndent()

    private val DETAILED_INSTRUCTIONS = """
        Output a comprehensive, well-structured summary with these sections:
        # Overview
        # Key Concepts
        # Details & Examples
        # References / Citations
        # Key Insights
        # Pros
        # Cons
        # Conclusions
        # Action Items
        Preserve technical accuracy. Use Markdown headings.
    """.trimIndent()

    private val EXEC_INSTRUCTIONS = """
        Output an executive summary for decision-makers:
        # TL;DR (1 sentence)
        # Context (2-3 sentences)
        # Key findings (bullets)
        # Implications (bullets)
        # Recommended next steps (bullets)
    """.trimIndent()

    private val BULLETS_INSTRUCTIONS = "Output only a Markdown bullet list (max 12 bullets). Each bullet ≤ 25 words."

    private val ELI5_INSTRUCTIONS = "Explain as if to a smart 5-year-old. Use simple words and short sentences. One analogy if helpful."

    private val TECH_INSTRUCTIONS = """
        Output a technical summary for engineers:
        - Architecture / components
        - Algorithms & data structures
        - APIs and contracts
        - Edge cases & failure modes
        - Performance considerations
        Use code blocks for any code/config.
    """.trimIndent()

    private val RESEARCH_INSTRUCTIONS = """
        Output a research-paper style summary:
        - Problem statement
        - Method
        - Results (with numbers if available)
        - Limitations
        - Significance & future work
        Preserve numeric values and units exactly.
    """.trimIndent()

    private val STUDY_INSTRUCTIONS = """
        Output study notes:
        # Must-know concepts
        # Definitions
        # Mnemonics
        # Practice questions (3)
        # Answers (collapsed)
    """.trimIndent()

    private val MEETING_INSTRUCTIONS = """
        Output meeting notes:
        # Decisions
        # Discussion points
        # Risks / Blockers
        # Action Items (owner / due)
    """.trimIndent()

    private val ACTIONS_INSTRUCTIONS = "Output ONLY a bullet list of action items. Each line: '- [ ] <task> (owner: <name|unknown>, due: <date|unknown>).'"

    private val TIMELINE_INSTRUCTIONS = "Output a chronological timeline. One bullet per event, prefix with the date or estimated date."

    private val PROS_CONS_INSTRUCTIONS = """
        Output two sections:
        ## Pros
        - bullet
        ## Cons
        - bullet
        Use exactly those headings.
    """.trimIndent()

    private val FAQ_INSTRUCTIONS = """
        Output a FAQ section:
        ## FAQ
        ### Q: ...
        A: ...
        At least 5 Q/A pairs.
    """.trimIndent()

    private val HIGHLIGHTS_INSTRUCTIONS = "Output 5-10 short highlight sentences (one per bullet), each ≤ 25 words."

    private val TWEET_INSTRUCTIONS = "Output a single tweet (≤ 270 chars). Engaging, no hashtags unless present in source."

    private val BLOG_INSTRUCTIONS = """
        Output a blog post:
        # <Title>
        <intro paragraph>
        ## <Section 1>
        …
        ## Conclusion
        Conversational but concise. 400-600 words.
    """.trimIndent()

    private val MD_INSTRUCTIONS = "Output a clean Markdown summary with appropriate ## / ### headings. No front-matter."

    private val JSON_INSTRUCTIONS = """
        Output a single JSON object with this schema:
        {
          "title": "string",
          "summary": "string",
          "key_points": ["string"],
          "tags": ["string"]
        }
        Output ONLY valid JSON.
    """.trimIndent()
}