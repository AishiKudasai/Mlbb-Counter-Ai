package com.mlbbcounter.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DraftScreen(onBack: () -> Unit) = Scaffold { pad ->
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var role by remember { mutableStateOf(prefs.role) }
    var pick by remember { mutableStateOf(prefs.pick) }
    var scan by remember { mutableStateOf(Draft.review.summary()) }
    var scanned by remember { mutableStateOf(Draft.review.isNotEmpty()) }
    var manual by rememberSaveable { mutableStateOf<Int?>(null) }
    val revealed = manual ?: if (scanned) scan.revealed else null

    Column(
        Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Your role", style = MaterialTheme.typography.titleLarge)
        Role.entries.forEach { r ->
            OutlinedCard(
                onClick = { role = r; prefs.role = r },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(if (role == r) 2.dp else 1.dp,
                    if (role == r) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("${r.icon}  ${r.title}" + if (role == r) "  ✓" else "")
                    Text(r.about, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Text("Your pick position", style = MaterialTheme.typography.titleLarge)
        Text("Choose it yourself. The app does not detect it yet.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PICKS.forEach {
                FilterChip(selected = pick == it, onClick = { pick = it; prefs.pick = it }, label = { Text(it) })
            }
        }
        Text("Draft tracker", style = MaterialTheme.typography.titleLarge)
        if (revealed == null) Text("No reviewed scan yet. Use Review scan in the floating panel, or set the count below.")
        else Text("Enemy revealed: $revealed/5\nEnemy hidden: ${5 - revealed}")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = manual == null, onClick = { manual = null }, label = { Text("From scan") })
            (0..5).forEach { n ->
                FilterChip(selected = manual == n, onClick = { manual = n }, label = { Text("$n") })
            }
        }
        if (scanned) {
            fun names(list: List<String>) = list.joinToString().ifEmpty { "none identified" }
            Text("Enemy heroes: ${names(scan.enemies)}\nUnidentified enemy portraits: ${scan.unidentified}\n" +
                "Allied heroes: ${names(scan.allies)}\nBanned: ${names(scan.bans)}")
        }
        OutlinedButton(onClick = { scan = Draft.review.summary(); scanned = Draft.review.isNotEmpty() }) {
            Text("Reload reviewed scan")
        }
    }
}
