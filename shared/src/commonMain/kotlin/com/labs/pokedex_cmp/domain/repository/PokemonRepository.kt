package com.labs.pokedex_cmp.domain.repository

import com.labs.pokedex_cmp.domain.model.Pokemon
import com.labs.pokedex_cmp.domain.model.PokemonDetail
import com.labs.pokedex_cmp.domain.util.AppResult
import kotlinx.coroutines.flow.Flow

interface PokemonRepository {
    fun observePokemonList(): Flow<List<Pokemon>>
    suspend fun loadNextPage(pageSize: Int = 10): AppResult<Boolean>
    suspend fun searchPokemon(query: String): AppResult<List<Pokemon>>
    suspend fun getPokemonDetail(name: String): AppResult<PokemonDetail>
}