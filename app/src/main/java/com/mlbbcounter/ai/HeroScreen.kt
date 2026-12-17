package com.mlbbcounter.ai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HeroScreen(onBack: () -> Unit) = Scaffold { pad ->
    val context = LocalContext.current
    val heroes by produceState(emptyList<Hero>()) {
        value = withContext(Dispatchers.IO) { HeroStore.load(context) }
    }
    var query by rememberSaveable { mutableStateOf("") }
    var lane by rememberSaveable { mutableStateOf<String?>(null) }
    val shown = filterHeroes(heroes, query, lane)

    Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp)) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Hero database", style = MaterialTheme.typography.headlineSmall)
        Text("Sample of ${heroes.size} heroes, not checked against the current patch.",
            style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
            label = { Text("Search heroes") }, singleLine = true)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LANES.forEach {
                FilterChip(selected = lane == it, onClick = { lane = if (lane == it) null else it }, label = { Text(it) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (heroes.isNotEmpty() && shown.isEmpty()) item { Text("No heroes match. Clear the search or lane.") }
            items(shown, key = { it.name }) { h ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(h.name, style = MaterialTheme.typography.titleMedium)
                        Text("${h.classes}. Usual lane: ${h.lanes}. ${h.damage} damage.")
                    }
                }
            }
        }
    }
}
