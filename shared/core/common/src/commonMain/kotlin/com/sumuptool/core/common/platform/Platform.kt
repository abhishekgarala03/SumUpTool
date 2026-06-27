package com.sumuptool.core.common.platform

/**
 * Common platform descriptor.
 */
public enum class PlatformType { ANDROID, IOS, DESKTOP, WEB, UNKNOWN }

public expect object Platform {
    public val type: PlatformType
    public val name: String
    public val version: String
    public val density: Float
    public val isDebug: Boolean
}