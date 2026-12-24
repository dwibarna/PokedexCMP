package com.labs.pokedex_cmp.data.remote.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonListResponse(
    @SerialName("count")
    val count: Int = 0,
    @SerialName("next")
    val next: String? = null,
    @SerialName("previous")
    val previous: String? = null,
    @SerialName("results")
    val results: List<PokemonListItemResponse> = emptyList()
)

@Serializable
data class PokemonListItemResponse(
    @SerialName("name")
    val name: String? = null,
    @SerialName("url")
    val url: String? = null
)