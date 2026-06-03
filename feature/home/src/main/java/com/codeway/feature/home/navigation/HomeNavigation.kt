package com.codeway.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.codeway.feature.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

fun NavGraphBuilder.homeGraph(
    onNavigateToSettings: () -> Unit
) {
    composable<HomeRoute> {
        HomeScreen(onNavigateToSettings = onNavigateToSettings)
    }
}
