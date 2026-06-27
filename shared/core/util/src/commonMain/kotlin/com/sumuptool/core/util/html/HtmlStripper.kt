package com.sumuptool.core.util.html

/**
 * Very small, allocation-light HTML→Text extractor.
 *
 * It is NOT a full HTML parser. It handles the common case for article pages:
 * strips <script>, <style>, <noscript>, <svg>, <head> blocks, decodes the most
 * common HTML entities, and collapses whitespace. Good enough as a first pass
 * before handing content to a richer extractor (e.g. Readability-style algorithm).
 */
public object HtmlStripper {
    private val scriptOrStyle = Regex("""(?is)<(script|style|noscript|svg|head)\b[^>]*>.*?</\1>""")
    private val tags = Regex("""(?is)<[^>]+>""")
    private val multiWhitespace = Regex("""\s{2,}""")
    private val newlines = Regex("""\n{3,}""")

    private val entities = mapOf(
        "&nbsp;" to " ", "&amp;" to "&", "&quot;" to "\"", "&#39;" to "'",
        "&apos;" to "'", "&lt;" to "<", "&gt;" to ">", "&hellip;" to "...",
        "&mdash;" to "—", "&ndash;" to "–", "&rsquo;" to "’", "&lsquo;" to "‘",
        "&rdquo;" to "”", "&ldquo;" to "“"
    )

    public fun strip(html: String): String {
        val cleaned = scriptOrStyle.replace(html, "")
        var text = tags.replace(cleaned, " ")
        for ((k, v) in entities) text = text.replace(k, v, ignoreCase = true)
        text = text.replace("&#(\\d+);".toRegex()) { m ->
            m.groupValues[1].toIntOrNull()?.let { Character.toChars(it).concatToString() } ?: ""
        }
        text = text.replace("&#x([0-9a-fA-F]+);".toRegex()) { m ->
            m.groupValues[1].toIntOrNull(16)?.let { Character.toChars(it).concatToString() } ?: ""
        }
        text = newlines.replace(multiWhitespace.replace(text.trim(), " "), "\n\n")
        return text.trim()
    }
}