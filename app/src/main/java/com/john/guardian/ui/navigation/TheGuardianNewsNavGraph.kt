package com.john.guardian.ui.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.john.guardian.models.Article
import com.john.guardian.ui.article.NewsArticlesDestination
import com.john.guardian.ui.article.NewsArticlesScreen
import com.john.guardian.ui.article.SingleArticleScreen
import com.john.guardian.ui.article.SingleArticleScreenDestination
import com.john.guardian.ui.section.NewsDashboardDestination
import com.john.guardian.ui.section.NewsDashboardScreen
import com.john.guardian.ui.theme.NightMode

private const val SLIDE_MILLIS = 200

@Composable
fun TheGuardianNewsNavHost(
    navController: NavHostController,
    nightMode: NightMode,
    onNightModeSelected: (NightMode) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NewsTab.Home.route,
        modifier = modifier,
        // Screens slide within a tab; switching tabs fades.
        enterTransition = { enter(fromRight = true) },
        exitTransition = { exit(toRight = false) },
        popEnterTransition = { enter(fromRight = false) },
        popExitTransition = { exit(toRight = true) }
    ) {
        NewsTab.values().forEach { tab ->
            newsGraph(tab, navController, nightMode, onNightModeSelected)
        }
    }
}

private fun NavGraphBuilder.newsGraph(
    tab: NewsTab,
    navController: NavHostController,
    nightMode: NightMode,
    onNightModeSelected: (NightMode) -> Unit
) {
    val openArticle: (Article) -> Unit = { article ->
        article.resourceName?.let {
            navController.navigate(
                "${tab.route}/${SingleArticleScreenDestination.route}" +
                        "?${SingleArticleScreenDestination.articleId}=${Uri.encode(it)}"
            )
        }
    }
    val navigateBack: () -> Unit = { navController.navigateUp() }

    navigation(startDestination = tab.dashboardRoute, route = tab.route) {
        composable(
            route = tab.dashboardRoute,
            arguments = listOf(
                navArgument(NewsDashboardDestination.articleType) {
                    type = NavType.StringType
                    defaultValue = tab.newsType.apiType
                }
            )
        ) {
            NewsDashboardScreen(
                nightMode = nightMode,
                onNightModeSelected = onNightModeSelected,
                navigateToSection = { section ->
                    section.sectionName?.let {
                        navController.navigate(
                            "${tab.route}/${NewsArticlesDestination.route}/${Uri.encode(it)}"
                        )
                    }
                },
                navigateToArticle = openArticle
            )
        }

        composable(
            route = "${tab.route}/${NewsArticlesDestination.routeWithArgs}",
            arguments = listOf(
                navArgument(NewsArticlesDestination.section) { type = NavType.StringType },
                navArgument(NewsArticlesDestination.articleType) {
                    type = NavType.StringType
                    defaultValue = tab.newsType.apiType
                }
            )
        ) {
            NewsArticlesScreen(navigateToArticle = openArticle, navigateBack = navigateBack)
        }

        composable(
            route = "${tab.route}/${SingleArticleScreenDestination.routeWithArgs}",
            arguments = listOf(
                navArgument(SingleArticleScreenDestination.articleId) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) {
            SingleArticleScreen(navigateToArticle = openArticle, navigateBack = navigateBack)
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch() =
    initialState.destination.parent?.route != targetState.destination.parent?.route

private fun AnimatedContentTransitionScope<NavBackStackEntry>.enter(
    fromRight: Boolean
): EnterTransition = if (isTabSwitch()) {
    fadeIn(tween(SLIDE_MILLIS))
} else {
    slideInHorizontally(tween(SLIDE_MILLIS)) { if (fromRight) it else -it }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.exit(
    toRight: Boolean
): ExitTransition = if (isTabSwitch()) {
    fadeOut(tween(SLIDE_MILLIS))
} else {
    slideOutHorizontally(tween(SLIDE_MILLIS)) { if (toRight) it else -it }
}
