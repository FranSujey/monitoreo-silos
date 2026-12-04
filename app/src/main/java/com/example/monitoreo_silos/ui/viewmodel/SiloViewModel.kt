package com.example.monitoreo_silos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoreo_silos.data.local.SiloEntity
import com.example.monitoreo_silos.data.repository.SiloRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SiloViewModel(private val repository: SiloRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Directrices y reportes emitidos por Jefatura visibles para Supervisor y Mantenimiento
    private val _reportesJefatura = MutableStateFlow(
        listOf(
            "Jefatura: Priorizar reposición en Silo S-3 (<15% stock).",
            "Jefatura: Validar calibración de sensores antes del turno nocturno."
        )
    )
    val reportesJefatura: StateFlow<List<String>> = _reportesJefatura.asStateFlow()

    // Conversión reactiva del Flow de Room a SiloUiState
    val uiState: StateFlow<SiloUiState> = repository.obtenerTodosLosSilos()
        .map { listaSilos ->
            if (listaSilos.isEmpty()) {
                SiloUiState.Empty
            } else {
                SiloUiState.Success(silos = listaSilos)
            }
        }
        .catch { error ->
            emit(SiloUiState.Error(message = error.localizedMessage ?: "Error desconocido"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SiloUiState.Loading
        )

    init {
        verificarYInicializarDatos()
    }

    // VERIFICAR E INICIALIZAR DATOS EN LA BASE LOCAL
    private fun verificarYInicializarDatos() {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val listaActual = repository
                    .obtenerTodosLosSilos()
                    .firstOrNull() ?: emptyList()

                if (listaActual.isEmpty()) {
                    repository.insertarSilosIniciales()
                }

            } catch (e: Exception) {
                e.printStackTrace()

            } finally {
                _isLoading.value = false
            }
        }
    }

    // Permite insertar un nuevo silo desde el panel de Supervisión
    fun insertarSilo(silo: SiloEntity) {
        viewModelScope.launch {
            repository.insertarSilo(silo)
        }
    }

    // Permite a Jefatura redactar reportes y mejoras compartidas en tiempo real
    fun agregarReporteJefatura(mensaje: String) {
        val limpio = mensaje.trim()
        if (limpio.isNotEmpty()) {
            _reportesJefatura.value = listOf("Jefatura: $limpio") + _reportesJefatura.value
        }
    }
}