package com.sumuptool.core.network.llm

/**
 * Minimal SSE line parser. Buffers lines until a blank line signals end of event.
 * Each event contains a `data:` field; multi-line data is joined with newlines.
 */
internal class SseLineParser {
    private val dataLines = mutableListOf<String>()
    private var eventName: String? = null

    fun feed(line: String): ParsedSseEvent? {
        if (line.isBlank()) {
            if (dataLines.isEmpty() && eventName == null) return null
            val ev = ParsedSseEvent(
                event = eventName,
                data = dataLines.joinToString("\n")
            )
            dataLines.clear()
            eventName = null
            return ev
        }
        if (line.startsWith(":")) return null // comment
        val idx = line.indexOf(':')
        val field = if (idx == -1) line else line.substring(0, idx)
        val value = if (idx == -1) "" else line.substring(idx + 1).trimStart()
        when (field) {
            "data" -> dataLines += value
            "event" -> eventName = value
            "id", "retry" -> { /* ignore for our purposes */ }
        }
        return null
    }
}

internal data class ParsedSseEvent(val event: String?, val data: String)