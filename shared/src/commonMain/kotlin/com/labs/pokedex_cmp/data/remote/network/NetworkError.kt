package com.labs.pokedex_cmp.data.remote.network

import com.labs.pokedex_cmp.domain.util.AppError
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.serialization.ContentConvertException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException

expect fun Throwable.toPlatformNetworkError(): AppError

fun Throwable.toAppError(): AppError = when (this) {
    is UnresolvedAddressException -> AppError.NoInternet
    is HttpRequestTimeoutException -> AppError.Timeout
    is ContentConvertException, is SerializationException -> AppError.Serialization
    else -> toPlatformNetworkError()
}