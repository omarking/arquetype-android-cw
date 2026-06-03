package com.codeway.core.common.result

/**
 * Unified exception hierarchy for the application.
 * All domain-level errors should map to one of these.
 */
sealed class AppException(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause) {

    // Network errors
    data class NetworkError(
        override val message: String = "Network error occurred",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class TimeoutError(
        override val message: String = "Request timed out",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    // Server errors
    data class ServerError(
        val code: Int,
        override val message: String = "Server error: $code",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class NotFoundError(
        override val message: String = "Resource not found",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    // Auth errors
    data class UnauthorizedError(
        override val message: String = "Unauthorized access",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class ForbiddenError(
        override val message: String = "Access forbidden",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    // Local errors
    data class DatabaseError(
        override val message: String = "Database error",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    data class CacheExpiredError(
        override val message: String = "Cache expired",
        override val cause: Throwable? = null
    ) : AppException(message, cause)

    // Business logic errors
    data class ValidationError(
        override val message: String = "Validation failed",
        val field: String? = null
    ) : AppException(message)

    // Generic
    data class UnknownError(
        override val message: String = "An unknown error occurred",
        override val cause: Throwable? = null
    ) : AppException(message, cause)
}
