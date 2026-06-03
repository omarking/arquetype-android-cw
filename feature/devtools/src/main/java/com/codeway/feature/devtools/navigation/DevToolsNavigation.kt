package com.codeway.feature.devtools.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.codeway.feature.devtools.DevToolsScreen
import com.codeway.feature.devtools.logs.LogDetailScreen
import kotlinx.serialization.Serializable

@Serializable
object DevToolsRoute

@Serializable
data class LogDetailRoute(val category: String)

fun NavGraphBuilder.devToolsGraph(
    onBack: () -> Unit
) {
    composable<DevToolsRoute> {
        DevToolsScreen(onBack = onBack)
    }
}
