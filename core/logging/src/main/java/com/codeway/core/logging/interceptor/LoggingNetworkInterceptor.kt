package com.codeway.core.logging.interceptor

import com.codeway.core.logging.AppLogger
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp Interceptor that logs all API requests and responses to [AppLogger].
 * Automatically captures: method, URL, status, duration, and response body preview.
 *
 * Add this interceptor to OkHttpClient when DevTools logging is needed.
 */
@Singleton
class LoggingNetworkInterceptor @Inject constructor(
    private val appLogger: AppLogger
) : Interceptor {

    companion object {
        private const val TAG = "API"
        private const val MAX_BODY_LOG_LENGTH = 500
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.nanoTime()

        val method = request.method
        val url = request.url.toString()

        appLogger.api(TAG, "→ $method $url")

        return try {
            val response = chain.proceed(request)
            val durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime)
            val statusCode = response.code
            val contentLength = response.body?.contentLength() ?: 0L

            val details = buildString {
                appendLine("Status: $statusCode")
                appendLine("Duration: ${durationMs}ms")
                appendLine("Size: ${contentLength}B")
                // Peek body without consuming it
                response.peekBody(MAX_BODY_LOG_LENGTH.toLong()).string().let { body ->
                    if (body.isNotBlank()) {
                        appendLine("Body: ${body.take(MAX_BODY_LOG_LENGTH)}")
                    }
                }
            }

            if (statusCode in 200..299) {
                appLogger.api(TAG, "← $statusCode $method $url (${durationMs}ms)", details)
            } else {
                appLogger.apiError(TAG, "← $statusCode $method $url (${durationMs}ms)", details)
            }

            response
        } catch (e: Exception) {
            val durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime)
            appLogger.apiError(
                TAG,
                "✗ $method $url FAILED (${durationMs}ms)",
                e.message
            )
            throw e
        }
    }
}
