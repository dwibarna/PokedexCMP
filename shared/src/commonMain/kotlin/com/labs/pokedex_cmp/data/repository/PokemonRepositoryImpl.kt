package com.labs.pokedex_cmp.data.repository

import com.labs.pokedex_cmp.data.local.dao.PokemonDao
import com.labs.pokedex_cmp.data.mapper.PokemonMapper
import com.labs.pokedex_cmp.data.remote.network.PokemonService
import com.labs.pokedex_cmp.domain.model.Pokemon
import com.labs.pokedex_cmp.domain.model.PokemonDetail
import com.labs.pokedex_cmp.domain.repository.PokemonRepository
import com.labs.pokedex_cmp.domain.util.AppError
import com.labs.pokedex_cmp.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PokemonRepositoryImpl(
    private val pokemonService: PokemonService,
    private val dao: PokemonDao
) : PokemonRepository {
    override fun observePokemonList(): Flow<List<Pokemon>> {
        return dao.getPokemonList().map { list ->
            list.map(PokemonMapper::entityToDomain)
        }
    }

    override suspend fun loadNextPage(pageSize: Int): AppResult<Boolean> {
        val offset = dao.getPokemonCount()
        return when (val response =
            pokemonService.getPokemonList(limit = pageSize, offset = offset)) {
            is AppResult.Success -> {
                val entities = response.data.results
                    .map { PokemonMapper.responseToEntity(it, isInList = true) }
                    .filter { it.id > 0L }
                if (entities.isNotEmpty()) {
                    dao.insertPokemonList(entities)
                }
                AppResult.Success(response.data.next != null && entities.isNotEmpty())
            }

            is AppResult.Error -> response
        }
    }

    override suspend fun searchPokemon(query: String): AppResult<List<Pokemon>> {
        val cleanQuery = query.trim().lowercase()
        if (cleanQuery.isEmpty())
            return AppResult.Success(emptyList())

        val localList = dao.searchPokemon(cleanQuery).map(PokemonMapper::entityToDomain)

        return when (val response = pokemonService.getPokemonDetail(cleanQuery)) {
            is AppResult.Error -> when {
                localList.isNotEmpty() -> AppResult.Success(localList)
                response.error == AppError.NotFound -> AppResult.Success(emptyList())
                else -> response
            }

            is AppResult.Success -> {
                val data = response.data
                dao.savePokemonDetail(PokemonMapper.detailResponseToEntity(data))
                dao.insertPokemon(
                    PokemonMapper.detailResponseToPokemonEntity(
                        data,
                        isInList = false
                    )
                )

                val item = Pokemon(
                    id = data.id.toLong(),
                    name = data.name.trim().lowercase(),
                    imageUrl = PokemonMapper.getImagePokemon(data.id.toLong())
                )
                val result = (listOf(item) + localList)
                    .distinctBy { it.id }
                    .sortedBy { it.id }
                AppResult.Success(result)
            }
        }


    }

    override suspend fun getPokemonDetail(name: String): AppResult<PokemonDetail> {
        val cleanName = name.trim().lowercase()
        val cache = dao.getDetailByName(cleanName)
        if (cache != null) {
            return AppResult.Success(PokemonMapper.detailEntityToDomain(cache))
        }

        return when (val response = pokemonService.getPokemonDetail(cleanName)) {
            is AppResult.Success -> {
                dao.savePokemonDetail(PokemonMapper.detailResponseToEntity(response.data))
                AppResult.Success(PokemonMapper.detailResponseToDomain(response.data))
            }

            is AppResult.Error -> response
        }
    }
}