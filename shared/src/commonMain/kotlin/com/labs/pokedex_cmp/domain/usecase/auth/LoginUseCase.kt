package com.labs.pokedex_cmp.domain.usecase.auth

import com.labs.pokedex_cmp.domain.model.User
import com.labs.pokedex_cmp.domain.repository.AuthRepository
import com.labs.pokedex_cmp.domain.util.AppResult
import com.labs.pokedex_cmp.domain.util.AuthValidator

class LoginUseCase(
    private val authRepository: AuthRepository,
    private val validator: AuthValidator
) {
    suspend operator fun invoke(identifier: String, password: String): AppResult<User> {
        val validationError = validator.validateLogin(
            identifier = identifier,
            password = password
        )

        if (validationError != null) {
            return AppResult.Error(validationError)
        }

        return authRepository.login(
            identifier = identifier.trim(),
            password = password
        )
    }
}