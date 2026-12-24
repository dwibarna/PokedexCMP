package com.labs.pokedex_cmp.data.remote.network

import com.labs.pokedex_cmp.domain.util.AppError
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

actual fun Throwable.toPlatformNetworkError(): AppError {
    return when (this) {
        is UnknownHostException, is ConnectException, is NoRouteToHostException -> AppError.NoInternet
        is SocketTimeoutException -> AppError.Timeout
        is IOException -> AppError.NoInternet
        else -> AppError.Unknown(message)
    }
}