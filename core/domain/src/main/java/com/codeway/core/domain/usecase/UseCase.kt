package com.codeway.core.domain.usecase

import com.codeway.core.common.result.Result
import kotlinx.coroutines.flow.Flow

/**
 * Base UseCase for operations that return a single result.
 * Follows the Command pattern - encapsulates a single business operation.
 *
 * @param P The input parameter type
 * @param R The result type
 */
abstract class UseCase<in P, R> {
    suspend operator fun invoke(params: P): Result<R> = execute(params)
    protected abstract suspend fun execute(params: P): Result<R>
}

/**
 * Base UseCase for operations that return a Flow (reactive stream).
 * Used for observing data changes over time.
 *
 * @param P The input parameter type
 * @param R The result type emitted in the Flow
 */
abstract class FlowUseCase<in P, R> {
    operator fun invoke(params: P): Flow<Result<R>> = execute(params)
    protected abstract fun execute(params: P): Flow<Result<R>>
}

/**
 * Marker for UseCases that don't require parameters.
 */
object NoParams
