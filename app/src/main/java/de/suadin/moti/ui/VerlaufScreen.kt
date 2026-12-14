package de.suadin.moti.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.content.res.Configuration
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import de.suadin.moti.data.RealWeight
import de.suadin.moti.domain.balancedKcal
import de.suadin.moti.domain.calculatedWeightSeries
import de.suadin.moti.domain.dailyKgTrend
import de.suadin.moti.domain.formatKg
import de.suadin.moti.domain.formatVolume
import de.suadin.moti.domain.signedKcal
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.domain.sustainableKgVsTarget
import de.suadin.moti.domain.DAY_MILLIS
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun VerlaufScreen(viewModel: MotiViewModel, modifier: Modifier = Modifier) {
    val entries by viewModel.entries.collectAsState()
    val weights by viewModel.weights.collectAsState()
    val latestWeight by viewModel.latestWeight.collectAsState()

    var showDialog by remember { mutableStateOf(false) }

    val now = remember { System.currentTimeMillis() }
    val net7 = remember(entries, now) {
        balancedKcal(entries.filter { it.timestamp >= now - TimeUnit.DAYS.toMillis(7) })
    }
    val net30 = remember(entries, now) {
        balancedKcal(entries.filter { it.timestamp >= now - TimeUnit.DAYS.toMillis(30) })
    }
    val kg7 = remember(net7) { sustainableKgVsTarget(net7, 7) }
    val kg30 = remember(net30) { sustainableKgVsTarget(net30, 30) }
    val measured7 = remember(weights, now) { measuredChange(weights, now, 7) }
    val measured30 = remember(weights, now) { measuredChange(weights, now, 30) }
    val recent = remember(entries) { entries.take(20) }

    // Gewichts-Graph: Start beim ersten Messwert, Prognose nach 7/28 Tagen.
    val startKg = remember(weights) { weights.firstOrNull()?.kg ?: 98.0 }
    val currentKg = remember(weights) { weights.lastOrNull()?.kg ?: startKg }
    val startTime = remember(weights, now) { weights.firstOrNull()?.timestamp ?: now }
    val startDay = remember(startTime) { startOfTodayMillis(startTime) }
    val trend7 = remember(entries, now) { dailyKgTrend(entries, now, 7) }
    val trend28 = remember(entries, now) { dailyKgTrend(entries, now, 28) }
    val stableGoalKg = 83.0
    val ultimateGoalKg = 78.0
    val noGoKg = 100.0
    val yMinKg = 75.0
    val measuredSamples = remember(weights, startDay) {
        weights.map {
            WeightSample(
                day = ((startOfTodayMillis(it.timestamp) - startDay).toFloat() / DAY_MILLIS),
                kg = it.kg.toFloat(),
                dateMillis = it.timestamp,
                measured = true,
            )
        }
    }
    val calculatedSamples = remember(entries, weights, now) {
        calculatedWeightSeries(entries, startKg, startTime, now).map {
            WeightSample(
                day = it.day,
                kg = it.kg.toFloat(),
                dateMillis = startDay + it.dayIndex * DAY_MILLIS,
                measured = it.day == 0f,
            )
        }
    }
    val todayDay = calculatedSamples.lastOrNull()?.day ?: 0f
    // Prognose beginnt dort, wo die weiße Tageslinie heute endet.
    val chartKg = calculatedSamples.lastOrNull()?.kg?.toDouble() ?: currentKg
    val forecast7 = chartKg + trend7 * 7
    val forecast28 = chartKg + trend28 * 28

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Box(modifier = modifier.fillMaxSize().padding(16.dp)) {
            WeightChart(
                startKg = startKg.toFloat(),
                measured = measuredSamples,
                calculated = calculatedSamples,
                todayDay = todayDay,
                currentKg = chartKg.toFloat(),
                trend7 = trend7.toFloat(),
                trend28 = trend28.toFloat(),
                noGoKg = noGoKg.toFloat(),
                stableGoalKg = stableGoalKg.toFloat(),
                ultimateGoalKg = ultimateGoalKg.toFloat(),
                yMin = yMinKg.toFloat(),
                modifier = Modifier.fillMaxSize(),
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { StatsCard(kg7 = kg7, net7 = net7, kg30 = kg30, net30 = net30) }
            item {
                PrognoseCard(
                    forecast7 = forecast7,
                    forecast28 = forecast28,
                    stableGoalKg = stableGoalKg,
                    ultimateGoalKg = ultimateGoalKg,
                )
            }
            item {
                WeightChartCard(
                    startKg = startKg.toFloat(),
                    measured = measuredSamples,
                    calculated = calculatedSamples,
                    todayDay = todayDay,
                    currentKg = chartKg.toFloat(),
                    trend7 = trend7.toFloat(),
                    trend28 = trend28.toFloat(),
                    noGoKg = noGoKg.toFloat(),
                    stableGoalKg = stableGoalKg.toFloat(),
                    ultimateGoalKg = ultimateGoalKg.toFloat(),
                    yMin = yMinKg.toFloat(),
                )
            }
            item { ComparisonCard(measured7, kg7, measured30, kg30) }
            item {
                WeightCard(
                    realKg = latestWeight?.kg,
                    onAdd = { showDialog = true },
                )
            }
            item { SectionLabel("Letzte Einträge") }
            if (recent.isEmpty()) {
                item { EmptyHint() }
            } else {
                items(recent, key = { it.id }) { entry ->
                    EntryRow(entry, onDelete = { viewModel.deleteEntry(entry.id) })
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (showDialog) {
        WeightDialog(
            onDismiss = { showDialog = false },
            onConfirm = { kg ->
                viewModel.addWeight(kg)
                showDialog = false
            },
        )
    }
}

private fun measuredChange(weights: List<RealWeight>, now: Long, days: Int): Double? {
    if (weights.isEmpty()) return null
    val windowStart = now - TimeUnit.DAYS.toMillis(days.toLong())
    val first = weights.firstOrNull { it.timestamp >= windowStart } ?: weights.first()
    val last = weights.last()
    return if (first.id == last.id) null else last.kg - first.kg
}

@Composable
private fun StatsCard(kg7: Double, net7: Int, kg30: Double, net30: Int) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Fortschritt", style = MaterialTheme.typography.labelLarge)
            StatRow("Letzte 7 Tage", kg7, net7)
            HorizontalDivider()
            StatRow("Letzte 30 Tage", kg30, net30)
        }
    }
}

@Composable
private fun StatRow(label: String, kg: Double, net: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatKg(kg),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = kgColor(kg),
            )
            Text(
                text = formatKcal(net),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun kgColor(kg: Double): Color = when {
    kg > 0.0001 -> MaterialTheme.colorScheme.error
    kg < -0.0001 -> Color(0xFF2E7D32)
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun PrognoseCard(
    forecast7: Double,
    forecast28: Double,
    stableGoalKg: Double,
    ultimateGoalKg: Double,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Ziele & Prognose", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Stabiles Ziel: ${formatRealKg(stableGoalKg)}  ·  Ultimatives Ziel: ${formatRealKg(ultimateGoalKg)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Prognose in 7 Tagen: ${formatRealKg(forecast7)} (7-Tage-Trend) · in 28 Tagen: ${formatRealKg(forecast28)} (28-Tage-Trend)",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "No-Go-Grenze: ${formatRealKg(100.0)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeightChartCard(
    startKg: Float,
    measured: List<WeightSample>,
    calculated: List<WeightSample>,
    todayDay: Float,
    currentKg: Float,
    trend7: Float,
    trend28: Float,
    noGoKg: Float,
    stableGoalKg: Float,
    ultimateGoalKg: Float,
    yMin: Float,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Gewicht & Prognose", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "weiß = gemessen · rot = No-Go · grün = Ziel\nlila = Prognose: 7 T solide, 28 T gestrichelt\nFinger auf den Graphen zeigt Datum und kg",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            WeightChart(
                startKg = startKg,
                measured = measured,
                calculated = calculated,
                todayDay = todayDay,
                currentKg = currentKg,
                trend7 = trend7,
                trend28 = trend28,
                noGoKg = noGoKg,
                stableGoalKg = stableGoalKg,
                ultimateGoalKg = ultimateGoalKg,
                yMin = yMin,
                modifier = Modifier.fillMaxWidth().height(240.dp),
            )
        }
    }
}

@Composable
private fun ComparisonCard(
    measured7: Double?,
    kg7: Double,
    measured30: Double?,
    kg30: Double,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Gewicht: gemessen vs. errechnet", style = MaterialTheme.typography.titleMedium)
            CompareRow("Letzte 7 Tage", measured7, kg7)
            HorizontalDivider()
            CompareRow("Letzte 30 Tage", measured30, kg30)
        }
    }
}

@Composable
private fun CompareRow(label: String, measured: Double?, calculated: Double) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        if (measured != null) {
            val diff = measured - calculated
            Text(
                text = "gemessen ${formatKg(measured)} · errechnet ${formatKg(calculated)} · Δ ${formatKg(diff)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = "errechnet ${formatKg(calculated)} · gemessen: noch keine Daten",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeightCard(realKg: Double?, onAdd: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Gewicht", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (realKg != null) {
                    "Real gewogen: ${formatRealKg(realKg)}"
                } else {
                    "Real gewogen: noch nicht eingetragen"
                },
            )
            Button(onClick = onAdd) { Text("Gewicht eintragen") }
        }
    }
}

@Composable
private fun EntryRow(entry: LogEntry, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(PresetIcons.drawable(entry)),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
            )
            Spacer(Modifier.size(10.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = buildString {
                        append(SimpleDateFormat("dd.MM. HH:mm", Locale.GERMANY).format(entry.timestamp))
                        if (entry.volumeMl > 0) append(" · ${formatVolume(entry.volumeMl)}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (entry.kcal > 0) {
                val kcal = signedKcal(entry.type, entry.kcal)
                Text(
                    text = if (kcal >= 0) "+$kcal" else "−${-kcal}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Löschen")
            }
        }
    }
}

@Composable
private fun EmptyHint() {
    Text(
        text = "Noch keine Einträge. Tippe auf der Startseite oder im Widget.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun WeightDialog(onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var text by remember { mutableStateOf("") }
    val value = text.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gewicht eintragen") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Kilogramm") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { value?.let(onConfirm) },
                enabled = value != null && value > 0.0,
            ) { Text("Speichern") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        },
    )
}

private fun formatKcal(net: Int): String =
    if (net >= 0) "+$net kcal" else "−${-net} kcal"

private fun formatRealKg(kg: Double): String =
    String.format(Locale.GERMANY, "%.1f kg", kg)
