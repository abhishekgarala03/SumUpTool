package com.sumuptool.core.util.html

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class HtmlStripperTest {

    @Test
    fun stripsTagsAndDecodesEntities() {
        val html = "<html><body><h1>Title</h1><p>Hello &amp; world</p></body></html>"
        val out = HtmlStripper.strip(html)
        assertTrue(out.contains("Title"))
        assertTrue(out.contains("Hello & world"))
        assertFalse(out.contains("<"))
    }

    @Test
    fun removesScriptAndStyleBlocks() {
        val html = "<script>alert('hi')</script><p>Visible</p><style>.x{}</style>"
        val out = HtmlStripper.strip(html)
        assertTrue(out.contains("Visible"))
        assertFalse(out.contains("alert"))
        assertFalse(out.contains(".x{}"))
    }

    @Test
    fun collapsesWhitespace() {
        val html = "<p>Hello    world</p>\n\n<p>Again</p>"
        val out = HtmlStripper.strip(html)
        assertFalse(out.contains("    "))
    }
}