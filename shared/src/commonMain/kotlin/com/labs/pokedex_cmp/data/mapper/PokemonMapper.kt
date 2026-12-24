package com.labs.pokedex_cmp.data.mapper

import com.labs.pokedex_cmp.data.local.entity.PokemonDetailEntity
import com.labs.pokedex_cmp.data.local.entity.PokemonEntity
import com.labs.pokedex_cmp.data.remote.response.PokemonDetailResponse
import com.labs.pokedex_cmp.data.remote.response.PokemonListItemResponse
import com.labs.pokedex_cmp.domain.model.Pokemon
import com.labs.pokedex_cmp.domain.model.PokemonAbility
import com.labs.pokedex_cmp.domain.model.PokemonDetail


object PokemonMapper {
    fun getImagePokemon(id: Long) =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

    fun entityToDomain(pokemonEntity: PokemonEntity): Pokemon =
        with(pokemonEntity) {
            Pokemon(
                id = id,
                name = name,
                imageUrl = getImagePokemon(id)
            )
        }

    fun responseToEntity(item: PokemonListItemResponse, isInList: Boolean = true): PokemonEntity {
        return PokemonEntity(
            id = item.url?.trimEnd('/')?.substringAfterLast('/')?.toLongOrNull() ?: 0L,
            name = item.name ?: "",
            url = item.url ?: "",
            isInList = isInList
        )
    }

    fun detailResponseToDomain(response: PokemonDetailResponse): PokemonDetail =
        PokemonDetail(
            id = response.id.toLong(),
            name = response.name,
            imageUrl = getImagePokemon(response.id.toLong()),
            abilities = response.abilities.mapNotNull { slot ->
                val ability = slot.ability?.name.orEmpty().trim()
                if (ability.isEmpty())
                    null
                else
                    PokemonAbility(
                        name = ability,
                        isHidden = slot.isHidden
                    )
            }
        )

    fun detailEntityToDomain(entity: PokemonDetailEntity): PokemonDetail {
        val abilities = entity.abilitiesJson
            .split(",")
            .filter { it.isNotBlank() }
            .map { item ->
                val parts = item.split(":")
                PokemonAbility(
                    name = parts.getOrElse(0) { "" },
                    isHidden = parts.getOrNull(1)?.toBooleanStrictOrNull() ?: false
                )
            }
        return PokemonDetail(
            id = entity.id,
            name = entity.name,
            abilities = abilities,
            imageUrl = getImagePokemon(entity.id)
        )
    }

    fun detailResponseToPokemonEntity(
        item: PokemonDetailResponse,
        isInList: Boolean = false
    ): PokemonEntity = PokemonEntity(
        id = item.id.toLong(),
        name = item.name.trim().lowercase(),
        url = "https://pokeapi.co/api/v2/pokemon/${item.id}/",
        isInList = isInList
    )

    fun detailResponseToEntity(item: PokemonDetailResponse): PokemonDetailEntity {
        val abilitiesText = item.abilities.mapNotNull { slot ->
            val abilityName = slot.ability?.name.orEmpty().trim()
            if (abilityName.isEmpty()) null else "$abilityName:${slot.isHidden}"
        }.joinToString(",")

        return PokemonDetailEntity(
            id = item.id.toLong(),
            name = item.name.trim().lowercase(),
            abilitiesJson = abilitiesText
        )
    }
}