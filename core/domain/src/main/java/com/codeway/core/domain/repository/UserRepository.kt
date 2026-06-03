package com.codeway.core.domain.repository

import com.codeway.core.common.result.Result
import com.codeway.core.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for User data.
 * Abstracts the data sources (network, database, cache).
 */
interface UserRepository {
    fun getUsers(): Flow<Result<List<User>>>
    fun getUserById(id: String): Flow<Result<User>>
    suspend fun refreshUsers(): Result<Unit>
    suspend fun deleteUser(id: String): Result<Unit>
}
