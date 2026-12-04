package com.example.monitoreo_silos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VerdeBosque80,
    onPrimary = VerdeBosqueDark,
    primaryContainer = VerdeBosquePrimary,
    onPrimaryContainer = VerdeSalviaContainer,
    secondary = VerdeOliva80,
    background = FondoOscuro,
    surface = SuperficieOscura,
    surfaceVariant = Color(0xFF263028),
    onBackground = Color(0xFFE2E8E3),
    onSurface = Color(0xFFE2E8E3)
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeBosquePrimary,
    onPrimary = Color.White,
    primaryContainer = VerdeSalviaContainer,
    onPrimaryContainer = OnVerdeSalvia,
    secondary = VerdeOlivaSecondary,
    onSecondary = Color.White,
    background = ArenaClaroBackground,
    surface = BlancoTarjetaSurface,
    surfaceVariant = VerdeSalviaContainer,
    onBackground = TextoPrincipal,
    onSurface = TextoPrincipal,
    onSurfaceVariant = TextoSecundario,
    outline = GrisBordeSuave
)

@Composable
fun MonitoreoSilosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Fijo en false para mantener la identidad visual
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}