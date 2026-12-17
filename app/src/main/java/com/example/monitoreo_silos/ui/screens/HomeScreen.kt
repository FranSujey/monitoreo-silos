package com.example.monitoreo_silos.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.monitoreo_silos.data.local.SiloEntity
import com.example.monitoreo_silos.ui.components.*
import com.example.monitoreo_silos.ui.theme.*
import com.example.monitoreo_silos.ui.viewmodel.SiloUiState
import com.example.monitoreo_silos.ui.viewmodel.SiloViewModel

@Composable
fun HomeScreen(
    viewModel: SiloViewModel,
    usuario: String,
    rol: String = "OPERARIO",
    temperaturaActual: String = "--°C",
    reportesJefatura: List<String> = emptyList(),
    onSiloClick: (SiloEntity) -> Unit,
    onRegistrarCargaRapida: (SiloEntity) -> Unit = {},
    onCameraClick: () -> Unit,
    onActualizarPerfil: (String, String, (Boolean, String) -> Unit) -> Unit = { _, _, _ -> }, // <-- NUEVO
    onCerrarSesion: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val esMantenimiento = rol == "MANTENIMIENTO"
    var mostrarModalIncidencia by remember { mutableStateOf(false) }
    var mostrarModalPerfil by remember { mutableStateOf(false) } // <-- NUEVO
    var incidenciaEnviada by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current // <-- NUEVO

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperiorCompacta(
                rol = rol,
                usuario = usuario,
                clima = temperaturaActual,
                onAbrirCamara = onCameraClick,
                onCerrarSesion = onCerrarSesion
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is SiloUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                is SiloUiState.Empty -> {
                    Text(
                        text = "No hay silos asignados en planta.",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is SiloUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is SiloUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sesión: $usuario ($rol)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = { mostrarModalPerfil = true },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = "Editar perfil",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // 1. Panel diferenciado según el rol en sesión
                        item {
                            if (esMantenimiento) {
                                PanelMantenimiento(
                                    onAbrirCamara = onCameraClick,
                                    onRegistrarMantencion = { mostrarModalIncidencia = true }
                                )
                            } else {
                                PanelAccionesOperario(
                                    primerSilo = state.silos.firstOrNull(),
                                    onRegistrarMovimiento = { silo -> onRegistrarCargaRapida(silo) },
                                    onReportarIncidencia = { mostrarModalIncidencia = true }
                                )
                            }
                        }

                        // 2. Directrices de Jefatura sincronizadas en vivo para Mantenimiento
                        if (esMantenimiento && reportesJefatura.isNotEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Reportes y Mejoras de Jefatura (${reportesJefatura.size})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        reportesJefatura.forEach { reporte ->
                                            Row(verticalAlignment = Alignment.Top) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .padding(top = 2.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = reporte,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Confirmación animada al enviar incidencia o mantención
                        if (incidenciaEnviada != null) {
                            item {
                                AnimatedVisibility(visible = true) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    ) {
                                        Text(
                                            text = if (esMantenimiento) {
                                                "✓ Mantención preventiva registrada: $incidenciaEnviada"
                                            } else {
                                                "✓ Incidencia registrada para Supervisión: $incidenciaEnviada"
                                            },
                                            modifier = Modifier.padding(10.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Resumen de Granjas y Silos con números centrados
                        item {
                            SummaryHeader(silos = state.silos)
                        }

                        // 5. Título de sección de Silos
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (esMantenimiento) "Estado Técnico de Silos" else "Silos Asignados",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (esMantenimiento) "Toca para inspeccionar" else "Toca para cargar/descargar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // 6. Lista completa de tarjetas de silos con desplazamiento libre
                        items(
                            items = state.silos,
                            key = { it.id }
                        ) { silo ->
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(animationSpec = tween(300)) + slideInVertically()
                            ) {
                                SiloCard(
                                    silo = silo,
                                    onSiloClick = { onSiloClick(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarModalIncidencia) {
        DialogoIncidenciaOperario(
            esMantenimiento = esMantenimiento,
            onDismiss = { mostrarModalIncidencia = false },
            onConfirm = { descripcion ->
                incidenciaEnviada = descripcion
                mostrarModalIncidencia = false
            }
        )
    }
    if (mostrarModalPerfil) {
        DialogoEditarPerfil(
            nombreActual = usuario,
            onDismiss = { mostrarModalPerfil = false },
            onConfirm = { nuevoNombre, nuevaClave ->
                onActualizarPerfil(nuevoNombre, nuevaClave) { ok, msg ->
                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                    if (ok) mostrarModalPerfil = false
                }
            }
        )
    }
}

@Composable
private fun PanelAccionesOperario(
    primerSilo: SiloEntity?,
    onRegistrarMovimiento: (SiloEntity) -> Unit,
    onReportarIncidencia: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = { primerSilo?.let { onRegistrarMovimiento(it) } },
            enabled = primerSilo != null,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp)
        ) {
            Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Carga / Descarga", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onReportarIncidencia,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp)
        ) {
            Icon(Icons.Default.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Incidencia", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PanelMantenimiento(
    onAbrirCamara: () -> Unit,
    onRegistrarMantencion: () -> Unit
) {
    var ticketsPendientes by remember {
        mutableStateOf(
            listOf(
                "SILO-S2:" to "Revisión sensor de nivel ultrasónico",
                "SILO-S3:" to "Lubricación de compuerta de descarga"
            )
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Órdenes Técnicas (${ticketsPendientes.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                FilledTonalButton(
                    onClick = onAbrirCamara,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = VerdeSalviaContainer,
                        contentColor = OnVerdeSalvia
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Evidencia",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (ticketsPendientes.isEmpty()) {
                Text(
                    text = "✓ Todas las incidencias de planta están resueltas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EstadoNormalColor,
                    fontWeight = FontWeight.Medium
                )
            } else {
                ticketsPendientes.forEach { ticket ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = ticket.first,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = ticket.second,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = { ticketsPendientes = ticketsPendientes - ticket },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.height(24.dp)
                        ) {
                            Text(
                                text = "Resolver",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onRegistrarMantencion,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Registrar Mantención Preventiva", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun DialogoIncidenciaOperario(
    esMantenimiento: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var detalle by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (esMantenimiento) "Registrar Mantención Preventiva" else "Reportar Incidencia en Planta",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = detalle,
                onValueChange = { detalle = it },
                label = {
                    Text(if (esMantenimiento) "Equipo intervenido y trabajo realizado" else "Describe novedad o falla")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        },
        confirmButton = {
            Button(onClick = { if (detalle.isNotBlank()) onConfirm(detalle.trim()) }) {
                Text(if (esMantenimiento) "Guardar Registro" else "Enviar Reporte")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun SummaryHeader(silos: List<SiloEntity>) {
    val totalGranjas = silos.map { it.granjaId }.distinct().size
    val totalSilos = silos.size
    val normales = silos.count { it.porcentajeLlenado > 30.0 }
    val advertencia = silos.count { it.porcentajeLlenado in 15.0..30.0 }
    val criticos = silos.count { it.porcentajeLlenado < 15.0 }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Granjas Activas",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$totalGranjas",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Silos Monitoreados",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$totalSilos",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BadgeEstado("Normal ($normales)", EstadoNormalColor, Modifier.weight(1f))
                BadgeEstado("Alerta ($advertencia)", EstadoAlertaColor, Modifier.weight(1f))
                BadgeEstado("Crítico ($criticos)", EstadoCriticoColor, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun BadgeEstado(
    texto: String,
    colorFondo: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colorFondo)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}
@Composable
private fun DialogoEditarPerfil(
    nombreActual: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var nombre by remember { mutableStateOf(nombreActual) }
    var nuevaClave by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modificar Perfil", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevaClave,
                    onValueChange = { nuevaClave = it },
                    label = { Text("Nueva contraseña (mín. 4 caracteres)") },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nombre, nuevaClave) },
                enabled = nombre.isNotBlank() && nuevaClave.length >= 4
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}