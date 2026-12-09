package de.suadin.moti.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.Preset
import de.suadin.moti.domain.formatKg
import de.suadin.moti.domain.netKcal
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.domain.sustainableKg

@Composable
fun HeuteScreen(viewModel: MotiViewModel, modifier: Modifier = Modifier) {
    val presets by viewModel.presets.collectAsState()
    val entries by viewModel.entries.collectAsState()

    val startOfDay = remember { startOfTodayMillis() }
    val todayNet = remember(entries, startOfDay) {
        netKcal(entries.filter { it.timestamp >= startOfDay })
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SummaryCard(netKcalValue = todayNet) }

        item { SectionLabel("Essen") }
        items(presets.filter { it.type == EntryType.ESSEN }.chunked(2)) { row ->
            PresetRow(row, viewModel::log)
        }

        item { SectionLabel("Aktivität") }
        items(presets.filter { it.type == EntryType.AKTIVITAET }.chunked(2)) { row ->
            PresetRow(row, viewModel::log)
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SummaryCard(netKcalValue: Int) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("Heute", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (netKcalValue >= 0) "$netKcalValue kcal" else "−${-netKcalValue} kcal",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "nachhaltig ${formatKg(sustainableKg(netKcalValue))}",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun PresetRow(row: List<Preset>, onLog: (Preset) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        row.forEach { preset ->
            PresetTile(preset = preset, onLog = onLog, modifier = Modifier.weight(1f))
        }
        if (row.size == 1) {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun PresetTile(preset: Preset, onLog: (Preset) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.height(96.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onLog(preset) }
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = preset.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (preset.type == EntryType.ESSEN) {
                    "${preset.kcal} kcal"
                } else {
                    "−${preset.kcal} kcal"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = 8.dp),
    )
}
