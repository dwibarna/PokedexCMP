package com.labs.pokedex_cmp.domain.util

sealed interface AppError {
    data object NoInternet : AppError
    data object Timeout : AppError
    data object ServerError : AppError

    data object Serialization : AppError
    data object NotFound : AppError
    data class Validation(val message: String) : AppError
    data class Auth(val message: String) : AppError
    data class Unknown(val message: String? = null) : AppError
}

fun AppError.toDisplayMessage(): String = when (this) {
    is AppError.Auth -> message
    AppError.NoInternet -> "No internet connection"
    AppError.NotFound -> "Not found"
    AppError.ServerError -> "Server error, please try again later"
    AppError.Timeout -> "Connection timed out, please try again"
    is AppError.Unknown -> message ?: "something wrong"
    is AppError.Validation -> message
    AppError.Serialization -> "Unable to read server response"
}
