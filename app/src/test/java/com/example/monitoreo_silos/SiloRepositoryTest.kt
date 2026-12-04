package com.example.monitoreo_silos

import com.example.monitoreo_silos.data.local.SiloDao
import com.example.monitoreo_silos.data.local.SiloEntity
import com.example.monitoreo_silos.data.remote.SiloBackendService
import com.example.monitoreo_silos.data.remote.SiloRemoteDto
import com.example.monitoreo_silos.data.repository.SiloRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.flow.flowOf

class SiloRepositoryTest : StringSpec({

    lateinit var siloDao: SiloDao
    lateinit var remoteApi: SiloBackendService
    lateinit var repository: SiloRepository

    beforeTest {
        siloDao = mockk(relaxed = true)
        remoteApi = mockk(relaxed = true)
        every { siloDao.getAllSilos() } returns flowOf(emptyList())
        repository = SiloRepository(siloDao, remoteApi)
    }

    "sincronizarDesdeBackend debe mapear DTOs remotos y guardarlos en Room" {
        val dtos = listOf(
            SiloRemoteDto(
                id = 10,
                granjaId = 201,
                capacidadTotal = 9000.0,
                cantidadDisponible = 4500.0,
                porcentajeLlenado = 50.0,
                tipoAlimento = "Maíz Amarillo",
                estado = "Normal"
            )
        )
        coEvery { remoteApi.obtenerSilos() } returns dtos

        repository.sincronizarDesdeBackend()

        coVerify {
            siloDao.insertSilos(match { lista ->
                lista.size == 1 && lista.first().id == 10 && lista.first().tipoAlimento == "Maíz Amarillo"
            })
        }
    }

    "registrarCarga debe sumar stock, recalcular porcentaje a Normal y sincronizar PUT con backend" {
        val siloInicial = SiloEntity(
            id = 1,
            granjaId = 101,
            capacidadTotal = 10000.0,
            cantidadDisponible = 2000.0,
            porcentajeLlenado = 20.0,
            tipoAlimento = "Maíz",
            estado = "Advertencia"
        )
        coEvery { siloDao.getSiloById(1) } returns siloInicial

        val resultado = repository.registrarCarga(siloId = 1, cantidadIngresada = 3000.0)

        resultado shouldBe true
        coVerify {
            siloDao.updateSilo(match {
                it.cantidadDisponible == 5000.0 &&
                        it.porcentajeLlenado == 50.0 &&
                        it.estado == "Normal"
            })
        }
        coVerify { remoteApi.actualizarSilo(1, match { it.cantidadDisponible == 5000.0 }) }
    }

    "registrarCarga no debe superar la capacidadTotal maxima del silo" {
        val siloCasiLleno = SiloEntity(
            id = 2,
            granjaId = 102,
            capacidadTotal = 10000.0,
            cantidadDisponible = 9000.0,
            porcentajeLlenado = 90.0,
            tipoAlimento = "Trigo",
            estado = "Normal"
        )
        coEvery { siloDao.getSiloById(2) } returns siloCasiLleno

        repository.registrarCarga(siloId = 2, cantidadIngresada = 5000.0)

        coVerify {
            siloDao.updateSilo(match {
                it.cantidadDisponible == 10000.0 && it.porcentajeLlenado == 100.0
            })
        }
    }

    "registrarDescarga debe restar stock, cambiar estado a Critico y sincronizar con backend" {
        val siloInicial = SiloEntity(
            id = 3,
            granjaId = 103,
            capacidadTotal = 10000.0,
            cantidadDisponible = 2500.0,
            porcentajeLlenado = 25.0,
            tipoAlimento = "Soya",
            estado = "Advertencia"
        )
        coEvery { siloDao.getSiloById(3) } returns siloInicial

        val resultado = repository.registrarDescarga(siloId = 3, cantidadRetirada = 1500.0)

        resultado shouldBe true
        coVerify {
            siloDao.updateSilo(match {
                it.cantidadDisponible == 1000.0 &&
                        it.porcentajeLlenado == 10.0 &&
                        it.estado == "Crítico"
            })
        }
        coVerify { remoteApi.actualizarSilo(3, any()) }
    }

    "registrarCarga y registrarDescarga deben retornar false si el silo no existe" {
        coEvery { siloDao.getSiloById(99) } returns null

        repository.registrarCarga(siloId = 99, cantidadIngresada = 500.0) shouldBe false
        repository.registrarDescarga(siloId = 99, cantidadRetirada = 500.0) shouldBe false
        coVerify(exactly = 0) { siloDao.updateSilo(any()) }
    }

    "insertSilo y actualizarSilo deben persistir en Room y sincronizar con Spring Boot" {
        val silo = SiloEntity(
            id = 4,
            granjaId = 104,
            capacidadTotal = 8000.0,
            cantidadDisponible = 4000.0,
            porcentajeLlenado = 50.0,
            tipoAlimento = "Avena",
            estado = "Normal"
        )

        repository.insertSilo(silo)
        repository.actualizarSilo(silo)

        coVerify { siloDao.insertSilo(silo) }
        coVerify { remoteApi.crearSilo(match { it.tipoAlimento == "Avena" }) }
        coVerify { siloDao.updateSilo(silo) }
        coVerify { remoteApi.actualizarSilo(4, any()) }
    }

    "eliminarSilo debe invocar DELETE en el microservicio Spring Boot" {
        repository.eliminarSilo(7)
        coVerify { remoteApi.eliminarSilo(7) }
    }

    "insertarSilosIniciales debe precargar 3 silos locales y enviarlos al backend" {
        repository.insertarSilosIniciales()

        coVerify { siloDao.insertSilos(match { it.size == 3 }) }
        coVerify(exactly = 3) { remoteApi.crearSilo(any()) }
    }
})