package com.example.monitoreo_silos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoreo_silos.data.local.SiloEntity
import com.example.monitoreo_silos.ui.theme.*

@Composable
fun BarraSuperiorCompacta(
    rol: String,
    usuario: String,
    clima: String,
    onAbrirCamara: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Izquierda: Nombre arriba y Rol debajo en una sola línea
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = usuario,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VerdeSalviaContainer
                ) {
                    Text(
                        text = rol.uppercase(),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        color = OnVerdeSalvia,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Derecha: Clima + Cámara + Salir en la misma línea y altura uniforme (36.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    modifier = Modifier.height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = VerdeSalviaContainer,
                    border = BorderStroke(1.dp, VerdeBosquePrimary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "☀ $clima",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnVerdeSalvia,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    onClick = onAbrirCamara,
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = VerdeBosquePrimary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Cámara",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    onClick = onCerrarSesion,
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFEBEE),
                    border = BorderStroke(1.dp, EstadoCriticoColor.copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar Sesión",
                            tint = EstadoCriticoColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResumenGlobalCard(silos: List<SiloEntity>) {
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
                        "Granjas Activas",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "$totalGranjas",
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
                        "Silos Monitoreados",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "$totalSilos",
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
                BadgeEstadoHelper("Normal ($normales)", EstadoNormalColor, Modifier.weight(1f))
                BadgeEstadoHelper("Alerta ($advertencia)", EstadoAlertaColor, Modifier.weight(1f))
                BadgeEstadoHelper("Crítico ($criticos)", EstadoCriticoColor, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun GraficoBarrasSilos(silos: List<SiloEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Nivel Promedio de Llenado",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (silos.isEmpty()) {
                Text(
                    "Sin datos para mostrar gráficos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                silos.take(5).forEach { silo ->
                    val progress = (silo.porcentajeLlenado / 100.0).toFloat().coerceIn(0f, 1f)
                    val color = when {
                        silo.porcentajeLlenado < 15.0 -> EstadoCriticoColor
                        silo.porcentajeLlenado <= 30.0 -> EstadoAlertaColor
                        else -> EstadoNormalColor
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Silo #${silo.id} (${silo.tipoAlimento})", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = "${silo.porcentajeLlenado.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = color,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EncabezadoSeccion(titulo: String, subtitulo: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!subtitulo.isNullOrBlank()) {
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TarjetaSucursal(granjaId: Int, silosGranja: List<SiloEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Granja / Sucursal #$granjaId",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            silosGranja.forEach { silo ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Silo #${silo.id} - ${silo.tipoAlimento}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${silo.porcentajeLlenado.toInt()}% (${silo.cantidadDisponible} Kg)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = when {
                            silo.porcentajeLlenado < 15.0 -> EstadoCriticoColor
                            silo.porcentajeLlenado <= 30.0 -> EstadoAlertaColor
                            else -> EstadoNormalColor
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DialogoNuevoSilo(
    onDismiss: () -> Unit,
    onConfirm: (SiloEntity) -> Unit
) {
    var tipoAlimento by remember { mutableStateOf("Alimento Balanceado A") }
    var capacidadMax by remember { mutableStateOf("5000") }
    var capacidadActual by remember { mutableStateOf("2500") }
    var granjaId by remember { mutableStateOf("101") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Silo", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tipoAlimento,
                    onValueChange = { tipoAlimento = it },
                    label = { Text("Tipo de Alimento") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capacidadMax,
                    onValueChange = { capacidadMax = it },
                    label = { Text("Capacidad Máxima (Kg)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capacidadActual,
                    onValueChange = { capacidadActual = it },
                    label = { Text("Capacidad Actual (Kg)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = granjaId,
                    onValueChange = { granjaId = it },
                    label = { Text("ID de Granja / Sucursal") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val max = capacidadMax.toDoubleOrNull() ?: 5000.0
                    val actual = capacidadActual.toDoubleOrNull() ?: 2500.0
                    val porcentaje = if (max > 0) (actual / max) * 100.0 else 50.0
                    val estadoStr = if (porcentaje < 15.0) "CRITICO" else if (porcentaje <= 30.0) "ADVERTENCIA" else "NORMAL"
                    val nuevo = SiloEntity(
                        id = 0,
                        granjaId = granjaId.toIntOrNull() ?: 101,
                        capacidadTotal = max,
                        cantidadDisponible = actual,
                        tipoAlimento = tipoAlimento,
                        porcentajeLlenado = porcentaje,
                        estado = estadoStr
                    )
                    onConfirm(nuevo)
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun DialogoNuevaObservacion(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var texto by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Emitir Directriz o Reporte", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Mensaje / Instrucción") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        },
        confirmButton = {
            Button(onClick = { if (texto.isNotBlank()) onConfirm(texto.trim()) }) {
                Text("Publicar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun BadgeEstadoHelper(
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