package com.sumuptool.core.network.llm

import kotlin.test.Test
import kotlin.test.assertEquals

class SseLineParserTest {

    @Test
    fun emitsEventOnBlankLine() {
        val parser = SseLineParser()
        assertEquals(null, parser.feed("data: hello"))
        assertEquals(null, parser.feed(""))
        assertEquals(null, parser.feed("data: again"))
        val ev = parser.feed("")
        assertEquals("hello", ev!!.data)
    }

    @Test
    fun joinsMultiLineData() {
        val parser = SseLineParser()
        parser.feed("data: line1")
        parser.feed("data: line2")
        val ev = parser.feed("")
        assertEquals("line1\nline2", ev!!.data)
    }

    @Test
    fun ignoresComments() {
        val parser = SseLineParser()
        assertEquals(null, parser.feed(": comment"))
    }

    @Test
    fun doneSentinel() {
        val parser = SseLineParser()
        parser.feed("data: [DONE]")
        val ev = parser.feed("")
        assertEquals("[DONE]", ev!!.data)
    }
}