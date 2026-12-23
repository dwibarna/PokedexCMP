package com.labs.pokedex_cmp.domain.repository

import com.labs.pokedex_cmp.domain.model.User
import com.labs.pokedex_cmp.domain.util.AppResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeCurrentUser(): Flow<User?>
    suspend fun getCurrentUser(): User?
    suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): AppResult<User>
    suspend fun login(identifier: String, password: String): AppResult<User>
    suspend fun logout()
}