package com.labs.pokedex_cmp.domain.usecase.auth

import com.labs.pokedex_cmp.domain.model.User
import com.labs.pokedex_cmp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveCurrentUserUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<User?> = authRepository.observeCurrentUser()
}