package de.suadin.moti.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.widget.Toast
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import de.suadin.moti.data.Preset
import de.suadin.moti.domain.FLUID_GOAL_ML
import de.suadin.moti.domain.balancedKcal
import de.suadin.moti.domain.fluidBonusKcal
import de.suadin.moti.domain.fluidMl
import de.suadin.moti.domain.formatKg
import de.suadin.moti.domain.formatVolume
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.domain.sustainableKg
import de.suadin.moti.domain.DAILY_TARGET_KCAL
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HeuteScreen(viewModel: MotiViewModel, modifier: Modifier = Modifier) {
    val presets by viewModel.presets.collectAsState()
    val entries by viewModel.entries.collectAsState()

    val startOfDay = remember { startOfTodayMillis() }
    val todayEntries = remember(entries, startOfDay) {
        entries.filter { it.timestamp >= startOfDay }
    }
    val todayNet = remember(todayEntries) { balancedKcal(todayEntries) }
    val todayFluid = remember(todayEntries) { fluidMl(todayEntries) }
    val todayCounts = remember(todayEntries) { todayEntries.groupingBy { it.name }.eachCount() }

    val context = LocalContext.current
    val undo: (Preset) -> Unit = { preset ->
        viewModel.undoByName(preset.name)
        Toast.makeText(context, "${preset.name} zurückgenommen", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SummaryCard(netKcal = todayNet, fluidToday = todayFluid) }
        entries.firstOrNull()?.let { last ->
            item { UndoCard(entry = last, onUndo = { viewModel.deleteEntry(last.id) }) }
        }
        item { LongPressHint() }

        item { SectionLabel("Essen") }
        items(presets.filter { it.type == EntryType.ESSEN }.chunked(2)) { row ->
            PresetRow(row, todayCounts, viewModel::log, undo)
        }

        item { SectionLabel("Aktivität") }
        items(presets.filter { it.type == EntryType.AKTIVITAET }.chunked(2)) { row ->
            PresetRow(row, todayCounts, viewModel::log, undo)
        }

        item { SectionLabel("Flüssigkeit", hint = "Ziel ${formatVolume(FLUID_GOAL_ML)}") }
        items(presets.filter { it.type == EntryType.FLUID }.chunked(2)) { row ->
            PresetRow(row, todayCounts, viewModel::log, undo)
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SummaryCard(netKcal: Int, fluidToday: Int) {
    val bonus = fluidBonusKcal(fluidToday)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("Heute", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                text = formatKcal(netKcal),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "nachhaltig ${formatKg(sustainableKg(netKcal))}",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Flüssigkeit ${formatVolume(fluidToday)} · " +
                    if (bonus > 0) {
                        "Bonus $bonus kcal"
                    } else {
                        "Bonus ab ${formatVolume(FLUID_GOAL_ML)}"
                    },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = targetLine(netKcal),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun targetLine(net: Int): String {
    val remaining = DAILY_TARGET_KCAL - net
    return if (remaining >= 0) {
        "Tagesziel $DAILY_TARGET_KCAL kcal · noch $remaining kcal"
    } else {
        "Tagesziel $DAILY_TARGET_KCAL kcal · ${-remaining} kcal über Ziel"
    }
}

@Composable
private fun UndoCard(entry: LogEntry, onUndo: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Zuletzt: ${entry.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                )
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.GERMANY).format(entry.timestamp) +
                        " · Tipp daneben? Dann zurücknehmen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onUndo) { Text("Rückgängig") }
        }
    }
}

@Composable
private fun LongPressHint() {
    Text(
        text = "Feld lange drücken nimmt den letzten Eintrag zurück.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

@Composable
private fun PresetRow(
    row: List<Preset>,
    counts: Map<String, Int>,
    onLog: (Preset) -> Unit,
    onUndo: (Preset) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        row.forEach { preset ->
            PresetTile(
                preset = preset,
                count = counts[preset.name] ?: 0,
                onLog = onLog,
                onUndo = onUndo,
                modifier = Modifier.weight(1f),
            )
        }
        if (row.size == 1) {
            Spacer(Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PresetTile(
    preset: Preset,
    count: Int,
    onLog: (Preset) -> Unit,
    onUndo: (Preset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.height(92.dp)) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    onClick = { onLog(preset) },
                    onLongClick = { onUndo(preset) },
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(PresetIcons.drawable(preset)),
                contentDescription = null,
                modifier = Modifier.size(38.dp),
            )
            Spacer(Modifier.size(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = presetDetail(preset),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (count > 0) {
                Text(
                    text = "${count}×",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

private fun presetDetail(preset: Preset): String = when (preset.type) {
    EntryType.ESSEN -> "${preset.kcal} kcal"
    EntryType.AKTIVITAET -> "−${preset.kcal} kcal"
    EntryType.FLUID -> if (preset.kcal > 0) "+${preset.kcal} kcal" else "0 kcal"
}

@Composable
private fun SectionLabel(text: String, hint: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text, style = MaterialTheme.typography.titleSmall)
        if (hint != null) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatKcal(net: Int): String =
    if (net >= 0) "$net kcal" else "−${-net} kcal"
