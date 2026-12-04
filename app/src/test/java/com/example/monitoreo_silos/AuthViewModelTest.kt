package com.example.monitoreo_silos

import com.example.monitoreo_silos.data.local.UserEntity
import com.example.monitoreo_silos.data.repository.AuthRepository
import com.example.monitoreo_silos.ui.viewmodel.AuthViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest : StringSpec({

    val testDispatcher = UnconfinedTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(testDispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    "login exitoso debe asignar currentUser, limpiar errorMessage y ejecutar onSuccess" {
        val repository = mockk<AuthRepository>()
        val usuarioMantenimiento = UserEntity(
            username = "mantenimiento",
            passwordHash = "1234",
            nombre = "Diego Vargas",
            rol = "MANTENIMIENTO"
        )
        coEvery { repository.login("mantenimiento", "1234") } returns usuarioMantenimiento

        val viewModel = AuthViewModel(repository)
        var callbackEjecutado = false

        viewModel.login("mantenimiento", "1234") { callbackEjecutado = true }

        callbackEjecutado shouldBe true
        viewModel.currentUser shouldBe usuarioMantenimiento
        viewModel.errorMessage shouldBe null
    }

    "login fallido debe asignar mensaje de error y mantener currentUser en null" {
        val repository = mockk<AuthRepository>()
        coEvery { repository.login("invalido", "0000") } returns null

        val viewModel = AuthViewModel(repository)
        var callbackEjecutado = false

        viewModel.login("invalido", "0000") { callbackEjecutado = true }

        callbackEjecutado shouldBe false
        viewModel.currentUser shouldBe null
        viewModel.errorMessage shouldBe "Credenciales incorrectas"
    }

    "register exitoso y duplicado deben actualizar errorMessage correctamente" {
        val repository = mockk<AuthRepository>()
        val nuevoUsuario = UserEntity(
            username = "jefatura2",
            passwordHash = "1234",
            nombre = "Ana Rojas",
            rol = "JEFATURA"
        )
        coEvery { repository.register(nuevoUsuario) } returnsMany listOf(true, false)

        val viewModel = AuthViewModel(repository)
        var registrado = false

        viewModel.register(nuevoUsuario) { registrado = true }
        registrado shouldBe true
        viewModel.errorMessage shouldBe null

        viewModel.register(nuevoUsuario) {}
        viewModel.errorMessage shouldBe "El nombre de usuario ya está registrado"
    }

    "logout debe limpiar la sesion activa de currentUser" {
        val repository = mockk<AuthRepository>()
        val usuario = UserEntity(
            username = "admin",
            passwordHash = "1234",
            nombre = "Carlos Soto",
            rol = "SUPERVISOR"
        )
        coEvery { repository.login("admin", "1234") } returns usuario

        val viewModel = AuthViewModel(repository)
        viewModel.login("admin", "1234") {}
        viewModel.logout()

        viewModel.currentUser shouldBe null
    }
})