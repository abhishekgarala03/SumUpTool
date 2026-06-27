package com.sumuptool.core.common

public enum class InputKind(val id: String) {
    WEBSITE("website"),
    YOUTUBE("youtube"),
    VIMEO("vimeo"),
    DAILYMOTION("dailymotion"),
    LOOM("loom"),
    TED("ted"),
    GITHUB_README("github_readme"),
    MEDIUM("medium"),
    SUBSTACK("substack"),
    DEV_TO("dev_to"),
    HASHNODE("hashnode"),
    REDDIT("reddit"),
    WIKIPEDIA("wikipedia"),
    PDF("pdf"),
    DOCX("docx"),
    TXT("txt"),
    MARKDOWN("markdown"),
    RTF("rtf"),
    AUDIO("audio"),
    PODCAST("podcast"),
    RSS("rss"),
    MANUAL("manual"),
    CLIPBOARD("clipboard"),
    UNKNOWN("unknown");

    public companion object {
        public fun fromId(id: String): InputKind = entries.firstOrNull { it.id == id } ?: MANUAL
    }
}