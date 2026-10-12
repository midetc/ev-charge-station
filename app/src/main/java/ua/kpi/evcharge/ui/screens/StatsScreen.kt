package ua.kpi.evcharge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.kpi.evcharge.domain.SessionState
import ua.kpi.evcharge.ui.EvViewModel

@Composable
fun StatsScreen(viewModel: EvViewModel) {
    val sessions by viewModel.sessions.collectAsState()
    val stations by viewModel.stations.collectAsState()
    val finished = sessions.filter { it.state != SessionState.ACTIVE }
    val energy = finished.sumOf { it.energyKwh }
    val cost = finished.sumOf { it.costUah }
    val byStation = finished.groupBy { it.stationId }
    val maxEnergy = byStation.values.maxOfOrNull { list -> list.sumOf { it.energyKwh } } ?: 1.0

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Сесій", finished.size.toString(), Modifier.weight(1f))
            StatCard("кВт·год", format(energy), Modifier.weight(1f))
            StatCard("грн", format(cost), Modifier.weight(1f))
        }
        Text("Енергія за станціями", fontWeight = FontWeight.SemiBold)
        if (finished.isEmpty()) {
            Text("Після першої завершеної сесії тут з’явиться розподіл.")
        }
        stations.forEach { station ->
            val value = byStation[station.id]?.sumOf { it.energyKwh } ?: 0.0
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${station.name} · ${format(value)} кВт·год")
                LinearProgressIndicator(
                    progress = { (value / maxEnergy).toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text(value, fontWeight = FontWeight.Bold)
        }
    }
}
