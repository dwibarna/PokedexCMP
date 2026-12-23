package com.labs.pokedex_cmp.domain.util

class AuthValidator {

    fun validateRegistration(
        fullName: String,
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AppError.Validation? {
        if (fullName.trim().length < 2) {
            return AppError.Validation("Full name must be at least 2 characters.")
        }
        val cleanUsername = username.trim()
        if (cleanUsername.length < 3) {
            return AppError.Validation("Username must be at least 3 characters.")
        }
        if (cleanUsername.contains(" ")) {
            return AppError.Validation("Username cannot contain spaces.")
        }
        if (!EMAIL_REGEX.matches(email.trim())) {
            return AppError.Validation("Please enter a valid email address.")
        }
        if (password.length < 6) {
            return AppError.Validation("Password must be at least 6 characters.")
        }
        if (password != confirmPassword) {
            return AppError.Validation("Password confirmation does not match.")
        }
        return null
    }

    fun validateLogin(identifier: String, password: String): AppError.Validation? {
        if (identifier.isBlank()) {
            return AppError.Validation("Please enter your username or email.")
        }
        if (password.isBlank()) {
            return AppError.Validation("Please enter your password.")
        }
        return null
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}