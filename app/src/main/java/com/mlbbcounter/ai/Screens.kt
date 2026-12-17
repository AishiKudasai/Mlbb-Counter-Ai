package com.mlbbcounter.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun Dashboard(onOpen: (Feature) -> Unit) = Scaffold { pad ->
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        modifier = Modifier.fillMaxSize().padding(pad),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "MLBB Counter AI",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        brush = Brush.horizontalGradient(
                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                    ),
                    fontWeight = FontWeight.Black
                )
                Text("Current patch: unavailable. Game data has not been synced.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { onOpen(Feature.SCREEN_READER) }, Modifier.fillMaxWidth()) {
                    Text("Start screen reader")
                }
            }
        }
        items(Feature.entries.filter { it != Feature.SCREEN_READER }) { f ->
            OutlinedCard(
                onClick = { onOpen(f) },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(14.dp)) {
                    Text(f.title, style = MaterialTheme.typography.titleMedium)
                    Text(f.summary, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun PendingScreen(feature: Feature, onBack: () -> Unit) = Scaffold { pad ->
    Column(
        Modifier.fillMaxSize().padding(pad).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(feature.title, style = MaterialTheme.typography.headlineSmall)
        Text("Not built yet. This arrives in Stage ${feature.stage}.")
        OutlinedButton(onClick = onBack) { Text("Back to dashboard") }
    }
}
