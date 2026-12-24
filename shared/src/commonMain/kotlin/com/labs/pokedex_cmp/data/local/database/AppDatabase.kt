package com.labs.pokedex_cmp.data.local.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.labs.pokedex_cmp.data.local.dao.PokemonDao
import com.labs.pokedex_cmp.data.local.dao.UserDao
import com.labs.pokedex_cmp.data.local.entity.PokemonDetailEntity
import com.labs.pokedex_cmp.data.local.entity.PokemonEntity
import com.labs.pokedex_cmp.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, PokemonEntity::class, PokemonDetailEntity::class],
    version = 1,
    exportSchema = false
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun pokemonDao(): PokemonDao
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}