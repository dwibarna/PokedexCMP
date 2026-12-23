package com.labs.pokedex_cmp.domain.usecase.pokemon

import com.labs.pokedex_cmp.domain.model.Pokemon
import com.labs.pokedex_cmp.domain.repository.PokemonRepository
import kotlinx.coroutines.flow.Flow

class GetPokemonListUseCase(
    private val pokemonRepository: PokemonRepository
) {
    operator fun invoke(): Flow<List<Pokemon>> = pokemonRepository.observePokemonList()
}