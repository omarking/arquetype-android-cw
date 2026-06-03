package com.codeway.core.session

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Manages user session state across the entire application.
 * Single source of truth for authentication status.
 *
 * This abstraction allows:
 * - Features to observe login state reactively
 * - Automatic UI updates when session changes (login/logout)
 * - Token refresh orchestration
 * - Session expiry handling
 */
interface SessionManager {

    /**
     * Current session state as a reactive stream.
     * Emits immediately with the current value on subscription.
     */
    val sessionState: StateFlow<SessionState>

    /**
     * Whether the user is currently authenticated.
     */
    val isLoggedIn: Boolean

    /**
     * Get the current auth token (if available).
     */
    suspend fun getToken(): String?

    /**
     * Store session data after successful login.
     */
    suspend fun createSession(userId: String, token: String, refreshToken: String? = null)

    /**
     * Clear all session data (logout).
     */
    suspend fun clearSession()

    /**
     * Whether this is the user's first time opening the app.
     * Used to decide if onboarding should show.
     */
    val isFirstLaunch: Flow<Boolean>

    /**
     * Mark onboarding as completed.
     */
    suspend fun completeOnboarding()
}

sealed class SessionState {
    data object Loading : SessionState()
    data object Unauthenticated : SessionState()
    data class Authenticated(
        val userId: String,
        val displayName: String? = null,
        val email: String? = null,
        val photoUrl: String? = null
    ) : SessionState()
}
