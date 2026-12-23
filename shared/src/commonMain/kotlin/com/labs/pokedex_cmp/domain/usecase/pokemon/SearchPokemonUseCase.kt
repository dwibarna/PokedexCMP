package com.labs.pokedex_cmp.domain.usecase.pokemon

import androidx.room.Query
import com.labs.pokedex_cmp.domain.model.Pokemon
import com.labs.pokedex_cmp.domain.repository.PokemonRepository
import com.labs.pokedex_cmp.domain.util.AppResult

class SearchPokemonUseCase(
    private val pokemonRepository: PokemonRepository
) {
    suspend operator fun invoke(query: String): AppResult<List<Pokemon>> =
        pokemonRepository.searchPokemon(query)
}