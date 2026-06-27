package com.sumuptool.core.common

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/**
 * Abstraction over the system clock so tests can substitute a fake.
 */
public interface PlatformClock {
    public fun now(): Instant
    public fun nowMillis(): Long
}

public class SystemPlatformClock : PlatformClock {
    override fun now(): Instant = Clock.System.now()
    override fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
}