package com.labs.pokedex_cmp.domain.model

data class User(
    val id: Long,
    val fullName: String,
    val username: String,
    val email: String
)