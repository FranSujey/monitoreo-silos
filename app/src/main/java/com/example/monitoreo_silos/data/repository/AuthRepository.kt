package com.example.monitoreo_silos.data.repository

import com.example.monitoreo_silos.data.local.UserDao
import com.example.monitoreo_silos.data.local.UserEntity

class AuthRepository(private val userDao: UserDao) {

    suspend fun login(username: String, password: String): UserEntity? {
        return userDao.login(username, password)
    }

    suspend fun register(user: UserEntity): Boolean {
        val existing = userDao.getUserByUsername(user.username)
        if (existing != null) return false
        userDao.insertUser(user)
        return true
    }

    // EFT: Recuperar contraseña verificando que el usuario exista
    suspend fun recoverPassword(username: String, newPassword: String): Boolean {
        val existing = userDao.getUserByUsername(username) ?: return false
        return userDao.updatePassword(existing.username, newPassword) > 0
    }

    // EFT: Actualizar perfil del usuario actual
    suspend fun updateProfile(username: String, newNombre: String, newPassword: String): UserEntity? {
        val updated = userDao.updateProfile(username, newNombre, newPassword)
        return if (updated > 0) userDao.getUserByUsername(username) else null
    }
}