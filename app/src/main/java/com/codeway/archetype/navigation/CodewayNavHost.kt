package com.codeway.archetype.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.codeway.feature.auth.navigation.authGraph
import com.codeway.feature.auth.navigation.AuthRoute
import com.codeway.feature.devtools.navigation.DevToolsRoute
import com.codeway.feature.devtools.navigation.devToolsGraph
import com.codeway.feature.home.navigation.homeGraph
import com.codeway.feature.home.navigation.HomeRoute
import com.codeway.feature.onboarding.navigation.OnboardingRoute
import com.codeway.feature.onboarding.navigation.onboardingGraph
import com.codeway.feature.settings.navigation.SettingsRoute
import com.codeway.feature.settings.navigation.settingsGraph

@Composable
fun CodewayNavHost(
    startDestination: Any = HomeRoute,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        onboardingGraph(
            onComplete = {
                navController.navigate(HomeRoute) {
                    popUpTo(OnboardingRoute) { inclusive = true }
                }
            }
        )

        authGraph(
            onLoginSuccess = {
                navController.navigate(HomeRoute) {
                    popUpTo(AuthRoute) { inclusive = true }
                }
            }
        )

        homeGraph(
            onNavigateToSettings = {
                navController.navigate(SettingsRoute)
            }
        )

        settingsGraph(
            onBack = { navController.popBackStack() },
            onLogout = {
                navController.navigate(AuthRoute) {
                    popUpTo(HomeRoute) { inclusive = true }
                }
            },
            onNavigateToDevTools = {
                navController.navigate(DevToolsRoute)
            }
        )

        devToolsGraph(
            onBack = { navController.popBackStack() }
        )
    }
}
