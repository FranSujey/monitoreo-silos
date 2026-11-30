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

    "registrarCarga debe sumar stock, recalcular porcentaje a Normal y sincronizar PUT con backend" {
        val siloInicial = SiloEntity(
            id = 1,
            granjaId = 101,
            capacidadTotal = 10000.0,
            cantidadDisponible = 2000.0, // 20% -> Advertencia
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
        coVerify {
            remoteApi.actualizarSilo(1, match { it.cantidadDisponible == 5000.0 })
        }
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
                it.cantidadDisponible == 10000.0 &&
                        it.porcentajeLlenado == 100.0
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

    "registrarCarga debe retornar false si el silo no existe" {
        coEvery { siloDao.getSiloById(99) } returns null

        val resultado = repository.registrarCarga(siloId = 99, cantidadIngresada = 500.0)

        resultado shouldBe false
        coVerify(exactly = 0) { siloDao.updateSilo(any()) }
    }

    "insertSilo debe guardar localmente en Room y enviar POST al microservicio Spring Boot" {
        val nuevoSilo = SiloEntity(
            id = 4,
            granjaId = 104,
            capacidadTotal = 8000.0,
            cantidadDisponible = 4000.0,
            porcentajeLlenado = 50.0,
            tipoAlimento = "Avena",
            estado = "Normal"
        )

        repository.insertSilo(nuevoSilo)

        coVerify { siloDao.insertSilo(nuevoSilo) }
        coVerify { remoteApi.crearSilo(match { it.tipoAlimento == "Avena" && it.granjaId == 104 }) }
    }
})