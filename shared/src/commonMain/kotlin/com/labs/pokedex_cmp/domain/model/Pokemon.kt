package com.labs.pokedex_cmp.domain.model

data class Pokemon(
    val id: Long,
    val name: String,
    val imageUrl: String = ""
)
