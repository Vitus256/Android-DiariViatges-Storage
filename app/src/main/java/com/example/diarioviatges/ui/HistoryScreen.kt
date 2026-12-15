package com.example.diarioviatges.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.diarioviatges.data.RouteEntry

@Composable
fun HistoryScreen(
    routes: List<RouteEntry>,
    onBack: () -> Unit,
    onSelect: (RouteEntry) -> Unit
) {
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            Text("Històric de rutes", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            TextButton(onClick = onBack) { Text("Tornar al formulari") }
            if (routes.isEmpty()) {
                Text("Encara no hi ha cap ruta desada.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(routes.sortedByDescending { it.id }) { route ->
                        Card(Modifier.fillMaxWidth().clickable { onSelect(route) }) {
                            Column(Modifier.padding(16.dp)) {
                                Text(route.routeName, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                                Text("${route.destination} · ${route.date}")
                                Text("${route.difficulty.label} · ${"%.2f".format(route.estimatedBudget)} €")
                            }
                        }
                    }
                }
            }
        }
    }
}
