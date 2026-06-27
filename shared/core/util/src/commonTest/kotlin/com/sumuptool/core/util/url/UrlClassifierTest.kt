package com.sumuptool.core.util.url

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UrlClassifierTest {

    @Test
    fun youtubeIsDetected() {
        assertEquals(InputKind.YOUTUBE, UrlClassifier.classify("https://www.youtube.com/watch?v=abc"))
        assertEquals(InputKind.YOUTUBE, UrlClassifier.classify("https://youtu.be/abc"))
    }

    @Test
    fun githubReadmeDetected() {
        assertEquals(InputKind.GITHUB_README, UrlClassifier.classify("https://github.com/x/y/blob/main/README.md"))
    }

    @Test
    fun pdfByExtension() {
        assertEquals(InputKind.PDF, UrlClassifier.classify("https://example.com/paper.pdf"))
    }

    @Test
    fun unknownUrlsBecomeWebsite() {
        assertEquals(InputKind.WEBSITE, UrlClassifier.classify("https://example.com"))
    }

    @Test
    fun videoClassifier() {
        assertTrue(UrlClassifier.isVideo(InputKind.YOUTUBE))
        assertTrue(UrlClassifier.isVideo(InputKind.LOOM))
        assertTrue(!UrlClassifier.isVideo(InputKind.WEBSITE))
    }

    @Test
    fun audioClassifier() {
        assertTrue(UrlClassifier.isAudio(InputKind.AUDIO))
        assertTrue(UrlClassifier.isAudio(InputKind.PODCAST))
    }
}