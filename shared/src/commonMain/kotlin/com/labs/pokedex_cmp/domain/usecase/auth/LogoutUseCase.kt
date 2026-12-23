package com.labs.pokedex_cmp.domain.usecase.auth

import com.labs.pokedex_cmp.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() = authRepository.logout()
}