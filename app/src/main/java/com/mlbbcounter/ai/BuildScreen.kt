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
fun BuildScreen(onBack: () -> Unit) = Scaffold { pad ->
    val context = LocalContext.current
    val data by produceState(emptyList<Hero>() to emptyList<Fighter>()) {
        value = withContext(Dispatchers.IO) { HeroStore.load(context) to loadFighters(context) }
    }
    val stats = remember {
        Data.read(context, "items.csv").lines()
            .associate { it.substringBefore("|") to it.substringAfter("|") }
    }
    val (heroes, fighters) = data
    var mine by remember { mutableStateOf<String?>(null) }
    var enemies by remember { mutableStateOf(Draft.review.summary().enemies) }
    var picking by remember { mutableStateOf("My hero") }

    Column(
        Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Items, emblem and spell", style = MaterialTheme.typography.headlineSmall)
        Text("Rule-based suggestions. Game data is unverified, so check it in your client.",
            style = MaterialTheme.typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("My hero", "Enemies").forEach {
                FilterChip(selected = picking == it, onClick = { picking = it }, label = { Text(it) })
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            heroes.forEach { h ->
                val on = if (picking == "My hero") mine == h.name else enemies.any { it.equals(h.name, true) }
                FilterChip(selected = on, label = { Text(h.name) }, onClick = {
                    if (picking == "My hero") mine = h.name
                    else if (on) enemies = enemies.filterNot { it.equals(h.name, true) }
                    else if (enemies.size < 5) enemies = enemies + h.name
                })
            }
        }
        val hero = heroes.find { it.name == mine }
        if (hero == null) Text("Choose your hero to see a build.")
        else {
            val role = Prefs(context).role?.title?.substringBefore(" ")
            val lanes = hero.lanes.split("/")
            val lane = if (role != null && role in lanes) role else lanes.first()
            val foes = fighters.filter { f -> enemies.any { it.equals(f.name, true) } }
            val b = loadout(hero.classes, hero.damage, lane, foes)
            Text("${hero.name}, $lane lane", style = MaterialTheme.typography.titleLarge)
            b.items.forEachIndexed { i, (name, why) ->
                Text("${i + 1}. $name\n$why. ${stats[name].orEmpty()}")
            }
            Text(b.note)
            Text("${b.emblem} emblem", style = MaterialTheme.typography.titleMedium)
            b.talents.forEach { Text("${it.first}: ${it.second}") }
            Text("Battle spell: ${b.spell}", style = MaterialTheme.typography.titleMedium)
            Text(b.spellWhy)
        }
    }
}
