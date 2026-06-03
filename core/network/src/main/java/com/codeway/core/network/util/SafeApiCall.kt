package com.codeway.core.network.util

import com.codeway.core.common.extensions.httpCodeToAppException
import com.codeway.core.common.extensions.toAppException
import com.codeway.core.common.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException

/**
 * Utility for making safe API calls with proper error mapping.
 * Wraps network calls in try-catch and maps exceptions to Result.
 */
suspend fun <T> safeApiCall(
    dispatcher: CoroutineDispatcher,
    apiCall: suspend () -> T
): Result<T> = withContext(dispatcher) {
    try {
        Result.Success(apiCall())
    } catch (throwable: Throwable) {
        val exception = when (throwable) {
            is HttpException -> httpCodeToAppException(
                code = throwable.code(),
                message = throwable.message(),
                cause = throwable
            )
            else -> throwable.toAppException()
        }
        Result.Error(exception)
    }
}
