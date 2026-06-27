package com.sumuptool.core.analytics

/**
 * Privacy-first analytics. The app never sends secret material or full prompt
 * content over the wire; only anonymous counts and timings.
 */
public interface Analytics {
    public fun event(name: String, params: Map<String, Any?> = emptyMap())
    public fun screen(name: String)
}

public object NoOpAnalytics : Analytics {
    public override fun event(name: String, params: Map<String, Any?>) {}
    public override fun screen(name: String) {}
}