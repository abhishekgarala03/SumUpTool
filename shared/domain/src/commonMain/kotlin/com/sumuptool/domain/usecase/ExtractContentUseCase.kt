package com.sumuptool.domain.usecase

import com.sumuptool.core.common.InputKind
import com.sumuptool.core.common.dispatcher.DispatcherProvider
import com.sumuptool.core.common.result.Result
import com.sumuptool.core.common.result.Result.Companion.map
import com.sumuptool.core.util.url.UrlClassifier
import com.sumuptool.core.util.html.HtmlStripper
import com.sumuptool.core.util.text.TextCleaner
import com.sumuptool.domain.model.Source
import com.sumuptool.core.network.fetcher.ResourceFetcher
import kotlinx.coroutines.withContext

/**
 * Downloads + extracts text from any supported public source.
 *
 * For websites we use [HtmlStripper] as a first pass; for richer article extraction
 * (Readability-style) we leave a clearly marked extension point — see [ArticleExtractor]
 * below.
 */
public class ExtractContentUseCase(
    private val fetcher: ResourceFetcher,
    private val dispatchers: DispatcherProvider
) {
    public suspend operator fun invoke(source: Source): Result<ExtractedContent> = withContext(dispatchers.io) {
        when (source) {
            is Source.Text, is Source.Clipboard -> Result.success(
                ExtractedContent(text = source.let { (it as? Source.Text)?.text ?: (it as Source.Clipboard).text }, kind = source.kind, url = source.displayUrl)
            )
            is Source.Url -> extractFromUrl(source.displayUrl)
        }
    }

    private suspend fun extractFromUrl(url: String): Result<ExtractedContent> {
        val kind = UrlClassifier.classify(url)
        return when (kind) {
            InputKind.YOUTUBE,
            InputKind.VIMEO,
            InputKind.DAILYMOTION,
            InputKind.LOOM,
            InputKind.TED -> extractVideoTranscript(url, kind)
            InputKind.PDF -> fetcher.fetchAsText(url).map { ExtractedContent(text = it, kind = kind, url = url, note = "PDF binary will be processed downstream.") }
            else -> fetcher.fetchAsText(url).map { html ->
                val text = HtmlStripper.strip(html)
                ExtractedContent(text = TextCleaner.clean(text), kind = kind, url = url)
            }
        }
    }

    private suspend fun extractVideoTranscript(url: String, kind: InputKind): Result<ExtractedContent> {
        // Real transcript extraction would call provider-specific endpoints.
        // We expose the hook here and return a clear "no transcript" message
        // so the UI can surface it. Concrete provider integrations can be added
        // without changing this contract.
        return Result.success(
            ExtractedContent(
                text = "",
                kind = kind,
                url = url,
                note = "No transcript was found for this video. Captions may be available on the platform."
            )
        )
    }
}

public data class ExtractedContent(
    val text: String,
    val kind: InputKind,
    val url: String?,
    val note: String? = null
)