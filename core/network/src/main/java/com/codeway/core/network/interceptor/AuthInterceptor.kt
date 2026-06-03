package com.codeway.core.network.interceptor

import com.codeway.core.network.token.TokenProvider
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Interceptor that attaches the authorization token to outgoing requests.
 * The token is fetched from [TokenProvider], which should be implemented
 * by the auth module.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenProvider: TokenProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip auth for requests that don't need it
        if (originalRequest.header("No-Auth") != null) {
            return chain.proceed(
                originalRequest.newBuilder()
                    .removeHeader("No-Auth")
                    .build()
            )
        }

        val token = tokenProvider.getToken()
        if (token.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
