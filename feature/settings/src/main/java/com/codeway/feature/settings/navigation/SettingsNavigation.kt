package com.codeway.feature.settings.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.codeway.feature.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
object SettingsRoute

fun NavGraphBuilder.settingsGraph(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToDevTools: () -> Unit = {}
) {
    composable<SettingsRoute> {
        SettingsScreen(
            onBack = onBack,
            onLogout = onLogout,
            onNavigateToDevTools = onNavigateToDevTools
        )
    }
}
