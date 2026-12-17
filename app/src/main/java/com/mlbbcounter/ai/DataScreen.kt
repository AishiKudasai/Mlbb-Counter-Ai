package com.mlbbcounter.ai

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun DataScreen(onBack: () -> Unit) = Scaffold { pad ->
    val context = LocalContext.current
    var message by remember { mutableStateOf("") }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) message = runCatching {
            val text = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
            Data.import(context, text)
        }.getOrElse { "The file could not be opened." }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) message = runCatching {
            context.contentResolver.openOutputStream(uri, "wt")!!.bufferedWriter().use { it.write(Data.export(context)) }
            "Exported."
        }.getOrElse { "Export failed." }
    }

    Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Data updates", style = MaterialTheme.typography.headlineSmall)
        // Reading message makes these values refresh after an import or restore.
        key(message) { Text("Data version ${Data.version(context)}. Patch: ${Data.patch(context)}.") }
        Text("Export the data, edit it, raise the version number, then import it. No APK reinstall is needed.")
        Button(onClick = { pick.launch(arrayOf("*/*")) }) { Text("Import data file") }
        OutlinedButton(onClick = { save.launch("mlbb-data.json") }) { Text("Export current data") }
        OutlinedButton(onClick = { message = Data.restore(context) }) { Text("Restore previous data") }
        Text(message)
    }
}
