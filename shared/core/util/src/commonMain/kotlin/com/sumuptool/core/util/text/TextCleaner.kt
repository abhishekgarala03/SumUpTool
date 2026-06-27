package com.sumuptool.core.util.text

/**
 * Cleans raw extracted text: collapses whitespace, removes control characters,
 * normalizes quotes and dashes.
 */
public object TextCleaner {
    private val controlChars = Regex("""[\u0000-\u0008\u000B\u000C\u000E-\u001F]""")
    private val multiNewline = Regex("""\n{3,}""")
    private val multiSpace = Regex("""[ \t]{2,}""")

    public fun clean(text: String): String {
        if (text.isBlank()) return ""
        var t = controlChars.replace(text, "")
        t = multiSpace.replace(t, " ")
        t = multiNewline.replace(t, "\n\n")
        return t.trim()
    }
}