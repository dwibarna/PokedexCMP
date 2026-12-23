package com.labs.pokedex_cmp.domain.model

data class PokemonAbility(
    val name: String,
    val isHidden: Boolean
)

data class PokemonDetail(
    val name: String,
    val abilities: List<PokemonAbility>
)