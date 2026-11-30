package com.example.monitoreo_silos.data.repository

import com.example.monitoreo_silos.data.local.SiloDao
import com.example.monitoreo_silos.data.local.SiloEntity
import com.example.monitoreo_silos.data.remote.BackendRetrofitInstance
import com.example.monitoreo_silos.data.remote.SiloBackendService
import com.example.monitoreo_silos.data.remote.SiloRemoteDto
import kotlinx.coroutines.flow.Flow

class SiloRepository(
    private val siloDao: SiloDao,
    private val remoteApi: SiloBackendService = BackendRetrofitInstance.api
) {

    // Flujo continuo para observar la lista completa de silos locales
    val allSilos: Flow<List<SiloEntity>> = siloDao.getAllSilos()

    fun obtenerTodosLosSilos(): Flow<List<SiloEntity>> = siloDao.getAllSilos()

    // =========================================================================
    // 1. READ (GET) - Sincronizar silos desde el microservicio Spring Boot
    // =========================================================================
    suspend fun sincronizarDesdeBackend() {
        try {
            val silosRemotos = remoteApi.obtenerSilos()
            if (silosRemotos.isNotEmpty()) {
                val entidades = silosRemotos.map { dto ->
                    SiloEntity(
                        id = dto.id ?: 0,
                        granjaId = dto.granjaId,
                        capacidadTotal = dto.capacidadTotal,
                        cantidadDisponible = dto.cantidadDisponible,
                        porcentajeLlenado = dto.porcentajeLlenado,
                        tipoAlimento = dto.tipoAlimento,
                        estado = dto.estado
                    )
                }
                siloDao.insertSilos(entidades)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =========================================================================
    // 2. CREATE (POST) - Guardar en Room y enviar al microservicio Spring Boot
    // =========================================================================
    suspend fun insertSilo(silo: SiloEntity) {
        siloDao.insertSilo(silo)
        enviarPostAlBackend(silo)
    }

    suspend fun insertarSilo(siloEntity: SiloEntity) {
        siloDao.insertSilo(siloEntity)
        enviarPostAlBackend(siloEntity)
    }

    private suspend fun enviarPostAlBackend(silo: SiloEntity) {
        try {
            remoteApi.crearSilo(silo.toRemoteDto())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =========================================================================
    // 3. UPDATE (PUT) - Actualizar en Room y sincronizar con Spring Boot
    // =========================================================================
    suspend fun actualizarSilo(silo: SiloEntity) {
        siloDao.updateSilo(silo)
        sincronizarPutConBackend(silo)
    }

    // Registrar Carga de Alimento (Suma stock y recalculación de porcentaje y estado)
    suspend fun registrarCarga(siloId: Int, cantidadIngresada: Double): Boolean {
        val silo = siloDao.getSiloById(siloId) ?: return false
        val nuevaCantidad =
            (silo.cantidadDisponible + cantidadIngresada).coerceAtMost(silo.capacidadTotal)
        val nuevoPorcentaje =
            if (silo.capacidadTotal > 0) (nuevaCantidad / silo.capacidadTotal) * 100.0 else 0.0
        val nuevoEstado = calcularEstado(nuevaCantidad, silo.capacidadTotal)

        val siloActualizado = silo.copy(
            cantidadDisponible = nuevaCantidad,
            porcentajeLlenado = nuevoPorcentaje,
            estado = nuevoEstado
        )
        siloDao.updateSilo(siloActualizado)
        sincronizarPutConBackend(siloActualizado)
        return true
    }

    // Registrar Descarga de Alimento (Resta stock y recalculación de porcentaje y estado)
    suspend fun registrarDescarga(siloId: Int, cantidadRetirada: Double): Boolean {
        val silo = siloDao.getSiloById(siloId) ?: return false
        val nuevaCantidad = (silo.cantidadDisponible - cantidadRetirada).coerceAtLeast(0.0)
        val nuevoPorcentaje =
            if (silo.capacidadTotal > 0) (nuevaCantidad / silo.capacidadTotal) * 100.0 else 0.0
        val nuevoEstado = calcularEstado(nuevaCantidad, silo.capacidadTotal)

        val siloActualizado = silo.copy(
            cantidadDisponible = nuevaCantidad,
            porcentajeLlenado = nuevoPorcentaje,
            estado = nuevoEstado
        )
        siloDao.updateSilo(siloActualizado)
        sincronizarPutConBackend(siloActualizado)
        return true
    }

    private suspend fun sincronizarPutConBackend(silo: SiloEntity) {
        try {
            if (silo.id > 0) {
                remoteApi.actualizarSilo(silo.id, silo.toRemoteDto())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =========================================================================
    // 4. DELETE - Eliminar silo en el microservicio Spring Boot (y local si existe)
    // =========================================================================
    suspend fun eliminarSilo(siloId: Int) {
        try {
            remoteApi.eliminarSilo(siloId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Función de negocio según umbrales del caso
    private fun calcularEstado(cantidad: Double, capacidadTotal: Double): String {
        if (capacidadTotal <= 0) return "Desconocido"
        val porcentaje = (cantidad / capacidadTotal) * 100.0
        return when {
            porcentaje > 30.0 -> "Normal"
            porcentaje in 15.0..30.0 -> "Advertencia"
            else -> "Crítico"
        }
    }

    suspend fun insertarSilosIniciales() {
        val silosIniciales = listOf(
            SiloEntity(
                id = 1,
                granjaId = 101,
                tipoAlimento = "Maíz",
                capacidadTotal = 10000.0,
                cantidadDisponible = 8500.0,
                porcentajeLlenado = 85.0,
                estado = "Normal"
            ),
            SiloEntity(
                id = 2,
                granjaId = 102,
                tipoAlimento = "Trigo",
                capacidadTotal = 15000.0,
                cantidadDisponible = 4000.0,
                porcentajeLlenado = 26.0,
                estado = "Advertencia"
            ),
            SiloEntity(
                id = 3,
                granjaId = 103,
                tipoAlimento = "Soya",
                capacidadTotal = 12000.0,
                cantidadDisponible = 1200.0,
                porcentajeLlenado = 10.0,
                estado = "Crítico"
            )
        )
        siloDao.insertSilos(silosIniciales)
        silosIniciales.forEach { enviarPostAlBackend(it) }
    }

    // Función de extensión para mapear SiloEntity -> SiloRemoteDto
    private fun SiloEntity.toRemoteDto(): SiloRemoteDto = SiloRemoteDto(
        id = if (id > 0) id else null,
        granjaId = granjaId,
        capacidadTotal = capacidadTotal,
        cantidadDisponible = cantidadDisponible,
        porcentajeLlenado = porcentajeLlenado,
        tipoAlimento = tipoAlimento,
        estado = estado
    )
}