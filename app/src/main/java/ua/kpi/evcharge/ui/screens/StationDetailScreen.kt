package ua.kpi.evcharge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.kpi.evcharge.domain.ChargeMath
import ua.kpi.evcharge.domain.StationStatus
import ua.kpi.evcharge.ui.EvViewModel
import ua.kpi.evcharge.ui.components.PowerChart

@Composable
fun StationDetailScreen(stationId: Long, viewModel: EvViewModel, onBack: () -> Unit) {
    val station by viewModel.stationFlow(stationId).collectAsState(initial = null)
    val active by viewModel.active.collectAsState()
    val history by viewModel.powerHistory.collectAsState()
    val current = station ?: return

    var startSoc by remember { mutableStateOf("20") }
    var targetSoc by remember { mutableStateOf("80") }
    var battery by remember { mutableStateOf("60") }
    val mine = active?.takeIf { it.stationId == stationId }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(current.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(current.address)
        Text("${current.connector} · до ${format(current.maxPowerKw)} кВт · ${format(current.pricePerKwh)} грн/кВт·год")
        Text("Статус: ${StationStatus.label(current.status)}")

        if (mine != null) {
            val soc = ChargeMath.soc(mine)
            val amps = ChargeMath.currentAmps(mine.avgPowerKw, current.connector)
            val minutes = ((System.currentTimeMillis() - mine.startedAt) / 60000).toInt()
            Text("${soc.toInt()}%", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            LinearProgressIndicator(
                progress = { (soc / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Ціль ${mine.targetSoc}% · залишилось близько ${ChargeMath.etaMinutes(mine, current)} хв")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Metric("Потужність", "${format(mine.avgPowerKw)} кВт")
                Metric("Струм", "${format(amps)} А")
                Metric("Напруга", "${ChargeMath.voltage(current.connector).toInt()} В")
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Metric("Енергія", "${format(mine.energyKwh)} кВт·год")
                Metric("Вартість", "${format(mine.costUah)} грн")
                Metric("Час", "$minutes хв")
            }
            Text("Потужність сесії, кВт")
            PowerChart(history)
            Button(onClick = viewModel::stopCharge, modifier = Modifier.fillMaxWidth()) {
                Text("Зупинити")
            }
        } else {
            Text("Параметри сесії", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(startSoc, { startSoc = it }, label = { Text("Початковий SOC, %") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(targetSoc, { targetSoc = it }, label = { Text("Цільовий SOC, %") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(battery, { battery = it }, label = { Text("Ємність батареї, кВт·год") }, modifier = Modifier.fillMaxWidth())
            val canStart = current.status == StationStatus.FREE && active == null
            Button(
                onClick = {
                    viewModel.startCharge(
                        current,
                        startSoc.toIntOrNull() ?: -1,
                        targetSoc.toIntOrNull() ?: -1,
                        battery.replace(',', '.').toDoubleOrNull() ?: 0.0
                    )
                },
                enabled = canStart,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Почати зарядку") }
            if (!canStart) {
                val why = when {
                    active != null -> "Спочатку завершіть іншу сесію"
                    current.status == StationStatus.BUSY -> "Усі порти зайняті"
                    current.status == StationStatus.FAULT -> "Станція несправна"
                    else -> "Станція зараз недоступна"
                }
                Text(why, color = MaterialTheme.colorScheme.error)
            }
        }

        if (mine == null && current.status != StationStatus.CHARGING) {
            OutlinedButton(
                onClick = {
                    viewModel.deleteStation(current)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Видалити станцію") }
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}

@Composable
private fun Metric(title: String, value: String) {
    Column {
        Text(title, style = MaterialTheme.typography.labelMedium)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
