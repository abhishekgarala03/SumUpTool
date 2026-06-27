package com.sumuptool.android.di

import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Reserved for Android-specific bindings that don't fit the shared module.
 * Currently empty; documented for future additions (WorkManager, NetworkSecurityConfig, etc.).
 */
public val platformModule: Module = module { }