package com.mlbbcounter.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BanScreen(onBack: () -> Unit) = Scaffold { pad ->
    val context = LocalContext.current
    val all by produceState(emptyList<Fighter>()) { value = withContext(Dispatchers.IO) { loadFighters(context) } }
    val prefs = remember { Prefs(context) }
    val scan = remember { Draft.review.summary() }
    var mode by remember { mutableStateOf("Role") }
    var role by remember { mutableStateOf(prefs.role) }
    var allies by remember { mutableStateOf(scan.allies) }
    var banned by remember { mutableStateOf(scan.bans) }
    var marking by remember { mutableStateOf("Allies") }
    fun List<String>.has(n: String) = any { it.equals(n, ignoreCase = true) }

    Column(
        Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Ban assistant", style = MaterialTheme.typography.headlineSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Meta", "Role", "Team").forEach {
                FilterChip(selected = mode == it, onClick = { mode = it }, label = { Text("$it bans") })
            }
        }
        if (mode == "Meta") {
            val data = remember { StatsStore.load(context) }
            if (data == null) Text("Meta bans are unavailable. Check the data on the Patch and meta screen.")
            else {
                SourceNote(data)
                Text("Highest ban rates among these heroes. Tap a hero who is already banned or picked.")
                val taken = banned + allies + scan.enemies
                data.rows.filter { banned.has(it.name) || !taken.has(it.name) }
                    .sortedByDescending { it.ban }.take(5 + banned.size).forEach { s ->
                        FilterChip(selected = banned.has(s.name), onClick = {
                            banned = if (banned.has(s.name)) banned.filterNot { it.equals(s.name, true) } else banned + s.name
                        }, label = { Text("${s.name}: ban ${s.ban}%, win ${s.win}%, pick ${s.pick}%") })
                    }
            }
            return@Column
        }
        if (mode == "Role") FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Role.entries.forEach {
                FilterChip(selected = role == it, onClick = { role = it; prefs.role = it }, label = { Text(it.title) })
            }
        }
        Text("Mark heroes that are already allied or banned.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Allies", "Banned").forEach {
                FilterChip(selected = marking == it, onClick = { marking = it }, label = { Text("Marking: $it") })
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            all.forEach { h ->
                val list = if (marking == "Allies") allies else banned
                FilterChip(selected = list.has(h.name), label = { Text(h.name) }, onClick = {
                    val next = if (list.has(h.name)) list.filterNot { it.equals(h.name, true) } else list + h.name
                    if (marking == "Allies") allies = next.take(5) else banned = next
                })
            }
        }
        val lane = role?.title?.substringBefore(" ")
        val targets = if (mode == "Team") all.filter { allies.has(it.name) }
        else all.filter { lane != null && lane in it.lanes.split("/") }
        if (targets.isEmpty()) Text(if (mode == "Team") "Mark at least one ally." else "Choose your role.")
        else {
            val picks = bans(all, targets, allies + banned + scan.enemies)
            if (picks.isEmpty()) Text("No clear threats among the sample heroes.")
            picks.forEach { b ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${b.hero.name}: threat ${b.score}/100", style = MaterialTheme.typography.titleMedium)
                        Text("Lane: ${b.hero.lanes}. Basis: matchup theory, not statistics.")
                        Text("Tier, win, pick and ban rate: unavailable.")
                        Text("Threatens: ${b.threatened.joinToString()}")
                        b.reasons.take(4).forEach { Text("• $it") }
                    }
                }
            }
        }
    }
}
