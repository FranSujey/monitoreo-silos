package com.example.monitoreo_silos.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.monitoreo_silos.data.local.UserDao
import com.example.monitoreo_silos.data.local.UserEntity
import com.example.monitoreo_silos.data.repository.AuthRepository
import com.example.monitoreo_silos.ui.viewmodel.AuthViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Simple Fake UserDao for test instantiation of AuthViewModel
private class FakeUserDao : UserDao {
    override suspend fun login(username: String, password: String): UserEntity? = null
    override suspend fun getUserByUsername(username: String): UserEntity? = null
    override suspend fun insertUser(user: UserEntity) {}
}

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createFakeViewModel(): AuthViewModel {
        return AuthViewModel(AuthRepository(FakeUserDao()))
    }

    @Test
    fun loginScreen_rendersInitialElements() {
        val viewModel = createFakeViewModel()

        composeTestRule.setContent {
            LoginScreen(
                authViewModel = viewModel,
                onLoginSuccess = {},
                onNavigateToRegister = {},
                onNavigateToCamara = {},
                onNavigateToPruebaScreen = {}
            )
        }

        // Verify title & basic headers
        composeTestRule.onNodeWithText("Monitoreo de Silos").assertIsDisplayed()
        composeTestRule.onNodeWithText("Inicio de Sesión").assertIsDisplayed()

        // Verify input fields
        composeTestRule.onNodeWithText("Usuario").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()

        // Verify action button & navigation links
        composeTestRule.onNodeWithText("INGRESAR").assertIsDisplayed()
        composeTestRule.onNodeWithText("¿No tienes cuenta? Regístrate").assertIsDisplayed()
        composeTestRule.onNodeWithText("Abrir cámara").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prueba").assertIsDisplayed()
    }

    @Test
    fun loginScreen_handlesTextInputs() {
        val viewModel = createFakeViewModel()

        composeTestRule.setContent {
            LoginScreen(
                authViewModel = viewModel,
                onLoginSuccess = {},
                onNavigateToRegister = {},
                onNavigateToCamara = {},
                onNavigateToPruebaScreen = {}
            )
        }

        // Perform text input on Usuario field
        composeTestRule.onNodeWithText("Usuario")
            .performTextInput("admin_user")

        // Perform text input on Contraseña field
        composeTestRule.onNodeWithText("Contraseña")
            .performTextInput("secret123")

        // Verify text input values
        composeTestRule.onNodeWithText("admin_user").assertIsDisplayed()
    }

    @Test
    fun loginScreen_togglesPasswordVisibility() {
        val viewModel = createFakeViewModel()

        composeTestRule.setContent {
            LoginScreen(
                authViewModel = viewModel,
                onLoginSuccess = {},
                onNavigateToRegister = {},
                onNavigateToCamara = {},
                onNavigateToPruebaScreen = {}
            )
        }

        // Find password visibility toggle icon button and click it
        val toggleIconNode = composeTestRule.onNodeWithContentDescription("Mostrar contraseña")
        toggleIconNode.assertIsDisplayed()
        toggleIconNode.performClick()
    }

    @Test
    fun loginScreen_triggersNavigationCallbacksOnTextClick() {
        var registerNavigated = false
        var cameraNavigated = false
        var pruebaNavigated = false

        val viewModel = createFakeViewModel()

        composeTestRule.setContent {
            LoginScreen(
                authViewModel = viewModel,
                onLoginSuccess = {},
                onNavigateToRegister = { registerNavigated = true },
                onNavigateToCamara = { cameraNavigated = true },
                onNavigateToPruebaScreen = { pruebaNavigated = true }
            )
        }

        composeTestRule.onNodeWithText("¿No tienes cuenta? Regístrate").performClick()
        assertTrue("Register callback should be called", registerNavigated)

        composeTestRule.onNodeWithText("Abrir cámara").performClick()
        assertTrue("Camera callback should be called", cameraNavigated)

        composeTestRule.onNodeWithText("Prueba").performClick()
        assertTrue("Prueba callback should be called", pruebaNavigated)
    }

    @Test
    fun loginScreen_displaysErrorMessageWhenPresent() {
        val viewModel = createFakeViewModel().apply {
            errorMessage = "Credenciales incorrectas"
        }

        composeTestRule.setContent {
            LoginScreen(
                authViewModel = viewModel,
                onLoginSuccess = {},
                onNavigateToRegister = {},
                onNavigateToCamara = {},
                onNavigateToPruebaScreen = {}
            )
        }

        // Assert error message is displayed
        composeTestRule.onNodeWithText("Credenciales incorrectas").assertIsDisplayed()
    }
}
