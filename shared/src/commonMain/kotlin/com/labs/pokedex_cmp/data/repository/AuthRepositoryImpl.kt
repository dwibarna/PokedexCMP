package com.labs.pokedex_cmp.data.repository

import com.labs.pokedex_cmp.data.local.dao.UserDao
import com.labs.pokedex_cmp.data.local.entity.UserEntity
import com.labs.pokedex_cmp.data.mapper.UserMapper
import com.labs.pokedex_cmp.domain.model.User
import com.labs.pokedex_cmp.domain.repository.AuthRepository
import com.labs.pokedex_cmp.domain.security.PasswordHasher
import com.labs.pokedex_cmp.domain.util.AppError
import com.labs.pokedex_cmp.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val dao: UserDao,
    private val passwordHasher: PasswordHasher
): AuthRepository {
    override fun observeCurrentUser(): Flow<User?> {
        return dao.observeLoggedInUser().map { entity -> entity?.let(UserMapper::entityToDomain) }
    }

    override suspend fun getCurrentUser(): User? {
        return dao.getLoginUser()?.let(UserMapper::entityToDomain)
    }

    override suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): AppResult<User> {
        if (dao.findByUsername(username) != null)
            return AppResult.Error(AppError.Auth("Username is already registered"))

        if (dao.findByEmail(email) != null)
            return AppResult.Error(AppError.Auth("email is already registered"))

        val userEntity = UserEntity(
            fullName = fullName,
            username = username,
            email = email,
            password = passwordHasher.hash(password),
            isLogin = false
        )

        return try {
            val entityId = dao.insertUser(userEntity)
            AppResult.Success(UserMapper.entityToDomain(entity = userEntity.copy(id = entityId)))
        } catch (e: Exception) {
            AppResult.Error(AppError.Unknown(e.message ?: "Failed to register"))
        }
    }

    override suspend fun login(
        identifier: String,
        password: String
    ): AppResult<User> {
        val user = dao.getAccount(identifier) ?: return AppResult.Error(AppError.Auth("Account not found"))

        if (passwordHasher.verify(password, user.password).not())
            return AppResult.Error(AppError.Auth("Incorrect password"))

        dao.switchLoggedInUser(user.id)
        return AppResult.Success(UserMapper.entityToDomain(user.copy(isLogin = true)))
    }

    override suspend fun logout() {
        dao.clearLoggedInUsers()
    }
}