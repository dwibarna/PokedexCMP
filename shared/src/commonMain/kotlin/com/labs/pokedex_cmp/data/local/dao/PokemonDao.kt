package com.labs.pokedex_cmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.labs.pokedex_cmp.data.local.entity.PokemonDetailEntity
import com.labs.pokedex_cmp.data.local.entity.PokemonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {
    @Query("SELECT * FROM pokemon WHERE is_in_list = 1 ORDER BY id ASC")
    fun getPokemonList(): Flow<List<PokemonEntity>>

    @Query("SELECT COUNT(*) FROM pokemon WHERE is_in_list = 1")
    suspend fun getPokemonCount(): Int

    @Query("SELECT * FROM pokemon WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): PokemonEntity?

    @Query("SELECT * FROM pokemon WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' ORDER BY id ASC")
    suspend fun searchPokemon(query: String): List<PokemonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPokemonList(items: List<PokemonEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPokemon(item: PokemonEntity)

    @Query("SELECT * FROM pokemon_detail WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getDetailByName(name: String): PokemonDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePokemonDetail(detail: PokemonDetailEntity)
}