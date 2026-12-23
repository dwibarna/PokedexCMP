package com.labs.pokedex_cmp.domain.usecase.pokemon

import com.labs.pokedex_cmp.domain.repository.PokemonRepository
import com.labs.pokedex_cmp.domain.util.AppResult

class LoadPagePokemonUseCase(
    private val pokemonRepository: PokemonRepository
) {
    suspend operator fun invoke(
        pageSize: Int = 10
    ): AppResult<Boolean> = pokemonRepository.loadNextPage(pageSize)
}