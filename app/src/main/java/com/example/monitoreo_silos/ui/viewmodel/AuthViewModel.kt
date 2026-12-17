package com.example.monitoreo_silos.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoreo_silos.data.local.UserEntity
import com.example.monitoreo_silos.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    var currentUser by mutableStateOf<UserEntity?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)

    fun login(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = repository.login(username, password)
            if (user != null) {
                currentUser = user
                errorMessage = null
                onSuccess()
            } else {
                errorMessage = "Credenciales incorrectas"
            }
        }
    }

    fun register(user: UserEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val success = repository.register(user)
            if (success) {
                errorMessage = null
                onSuccess()
            } else {
                errorMessage = "El nombre de usuario ya está registrado"
            }
        }
    }

    // EFT: Recuperación de contraseña
    fun recoverPassword(
        username: String,
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (username.isBlank() || newPassword.length < 4) {
            onResult(false, "Ingresa un usuario válido y una clave de al menos 4 caracteres")
            return
        }
        viewModelScope.launch {
            val ok = repository.recoverPassword(username.trim(), newPassword)
            if (ok) {
                onResult(true, "Contraseña actualizada correctamente")
            } else {
                onResult(false, "El usuario no existe")
            }
        }
    }

    // EFT: Modificación de perfil
    fun updateProfile(
        newNombre: String,
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val user = currentUser ?: return
        if (newNombre.isBlank() || newPassword.length < 4) {
            onResult(false, "El nombre no puede estar vacío y la clave debe tener al menos 4 caracteres")
            return
        }
        viewModelScope.launch {
            val updated = repository.updateProfile(user.username, newNombre.trim(), newPassword)
            if (updated != null) {
                currentUser = updated
                onResult(true, "Perfil actualizado")
            } else {
                onResult(false, "No se pudo actualizar el perfil")
            }
        }
    }

    fun logout() {
        currentUser = null
    }
}