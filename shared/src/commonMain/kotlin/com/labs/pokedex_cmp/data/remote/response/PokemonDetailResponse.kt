package com.labs.pokedex_cmp.data.remote.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonDetailResponse(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("name")
    val name: String = "",
    @SerialName("abilities")
    val abilities: List<AbilitySlotResponse> = emptyList()
)

@Serializable
data class AbilitySlotResponse(
    @SerialName("ability")
    val ability: AbilityInfoResponse?,
    @SerialName("is_hidden")
    val isHidden: Boolean = false
)

@Serializable
data class AbilityInfoResponse(
    @SerialName("name")
    val name: String = ""
)
