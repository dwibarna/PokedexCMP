package com.labs.pokedex_cmp.data.remote.network

import com.labs.pokedex_cmp.data.remote.response.PokemonDetailResponse
import com.labs.pokedex_cmp.data.remote.response.PokemonListResponse
import com.labs.pokedex_cmp.domain.util.AppError
import com.labs.pokedex_cmp.domain.util.AppResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

class PokemonServiceImpl(private val httpClient: HttpClient) : PokemonService {

    companion object {
        const val BASE_URL = "https://pokeapi.co/api/v2/"
    }

    override suspend fun getPokemonList(
        limit: Int,
        offset: Int
    ): AppResult<PokemonListResponse> {
        val response = try {
            httpClient.get(urlString = BASE_URL + "pokemon") {
                parameter("limit", limit)
                parameter("offset", offset)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return AppResult.Error(e.toAppError())
        }

        return when (response.status.value) {
            in 200..299 -> try {
                AppResult.Success(response.body())
            } catch (_: SerializationException) {
                AppResult.Error(AppError.Serialization)
            }
            404 -> AppResult.Error(AppError.NotFound)
            in 500..599 -> AppResult.Error(AppError.ServerError)
            else -> AppResult.Error(AppError.Unknown("HTTP ${response.status.value}"))
        }
    }

    override suspend fun getPokemonDetail(name: String): AppResult<PokemonDetailResponse> {
        val response = try {
            httpClient.get(urlString = BASE_URL + "pokemon/${name.trim().lowercase()}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return AppResult.Error(e.toAppError())
        }

        return when (response.status.value) {
            in 200..299 -> try {
                AppResult.Success(response.body())
            } catch (_: SerializationException) {
                AppResult.Error(AppError.Serialization)
            }
            404 -> AppResult.Error(AppError.NotFound)
            in 500..599 -> AppResult.Error(AppError.ServerError)
            else -> AppResult.Error(AppError.Unknown("HTTP ${response.status.value}"))
        }
    }

}