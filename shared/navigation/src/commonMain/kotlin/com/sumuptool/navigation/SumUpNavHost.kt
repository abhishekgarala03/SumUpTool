package com.sumuptool.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sumuptool.core.common.navigation.Routes
import com.sumuptool.core.common.util.NavEncoder
import com.sumuptool.feature.collections.CollectionDetailScreen
import com.sumuptool.feature.collections.CollectionsScreen
import com.sumuptool.feature.favorites.FavoritesScreen
import com.sumuptool.feature.history.HistoryScreen
import com.sumuptool.feature.history.SummaryDetailScreen
import com.sumuptool.feature.home.HomeScreen
import com.sumuptool.feature.onboarding.OnboardingScreen
import com.sumuptool.feature.profile.ProfileScreen
import com.sumuptool.feature.providers.ProviderEditScreen
import com.sumuptool.feature.providers.ProvidersScreen
import com.sumuptool.feature.search.SearchScreen
import com.sumuptool.feature.settings.SettingsScreen
import com.sumuptool.feature.summarize.SummarizeScreen

/**
 * Top-level NavHost. Each screen Composable is mounted via `composable<Routes.X> {}`.
 *
 * Note: Feature modules are kept decoupled; navigation graph wiring lives here so
 * feature modules remain unaware of each other's existence.
 */
@Composable
public fun SumUpNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: Routes = Routes.Home
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable<Routes.Splash> { /* SplashScreen() */ }
        composable<Routes.Onboarding> { OnboardingScreen(navController) }
        composable<Routes.Home> { HomeScreen(navController) }
        composable<Routes.Providers> { ProvidersScreen(navController) }
        composable<Routes.ProviderEdit> { entry ->
            val args = entry.toRoute<Routes.ProviderEdit>()
            ProviderEditScreen(navController, args.providerId)
        }
        composable<Routes.Settings> { SettingsScreen(navController) }
        composable<Routes.Summarize> { entry ->
            val args = entry.toRoute<Routes.Summarize>()
            SummarizeScreen(navController, NavEncoder.decode(args.source))
        }
        composable<Routes.SummaryDetail> { entry ->
            val args = entry.toRoute<Routes.SummaryDetail>()
            SummaryDetailScreen(navController, args.id)
        }
        composable<Routes.History> { HistoryScreen(navController) }
        composable<Routes.Search> { SearchScreen(navController) }
        composable<Routes.Favorites> { FavoritesScreen(navController) }
        composable<Routes.Collections> { CollectionsScreen(navController) }
        composable<Routes.CollectionDetail> { entry ->
            val args = entry.toRoute<Routes.CollectionDetail>()
            CollectionDetailScreen(navController, args.id)
        }
        composable<Routes.Profile> { ProfileScreen(navController) }
    }
}