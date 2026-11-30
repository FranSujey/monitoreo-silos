package com.example.monitoreo_silos.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.monitoreo_silos.data.local.SiloEntity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SiloCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSiloNormal = SiloEntity(
        id = 1,
        granjaId = 101,
        tipoAlimento = "Maíz",
        capacidadTotal = 1000.0,
        cantidadDisponible = 750.0,
        porcentajeLlenado = 75.0,
        estado = "Normal"
    )

    private val sampleSiloCritico = SiloEntity(
        id = 2,
        granjaId = 102,
        tipoAlimento = "Soya",
        capacidadTotal = 1000.0,
        cantidadDisponible = 150.0,
        porcentajeLlenado = 15.0,
        estado = "Crítico"
    )

    @Test
    fun siloCard_displaysBasicInformation() {
        composeTestRule.setContent {
            SiloCard(
                silo = sampleSiloNormal,
                onSiloClick = {}
            )
        }

        // Verify basic info nodes using onNodeWithText finders and assertIsDisplayed assertions
        composeTestRule.onNodeWithText("SILO-001").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tipo: Maíz").assertIsDisplayed()
        composeTestRule.onNodeWithText("75% (Normal)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nivel: 750 / 1000 kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("Registrar Movimiento / Incidencia").assertIsDisplayed()
    }

    @Test
    fun siloCard_expandsDetailsOnCardClick() {
        composeTestRule.setContent {
            SiloCard(
                silo = sampleSiloNormal,
                onSiloClick = {}
            )
        }

        // Before click, details like Granja ID are not visible
        composeTestRule.onNodeWithText("Granja ID: 101").assertDoesNotExist()

        // Perform click action on the card header/text node to expand
        composeTestRule.onNodeWithText("SILO-001").performClick()

        // Verify expanded detail nodes are now displayed
        composeTestRule.onNodeWithText("Granja ID: 101").assertIsDisplayed()
        composeTestRule.onNodeWithText("Capacidad Total: 1000.0 kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cantidad Disponible: 750.0 kg").assertIsDisplayed()
    }

    @Test
    fun siloCard_triggersCallbackOnButtonClick() {
        var clickedSilo: SiloEntity? = null

        composeTestRule.setContent {
            SiloCard(
                silo = sampleSiloNormal,
                onSiloClick = { silo -> clickedSilo = silo }
            )
        }

        // Perform click on button
        composeTestRule.onNodeWithText("Registrar Movimiento / Incidencia").performClick()

        // Verify callback was invoked with correct silo
        assertEquals(sampleSiloNormal, clickedSilo)
    }

    @Test
    fun siloCard_showsCriticalAlertWhenLevelLow() {
        composeTestRule.setContent {
            SiloCard(
                silo = sampleSiloCritico,
                onSiloClick = {}
            )
        }

        // Expand the card
        composeTestRule.onNodeWithText("SILO-002").performClick()

        // Verify critical alert notice is displayed when level < 20%
        composeTestRule
            .onNodeWithText("⚠️ ALERTA: Nivel crítico. Requiere reposición urgente.")
            .assertIsDisplayed()
    }
}
