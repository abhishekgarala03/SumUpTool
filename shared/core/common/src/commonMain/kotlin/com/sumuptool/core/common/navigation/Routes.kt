package com.sumuptool.core.common.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe route definitions for the whole app. Each screen has a stable, serializable
 * route used by Compose Navigation.
 */
public sealed interface Routes {
    @Serializable public data object Splash : Routes
    @Serializable public data object Onboarding : Routes
    @Serializable public data object Home : Routes
    @Serializable public data object Providers : Routes
    @Serializable public data class ProviderEdit(val providerId: String? = null) : Routes
    @Serializable public data object Settings : Routes
    @Serializable public data class Summarize(val source: String = "") : Routes
    @Serializable public data class SummaryDetail(val id: String) : Routes
    @Serializable public data object History : Routes
    @Serializable public data object Search : Routes
    @Serializable public data object Favorites : Routes
    @Serializable public data object Collections : Routes
    @Serializable public data class CollectionDetail(val id: String) : Routes
    @Serializable public data object Profile : Routes
}