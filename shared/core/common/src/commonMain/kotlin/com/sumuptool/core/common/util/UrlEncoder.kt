package com.sumuptool.core.common.util

/**
 * Simple URL encoder/decoder for navigation arguments.
 */
public object NavEncoder {
    public fun encode(value: String): String {
        return value.replace("/", "%2F")
            .replace("?", "%3F")
            .replace("&", "%26")
            .replace("#", "%23")
            .replace(":", "%3A")
    }

    public fun decode(value: String): String {
        return value.replace("%2F", "/")
            .replace("%3F", "?")
            .replace("%26", "&")
            .replace("%23", "#")
            .replace("%3A", ":")
    }
}
