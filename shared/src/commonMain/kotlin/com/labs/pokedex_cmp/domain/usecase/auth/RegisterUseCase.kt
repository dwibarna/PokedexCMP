package com.labs.pokedex_cmp.domain.usecase.auth

import com.labs.pokedex_cmp.domain.model.User
import com.labs.pokedex_cmp.domain.repository.AuthRepository
import com.labs.pokedex_cmp.domain.util.AppResult
import com.labs.pokedex_cmp.domain.util.AuthValidator

class RegisterUseCase(
    private val authRepository: AuthRepository,
    private val validator: AuthValidator
) {
    suspend operator fun invoke(fullName: String, username: String, email: String, password: String, confirmPassword: String): AppResult<User> {
        val validationError = validator.validateRegistration(
            fullName = fullName,
            username = username,
            email = email,
            password = password,
            confirmPassword = confirmPassword
        )

        if (validationError != null) {
            return AppResult.Error(validationError)
        }

        return authRepository.register(
            fullName = fullName.trim(),
            username = username.trim(),
            email = email.trim().lowercase(),
            password = password
        )
    }
}