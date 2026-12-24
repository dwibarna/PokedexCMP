package com.labs.pokedex_cmp.domain.model

data class PokemonAbility(
    val name: String,
    val isHidden: Boolean
)

data class PokemonDetail(
    val id: Long = 0,
    val name: String,
    val abilities: List<PokemonAbility>,
    val imageUrl: String = ""
)