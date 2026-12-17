package com.example.monitoreo_silos.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.monitoreo_silos.data.remote.ClimaRetrofitInstance
import com.example.monitoreo_silos.ui.screens.*
import com.example.monitoreo_silos.ui.viewmodel.AuthViewModel
import com.example.monitoreo_silos.ui.viewmodel.FormMovimientoViewModel
import com.example.monitoreo_silos.ui.viewmodel.SiloUiState
import com.example.monitoreo_silos.ui.viewmodel.SiloViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object AdminDashboard : Screen("admin_dashboard")
    object CameraGallery : Screen("camera_gallery")

    object SiloDetail : Screen("silo_detail/{siloId}") {
        fun createRoute(siloId: Int) = "silo_detail/$siloId"
    }

    object FormMovimiento : Screen("form_movimiento/{siloId}") {
        fun createRoute(siloId: Int) = "form_movimiento/$siloId"
    }
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    siloViewModel: SiloViewModel,
    formMovimientoViewModel: FormMovimientoViewModel
) {
    val navController = rememberNavController()
    val silosUiState by siloViewModel.uiState.collectAsState()
    val reportesJefatura by siloViewModel.reportesJefatura.collectAsState()

    val silosList = when (val state = silosUiState) {
        is SiloUiState.Success -> state.silos
        else -> emptyList()
    }

    val usuarioActual = authViewModel.currentUser?.nombre
        ?: authViewModel.currentUser?.username
        ?: "Usuario"

    val rolActual = authViewModel.currentUser?.rol ?: "OPERARIO"

    // Estado compartido del clima en vivo desde Open-Meteo (Retrofit)
    var climaCompacto by remember { mutableStateOf("--°C") }

    LaunchedEffect(Unit) {
        try {
            val respuesta = ClimaRetrofitInstance.api.obtenerClimaActual()
            climaCompacto = "${respuesta.currentWeather.temperature}°C"
        } catch (e: Exception) {
            climaCompacto = "Offline"
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        // LOGIN
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    val userRol = authViewModel.currentUser?.rol
                    val destino = if (userRol == "SUPERVISOR" || userRol == "JEFATURA") {
                        Screen.AdminDashboard.route
                    } else {
                        Screen.Home.route
                    }

                    navController.navigate(destino) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // REGISTRO
        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    val userRol = authViewModel.currentUser?.rol
                    val destino = if (userRol == "SUPERVISOR" || userRol == "JEFATURA") {
                        Screen.AdminDashboard.route
                    } else {
                        Screen.Home.route
                    }

                    navController.navigate(destino) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() },
                onCamaraClick = { navController.navigate(Screen.CameraGallery.route) }
            )
        }

        // CÁMARA Y GALERÍA
        composable(Screen.CameraGallery.route) {
            CamaraGaleriaScreen()
        }

        // HOME (OPERARIO Y MANTENIMIENTO)
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = siloViewModel,
                usuario = usuarioActual,
                rol = rolActual,
                temperaturaActual = climaCompacto,
                reportesJefatura = reportesJefatura,
                onSiloClick = { silo ->
                    navController.navigate(Screen.SiloDetail.createRoute(silo.id))
                },
                onRegistrarCargaRapida = { silo ->
                    navController.navigate(Screen.FormMovimiento.createRoute(silo.id))
                },
                onCameraClick = { navController.navigate(Screen.CameraGallery.route) },
                onCerrarSesion = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true }},
                onActualizarPerfil = { nuevoNombre, nuevaClave, onResult ->
                    authViewModel.updateProfile(nuevoNombre, nuevaClave, onResult)
                }
            )
        }

        // PANEL DE CONTROL (SUPERVISOR Y JEFATURA)
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                silos = silosList,
                nombreUsuario = usuarioActual,
                rolUsuario = rolActual,
                temperaturaActual = climaCompacto,
                reportesJefatura = reportesJefatura,
                onAgregarReporteJefatura = { texto ->
                    siloViewModel.agregarReporteJefatura(texto)
                },
                onAbrirCamara = { navController.navigate(Screen.CameraGallery.route) },
                onSiloClick = { silo ->
                    navController.navigate(Screen.SiloDetail.createRoute(silo.id))
                },
                onAgregarSilo = { nuevoSilo ->
                    siloViewModel.insertarSilo(nuevoSilo)
                },
                onCerrarSesion = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // DETALLE DEL SILO
        composable(
            route = Screen.SiloDetail.route,
            arguments = listOf(navArgument("siloId") { type = NavType.IntType })
        ) { backStackEntry ->
            val siloId = backStackEntry.arguments?.getInt("siloId") ?: 0
            val silo = silosList.find { it.id == siloId }

            silo?.let { siloEncontrado ->
                SiloDetailScreen(
                    silo = siloEncontrado,
                    onBackClick = { navController.popBackStack() },
                    onRegistrarMovimiento = {
                        navController.navigate(Screen.FormMovimiento.createRoute(siloEncontrado.id))
                    },
                    popBackStack = { navController.popBackStack() }
                )
            }
        }

        // FORMULARIO DE MOVIMIENTO
        composable(
            route = Screen.FormMovimiento.route,
            arguments = listOf(navArgument("siloId") { type = NavType.IntType })
        ) { backStackEntry ->
            val siloId = backStackEntry.arguments?.getInt("siloId") ?: 0
            val silo = silosList.find { it.id == siloId }

            silo?.let { siloEncontrado ->
                FormMovimientoScreen(
                    silo = siloEncontrado,
                    viewModel = formMovimientoViewModel,
                    onGuardarExitoso = { navController.popBackStack() }
                )
            }
        }
    }
}