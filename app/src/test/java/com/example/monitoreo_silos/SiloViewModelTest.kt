package com.example.monitoreo_silos

import com.example.monitoreo_silos.data.local.SiloEntity
import com.example.monitoreo_silos.data.repository.SiloRepository
import com.example.monitoreo_silos.ui.viewmodel.SiloUiState
import com.example.monitoreo_silos.ui.viewmodel.SiloViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SiloViewModelTest : StringSpec({

    val testDispatcher = UnconfinedTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(testDispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    "uiState debe emitir Success cuando el repositorio retorna una lista con silos" {
        val repository = mockk<SiloRepository>(relaxed = true)
        val listaPrueba = listOf(
            SiloEntity(
                id = 1,
                granjaId = 101,
                capacidadTotal = 10000.0,
                cantidadDisponible = 8000.0,
                porcentajeLlenado = 80.0,
                tipoAlimento = "Maíz",
                estado = "Normal"
            )
        )
        every { repository.allSilos } returns flowOf(listaPrueba)
        every { repository.obtenerTodosLosSilos() } returns flowOf(listaPrueba)

        val viewModel = SiloViewModel(repository)
        val estadoActual = viewModel.uiState.first { it !is SiloUiState.Loading }

        estadoActual.shouldBeInstanceOf<SiloUiState.Success>()
        estadoActual.silos.size shouldBe 1
        estadoActual.silos.first().tipoAlimento shouldBe "Maíz"
    }

    "uiState debe emitir Empty cuando el repositorio retorna una lista vacia" {
        val repository = mockk<SiloRepository>(relaxed = true)
        every { repository.allSilos } returns flowOf(emptyList())
        every { repository.obtenerTodosLosSilos() } returns flowOf(emptyList())

        val viewModel = SiloViewModel(repository)
        val estadoActual = viewModel.uiState.first { it !is SiloUiState.Loading }

        estadoActual.shouldBeInstanceOf<SiloUiState.Empty>()
    }

    "uiState debe emitir Error cuando el repositorio lanza una excepcion" {
        val repository = mockk<SiloRepository>(relaxed = true)
        every { repository.obtenerTodosLosSilos() } returns flow {
            throw RuntimeException("Falla de base de datos")
        }

        val viewModel = SiloViewModel(repository)
        val estadoActual = viewModel.uiState.first { it !is SiloUiState.Loading }

        estadoActual.shouldBeInstanceOf<SiloUiState.Error>()
        estadoActual.message shouldBe "Falla de base de datos"
    }

    "insertarSilo debe delegar la insercion al repositorio" {
        val repository = mockk<SiloRepository>(relaxed = true)
        every { repository.obtenerTodosLosSilos() } returns flowOf(emptyList())
        val viewModel = SiloViewModel(repository)

        val nuevoSilo = SiloEntity(
            id = 5,
            granjaId = 101,
            capacidadTotal = 6000.0,
            cantidadDisponible = 3000.0,
            porcentajeLlenado = 50.0,
            tipoAlimento = "Sorgo",
            estado = "Normal"
        )

        viewModel.insertarSilo(nuevoSilo)

        coVerify { repository.insertarSilo(nuevoSilo) }
    }

    "agregarReporteJefatura debe agregar directriz al inicio y omitir textos vacios" {
        val repository = mockk<SiloRepository>(relaxed = true)
        every { repository.obtenerTodosLosSilos() } returns flowOf(emptyList())
        val viewModel = SiloViewModel(repository)
        val cantidadInicial = viewModel.reportesJefatura.value.size

        viewModel.agregarReporteJefatura("   ")
        viewModel.reportesJefatura.value.size shouldBe cantidadInicial

        viewModel.agregarReporteJefatura("Revisar humedad en Silo 1")
        viewModel.reportesJefatura.value.size shouldBe cantidadInicial + 1
        viewModel.reportesJefatura.value.first() shouldBe "Jefatura: Revisar humedad en Silo 1"
    }
})