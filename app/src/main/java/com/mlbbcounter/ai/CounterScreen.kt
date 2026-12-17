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
fun CounterScreen(onBack: () -> Unit) = Scaffold { pad ->
    val context = LocalContext.current
    val all by produceState(emptyList<Fighter>()) {
        value = withContext(Dispatchers.IO) { loadFighters(context) }
    }
    val prefs = remember { Prefs(context) }
    var role by remember { mutableStateOf(prefs.role) }
    val scan = remember { Draft.review.summary() }
    var enemies by remember { mutableStateOf(scan.enemies) }

    Column(
        Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Counter picks", style = MaterialTheme.typography.headlineSmall)
        Text("Theory from unverified trait ratings. No win rates, patch or proficiency data. No pick guarantees a win.",
            style = MaterialTheme.typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Role.entries.forEach {
                FilterChip(selected = role == it, onClick = { role = it; prefs.role = it }, label = { Text(it.title) })
            }
        }
        Text("Enemies: choose one for a single-hero counter, or up to five for a team counter.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            all.forEach { h ->
                val on = enemies.any { it.equals(h.name, ignoreCase = true) }
                FilterChip(selected = on, label = { Text(h.name) }, onClick = {
                    if (on) enemies = enemies.filterNot { it.equals(h.name, ignoreCase = true) }
                    else if (enemies.size < 5) enemies = enemies + h.name
                })
            }
        }
        val lane = role?.title?.substringBefore(" ")
        if (lane == null) Text("Choose your role to see picks.")
        else if (enemies.isEmpty()) Text("Choose at least one enemy.")
        else {
            if (enemies.size < 5) Text("${5 - enemies.size} enemies unknown. Favour flexible picks.")
            val picks = recommend(all, enemies, scan.allies, scan.bans, lane)
            if (picks.isEmpty()) Text("No available sample heroes for this role and these enemies.")
            picks.forEach { p ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${p.hero.name}: ${p.score}/100", style = MaterialTheme.typography.titleMedium)
                        Text("Matchup ${p.matchup} + team fit ${p.team}. Lane: ${p.hero.lanes}.")
                        Text("Favoured against: ${p.countered.joinToString().ifEmpty { "none clearly" }}")
                        p.reasons.forEach { Text("+ $it") }
                        p.risks.forEach { Text("− $it") }
                    }
                }
            }
        }
    }
}

fun loadFighters(context: android.content.Context): List<Fighter> {
    val traits = parseTraits(Data.read(context, "traits.csv"))
    return HeroStore.load(context).mapNotNull { h -> traits[h.name]?.let { Fighter(h.name, h.lanes, h.damage, it) } }
}
