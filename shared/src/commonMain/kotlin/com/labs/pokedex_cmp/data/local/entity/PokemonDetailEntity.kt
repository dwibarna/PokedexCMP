package com.labs.pokedex_cmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_detail")
data class PokemonDetailEntity(
    @PrimaryKey val name: String,
    val id: Long = 0,
    @ColumnInfo("abilities_json") val abilitiesJson: String
)