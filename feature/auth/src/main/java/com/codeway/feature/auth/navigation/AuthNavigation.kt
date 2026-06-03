package com.codeway.feature.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.codeway.feature.auth.LoginScreen
import kotlinx.serialization.Serializable

@Serializable
object AuthRoute

@Serializable
object LoginRoute

fun NavGraphBuilder.authGraph(
    onLoginSuccess: () -> Unit
) {
    composable<LoginRoute> {
        LoginScreen(onLoginSuccess = onLoginSuccess)
    }
}
