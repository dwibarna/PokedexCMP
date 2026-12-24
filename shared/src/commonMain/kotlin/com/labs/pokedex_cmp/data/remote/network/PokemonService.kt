package com.labs.pokedex_cmp.data.remote.network

import com.labs.pokedex_cmp.data.remote.response.PokemonDetailResponse
import com.labs.pokedex_cmp.data.remote.response.PokemonListResponse
import com.labs.pokedex_cmp.domain.util.AppResult

interface PokemonService {
    suspend fun getPokemonList(limit: Int, offset: Int): AppResult<PokemonListResponse>
    suspend fun getPokemonDetail(name: String): AppResult<PokemonDetailResponse>
}