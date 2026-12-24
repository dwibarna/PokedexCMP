package com.labs.pokedex_cmp.data.mapper

import com.labs.pokedex_cmp.data.local.entity.UserEntity
import com.labs.pokedex_cmp.domain.model.User

object UserMapper {
    fun entityToDomain(entity: UserEntity): User {
        with(entity) {
            return User(
                id = id,
                fullName = fullName,
                username = username,
                email = email
            )
        }
    }
}