package com.example.monitoreo_silos.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Query("SELECT * FROM usuarios WHERE username = :username AND passwordHash = :password LIMIT 1")
    suspend fun login(username: String, password: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM usuarios WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    // EFT: Recuperar / restablecer contraseña
    @Query("UPDATE usuarios SET passwordHash = :newPassword WHERE username = :username")
    suspend fun updatePassword(username: String, newPassword: String): Int

    // EFT: Modificar perfil (nombre y contraseña opcional)
    @Query("UPDATE usuarios SET nombre = :nombre, passwordHash = :newPassword WHERE username = :username")
    suspend fun updateProfile(username: String, nombre: String, newPassword: String): Int
}