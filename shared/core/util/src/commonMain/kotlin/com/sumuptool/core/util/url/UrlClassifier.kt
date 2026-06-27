package com.sumuptool.core.util.url

import com.sumuptool.core.common.InputKind

/**
 * Coarse classifier for a public URL. Determines what extraction strategy to use.
 */
public object UrlClassifier {
    public fun classify(url: String): InputKind {
        val u = url.lowercase().trim()
        return when {
            u.isBlank() -> InputKind.UNKNOWN
            u.contains("youtube.com") || u.contains("youtu.be") -> InputKind.YOUTUBE
            u.contains("vimeo.com") -> InputKind.VIMEO
            u.contains("dailymotion.com") || u.contains("dai.ly") -> InputKind.DAILYMOTION
            u.contains("loom.com") -> InputKind.LOOM
            u.contains("ted.com") -> InputKind.TED
            u.contains("github.com") && (u.endsWith(".md") || u.contains("/blob/") || u.contains("/readme")) -> InputKind.GITHUB_README
            u.contains("medium.com") -> InputKind.MEDIUM
            u.contains("substack.com") -> InputKind.SUBSTACK
            u.contains("dev.to") -> InputKind.DEV_TO
            u.contains("hashnode.com") -> InputKind.HASHNODE
            u.contains("reddit.com") -> InputKind.REDDIT
            u.contains("wikipedia.org") -> InputKind.WIKIPEDIA
            u.endsWith(".pdf") -> InputKind.PDF
            u.endsWith(".docx") -> InputKind.DOCX
            u.endsWith(".rtf") -> InputKind.RTF
            u.endsWith(".md") || u.endsWith(".markdown") -> InputKind.MARKDOWN
            u.endsWith(".txt") -> InputKind.TXT
            u.endsWith(".mp3") || u.endsWith(".wav") || u.endsWith(".m4a") || u.endsWith(".ogg") || u.endsWith(".flac") -> InputKind.AUDIO
            u.endsWith(".rss") || u.endsWith(".atom") || u.contains("/feed") || u.contains("/rss") -> InputKind.RSS
            else -> InputKind.WEBSITE
        }
    }

    public fun isVideo(kind: InputKind): Boolean = kind in listOf(
        InputKind.YOUTUBE, InputKind.VIMEO, InputKind.DAILYMOTION, InputKind.LOOM, InputKind.TED
    )

    public fun isAudio(kind: InputKind): Boolean = kind in listOf(InputKind.AUDIO, InputKind.PODCAST)

    public fun isDocument(kind: InputKind): Boolean = kind in listOf(
        InputKind.PDF, InputKind.DOCX, InputKind.RTF, InputKind.TXT, InputKind.MARKDOWN
    )
}