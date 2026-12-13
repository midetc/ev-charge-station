package ua.kpi.evcharge.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.kpi.evcharge.data.ChargingStation
import ua.kpi.evcharge.domain.StationStatus
import ua.kpi.evcharge.ui.EvViewModel
import ua.kpi.evcharge.ui.components.statusColor

private const val MIN_LAT = 50.36
private const val MAX_LAT = 50.52
private const val MIN_LON = 30.32
private const val MAX_LON = 30.66

@Composable
fun MapScreen(viewModel: EvViewModel, onOpen: (Long) -> Unit) {
    val stations by viewModel.stations.collectAsState()
    var picked by remember { mutableStateOf<Long?>(null) }
    val chosen = stations.firstOrNull { it.id == picked }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Мапа", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Схема Києва за координатами зі сховища. Нові точки з’являються після оновлення каталогу.",
            color = MaterialTheme.colorScheme.secondary
        )
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(420.dp)
                .pointerInput(stations) {
                    detectTapGestures { tap ->
                        val hit = nearest(stations, tap, size.width.toFloat(), size.height.toFloat())
                        if (hit != null) picked = hit.id
                    }
                }
        ) {
            drawRect(Color(0xFFE7F2EC))
            val river = Path().apply {
                moveTo(size.width * 0.58f, 0f)
                quadraticBezierTo(size.width * 0.46f, size.height * 0.45f, size.width * 0.62f, size.height)
            }
            drawPath(river, Color(0xFF8FB8D6), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 18f))
            stations.forEach { station ->
                val at = project(station, size.width, size.height)
                val color = statusColor(station.status)
                drawCircle(color.copy(alpha = 0.25f), radius = 28f, center = at)
                drawCircle(color, radius = 12f, center = at)
            }
        }
        if (chosen != null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(chosen.name, fontWeight = FontWeight.SemiBold)
                    Text(chosen.address)
                    Text("${StationStatus.label(chosen.status)} · до ${format(chosen.maxPowerKw)} кВт")
                    Button(onClick = { onOpen(chosen.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Відкрити станцію")
                    }
                }
            }
        }
    }
}

private fun project(station: ChargingStation, width: Float, height: Float): Offset {
    val x = ((station.longitude - MIN_LON) / (MAX_LON - MIN_LON)).toFloat().coerceIn(0.04f, 0.96f)
    val y = ((MAX_LAT - station.latitude) / (MAX_LAT - MIN_LAT)).toFloat().coerceIn(0.04f, 0.96f)
    return Offset(x * width, y * height)
}

private fun nearest(stations: List<ChargingStation>, tap: Offset, width: Float, height: Float): ChargingStation? {
    return stations
        .map { it to project(it, width, height) }
        .filter { (_, at) -> (at - tap).getDistance() < 48f }
        .minByOrNull { (_, at) -> (at - tap).getDistance() }
        ?.first
}
