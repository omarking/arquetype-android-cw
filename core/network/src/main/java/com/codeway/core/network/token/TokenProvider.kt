package com.codeway.core.network.token

/**
 * Interface for providing authentication tokens.
 * Implemented in the auth/data layer where token storage lives.
 */
interface TokenProvider {
    fun getToken(): String?
    fun refreshToken(): String?
    fun clearToken()
}
