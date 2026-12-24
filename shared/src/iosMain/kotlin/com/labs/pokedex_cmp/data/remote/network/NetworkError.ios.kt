package com.labs.pokedex_cmp.data.remote.network

import com.labs.pokedex_cmp.domain.util.AppError
import io.ktor.client.engine.darwin.DarwinHttpRequestException

actual fun Throwable.toPlatformNetworkError(): AppError {
    if (this is DarwinHttpRequestException) {
        return when (origin.code) {
            -1009L, -1004L -> AppError.NoInternet
            -1001L -> AppError.Timeout
            else -> AppError.Unknown(origin.localizedDescription)
        }
    }
    return AppError.Unknown(message)
}