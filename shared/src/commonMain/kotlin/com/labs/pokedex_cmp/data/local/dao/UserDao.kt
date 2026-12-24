package com.labs.pokedex_cmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.labs.pokedex_cmp.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE is_login = 1 limit 1")
    fun observeLoggedInUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE is_login = 1 limit 1")
    suspend fun getLoginUser(): UserEntity?

    @Query("SELECT * FROM users where LOWER(username) = LOWER(:identifier) or LOWER(email) = LOWER(:identifier) limit 1")
    suspend fun getAccount(identifier: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("UPDATE users SET is_login = 0 WHERE is_login = 1")
    suspend fun clearLoggedInUsers()

    @Query("UPDATE users SET is_login = 1 WHERE id = :userId")
    suspend fun setUserLoggedIn(userId: Long)

    @Transaction
    suspend fun switchLoggedInUser(userId: Long) {
        clearLoggedInUsers()
        setUserLoggedIn(userId)
    }
}
