package com.example.monitoreo_silos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.monitoreo_silos.data.local.SiloEntity
import com.example.monitoreo_silos.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    silos: List<SiloEntity>,
    nombreUsuario: String = "Usuario",
    rolUsuario: String = "JEFATURA",
    temperaturaActual: String = "--°C",
    reportesJefatura: List<String> = emptyList(),
    onAgregarReporteJefatura: (String) -> Unit = {},
    onAbrirCamara: () -> Unit = {},
    onSiloClick: (SiloEntity) -> Unit = {},
    onAgregarSilo: (SiloEntity) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val esJefatura = rolUsuario == "JEFATURA"
    var mostrarModalCrear by remember { mutableStateOf(false) }
    var mostrarModalObservacion by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperiorCompacta(
                rol = rolUsuario,
                usuario = nombreUsuario,
                clima = temperaturaActual,
                onAbrirCamara = onAbrirCamara,
                onCerrarSesion = onCerrarSesion
            )
        },
        floatingActionButton = {
            if (esJefatura) {
                // Jefatura redacta Reportes y Mejoras (no crea silos)
                ExtendedFloatingActionButton(
                    onClick = { mostrarModalObservacion = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(14.dp),
                    icon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                    text = { Text("Reporte / Mejora", fontWeight = FontWeight.SemiBold) }
                )
            } else {
                // Supervisor crea nuevos silos
                ExtendedFloatingActionButton(
                    onClick = { mostrarModalCrear = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(14.dp),
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nuevo Silo", fontWeight = FontWeight.SemiBold) }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            ResumenGlobalCard(silos)

            GraficoBarrasSilos(silos)

            // Sección de Reportes y Mejoras (Jefatura redacta, Supervisor recibe actualización)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EncabezadoSeccion(
                    titulo = "Reportes y Mejoras",
                    subtitulo = if (esJefatura) {
                        "Documentos enviados a Supervisión y Mantenimiento"
                    } else {
                        "Directrices actualizadas por Jefatura"
                    }
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (reportesJefatura.isEmpty()) {
                        Text(
                            text = "Sin reportes o mejoras publicados aún.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        reportesJefatura.forEach { nota ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = nota,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            EncabezadoSeccion(
                titulo = "Sucursales y Granjas",
                subtitulo = if (esJefatura) "Auditoría consolidada por planta" else "Gestión operativa y edición de silos"
            )

            if (silos.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "Sin silos registrados.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val sucursales = silos.groupBy { it.granjaId }
                sucursales.forEach { (granjaId, silosGranja) ->
                    TarjetaSucursal(granjaId = granjaId, silosGranja = silosGranja)
                }
            }

            // Acceso rápido a edición de silos individuales para Supervisor
            if (!esJefatura && silos.isNotEmpty()) {
                EncabezadoSeccion(
                    titulo = "Control Directo de Silos",
                    subtitulo = "Selecciona un silo para editar o ajustar stock"
                )
                silos.forEach { silo ->
                    OutlinedCard(
                        onClick = { onSiloClick(silo) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Silo #${silo.id} · ${silo.tipoAlimento}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Editar (${silo.porcentajeLlenado.toInt()}%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(76.dp))
        }
    }

    if (mostrarModalCrear && !esJefatura) {
        DialogoNuevoSilo(
            onDismiss = { mostrarModalCrear = false },
            onConfirm = { nuevoSilo ->
                onAgregarSilo(nuevoSilo)
                mostrarModalCrear = false
            }
        )
    }

    if (mostrarModalObservacion && esJefatura) {
        DialogoNuevaObservacion(
            onDismiss = { mostrarModalObservacion = false },
            onConfirm = { nuevaNota ->
                onAgregarReporteJefatura(nuevaNota)
                mostrarModalObservacion = false
            }
        )
    }
}