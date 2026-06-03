package com.codeway.core.common.extensions

import com.codeway.core.common.result.AppException
import com.codeway.core.common.result.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * Wraps a Flow<T> into a Flow<Result<T>> with automatic error handling.
 */
fun <T> Flow<T>.asResult(): Flow<Result<T>> = this
    .map<T, Result<T>> { Result.Success(it) }
    .onStart { emit(Result.Loading) }
    .catch { emit(Result.Error(it.toAppException())) }

/**
 * Maps a Throwable to an AppException.
 * HTTP-specific mapping is handled via [httpCodeToAppException] for modules
 * that have access to Retrofit's HttpException.
 */
fun Throwable.toAppException(): AppException = when (this) {
    is AppException -> this
    is java.net.UnknownHostException -> AppException.NetworkError(cause = this)
    is java.net.SocketTimeoutException -> AppException.TimeoutError(cause = this)
    else -> AppException.UnknownError(message = message ?: "Unknown error", cause = this)
}

/**
 * Maps an HTTP status code to the appropriate AppException.
 * Call this from the network layer where HttpException is available.
 */
fun httpCodeToAppException(code: Int, message: String? = null, cause: Throwable? = null): AppException =
    when (code) {
        401 -> AppException.UnauthorizedError(cause = cause)
        403 -> AppException.ForbiddenError(cause = cause)
        404 -> AppException.NotFoundError(cause = cause)
        in 500..599 -> AppException.ServerError(code = code, cause = cause)
        else -> AppException.UnknownError(message = message ?: "HTTP $code", cause = cause)
    }
