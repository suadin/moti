package de.suadin.moti.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import de.suadin.moti.domain.balancedKcal
import de.suadin.moti.domain.cumulativeNetKcal
import de.suadin.moti.domain.formatKg
import de.suadin.moti.domain.formatVolume
import de.suadin.moti.domain.signedKcal
import de.suadin.moti.domain.sustainableKgVsTarget
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun VerlaufScreen(viewModel: MotiViewModel, modifier: Modifier = Modifier) {
    val entries by viewModel.entries.collectAsState()
    val latestWeight by viewModel.latestWeight.collectAsState()

    var showDialog by remember { mutableStateOf(false) }

    val now = remember { System.currentTimeMillis() }
    val net7 = remember(entries, now) {
        balancedKcal(entries.filter { it.timestamp >= now - TimeUnit.DAYS.toMillis(7) })
    }
    val net30 = remember(entries, now) {
        balancedKcal(entries.filter { it.timestamp >= now - TimeUnit.DAYS.toMillis(30) })
    }
    val cumulative = remember(entries, now) { cumulativeNetKcal(entries, days = 30, now = now) }
    val recent = remember(entries) { entries.take(20) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { StatsCard(net7 = net7, net30 = net30) }
        item { ChartCard(cumulative) }
        item {
            WeightCard(
                realKg = latestWeight?.kg,
                sustainableKg30 = sustainableKgVsTarget(net30, 30),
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

@Composable
private fun StatsCard(net7: Int, net30: Int) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Fortschritt", style = MaterialTheme.typography.labelLarge)
            StatRow("Letzte 7 Tage", net7, days = 7)
            HorizontalDivider()
            StatRow("Letzte 30 Tage", net30, days = 30)
        }
    }
}

@Composable
private fun StatRow(label: String, net: Int, days: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatKcal(net),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "nachhaltig ${formatKg(sustainableKgVsTarget(net, days))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChartCard(cumulative: List<Int>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Kalorien-Saldo, 30 Tage", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Kumuliert · Zufuhr − Verbrauch",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            ProgressChart(values = cumulative.map { it.toFloat() })
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("vor 30 Tagen", style = MaterialTheme.typography.labelSmall)
                Text("heute", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun WeightCard(realKg: Double?, sustainableKg30: Double, onAdd: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Gewicht", style = MaterialTheme.typography.titleMedium)
            Text("Nachhaltig (aus Kalorien): ${formatKg(sustainableKg30)}")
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
