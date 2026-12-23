package com.labs.pokedex_cmp.domain.usecase.pokemon

import com.labs.pokedex_cmp.domain.model.PokemonDetail
import com.labs.pokedex_cmp.domain.repository.PokemonRepository
import com.labs.pokedex_cmp.domain.util.AppResult

class GetPokemonDetailUseCase(
    private val pokemonRepository: PokemonRepository
) {
    suspend operator fun invoke(name: String): AppResult<PokemonDetail> = pokemonRepository.getPokemonDetail(name)
}