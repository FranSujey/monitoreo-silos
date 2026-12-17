package com.example.monitoreo_silos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.monitoreo_silos.data.local.AppDatabase
import com.example.monitoreo_silos.data.local.UserEntity
import com.example.monitoreo_silos.data.repository.AuthRepository
import com.example.monitoreo_silos.data.repository.SiloRepository
import com.example.monitoreo_silos.navigation.AppNavigation
import com.example.monitoreo_silos.ui.theme.MonitoreoSilosTheme
import com.example.monitoreo_silos.ui.viewmodel.AuthViewModel
import com.example.monitoreo_silos.ui.viewmodel.FormMovimientoViewModel
import com.example.monitoreo_silos.ui.viewmodel.SiloViewModel
import com.example.monitoreo_silos.util.NotificacionHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificacionHelper.crearCanalNotificaciones(this)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }



        WindowCompat.setDecorFitsSystemWindows(window, false)

        val database = AppDatabase.getDatabase(this)
        val siloRepository = SiloRepository(database.siloDao())
        val authRepository = AuthRepository(database.userDao())

        // Precarga de los 4 perfiles operativos
        lifecycleScope.launch {
            authRepository.register(
                UserEntity(
                    username = "operario",
                    passwordHash = "1234",
                    nombre = "Juan Soto",
                    rol = "OPERARIO"
                )
            )
            authRepository.register(
                UserEntity(
                    username = "admin",
                    passwordHash = "1234",
                    nombre = "Carlos Pérez",
                    rol = "SUPERVISOR"
                )
            )
            authRepository.register(
                UserEntity(
                    username = "jefatura",
                    passwordHash = "1234",
                    nombre = "Elena Rojas",
                    rol = "JEFATURA"
                )
            )

            authRepository.register(
                UserEntity(
                    username = "mantenimiento",
                    passwordHash = "1234",
                    nombre = "Laura Méndez",
                    rol = "MANTENIMIENTO"
                )
            )
        }

        val siloViewModel = SiloViewModel(siloRepository)
        val formMovimientoViewModel = FormMovimientoViewModel(siloRepository)
        val authViewModel = AuthViewModel(authRepository)

        setContent {
            MonitoreoSilosTheme {
                AppNavigation(
                    authViewModel = authViewModel,
                    siloViewModel = siloViewModel,
                    formMovimientoViewModel = formMovimientoViewModel
                )
            }

        }

    }
}