package com.example.diarioviatges.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.diarioviatges.data.RouteEntry

@Composable
fun PostalScreen(
    route: RouteEntry,
    exportText: String,
    onBack: () -> Unit,
    onNewRoute: () -> Unit
) {
    val context = LocalContext.current
    val createDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                    writer.write(exportText)
                }
            }
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("La teva postal de viatge", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(route.date, style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
                    Text(route.destination, style = androidx.compose.material3.MaterialTheme.typography.headlineLarge)
                    Text("Ruta: ${route.routeName}", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text("Dificultat: ${route.difficulty.label}")
                    Text("Pressupost: ${"%.2f".format(route.estimatedBudget)} €")
                    Text("Viatge en solitari: ${if (route.isSolo) "Sí" else "No"}")
                    Text("Crònica", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text(route.notes.ifBlank { "Sense notes." })
                }
            }
            Button(onClick = { createDocument.launch("cronica_${route.routeName.replace(" ", "_")}.txt") }, modifier = Modifier.fillMaxWidth()) {
                Text("Exportar Crònica (.txt)")
            }
            OutlinedButton(onClick = {
                val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, route.routeName)
                    putExtra(android.content.Intent.EXTRA_TEXT, exportText)
                }
                context.startActivity(android.content.Intent.createChooser(sendIntent, "Compartir crònica"))
            }, modifier = Modifier.fillMaxWidth()) { Text("Compartir") }
            TextButton(onClick = onBack) { Text("Tornar") }
            Button(onClick = onNewRoute, modifier = Modifier.fillMaxWidth()) { Text("Crear una altra ruta") }
        }
    }
}
