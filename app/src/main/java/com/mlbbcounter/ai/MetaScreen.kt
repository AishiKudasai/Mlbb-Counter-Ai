package com.mlbbcounter.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun SourceNote(d: Dataset) {
    val age = d.age(LocalDate.now())
    Text("${d.source}\nRank: ${d.rank}. Window: ${d.window}. Updated: ${d.updated}. Patch: ${d.patch}. " +
        "Region and sample size: not shown.", style = MaterialTheme.typography.bodySmall)
    if (age == null || age > 3) Text("Warning: these statistics may be out of date.",
        color = MaterialTheme.colorScheme.error)
    Text("Partial data: ${d.rows.size} heroes only.", color = MaterialTheme.colorScheme.secondary)
}

@Composable
fun MetaScreen(onBack: () -> Unit) = Scaffold { pad ->
    val context = LocalContext.current
    var data by remember { mutableStateOf(StatsStore.load(context)) }
    var sort by remember { mutableStateOf("Win") }
    var input by remember { mutableStateOf(StatsStore.text(context)) }
    var message by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Patch and meta", style = MaterialTheme.typography.headlineSmall)
        Text("Official patch notes, buffs and nerfs are not tracked yet. No tier list is calculated.")
        data?.let { d ->
            SourceNote(d)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Win", "Pick", "Ban").forEach {
                    FilterChip(selected = sort == it, onClick = { sort = it }, label = { Text("$it rate") })
                }
            }
            d.rows.sortedByDescending { if (sort == "Win") it.win else if (sort == "Pick") it.pick else it.ban }
                .forEach { Text("${it.name}\nWin ${it.win}%   Pick ${it.pick}%   Ban ${it.ban}%") }
        } ?: Text("Saved statistics could not be read. Paste a valid dataset below.")
        Text("Replace the data", style = MaterialTheme.typography.titleMedium)
        Text("First line: window|rank|update time|patch|source. Then one hero per line: name,pick,win,ban.")
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth())
        Button(onClick = {
            if (StatsStore.save(context, input)) {
                data = StatsStore.load(context); message = "Saved"
            } else message = "Not saved. Check the header and every row."
        }) { Text("Save statistics") }
        Text(message)
    }
}
