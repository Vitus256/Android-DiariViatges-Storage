package com.example.diarioviatges.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.diarioviatges.data.Difficulty
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.material3.ExperimentalMaterial3Api
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    state: TravelDiaryUiState,
    viewModel: TravelDiaryViewModel,
    onCreate: () -> Unit,
    onHistory: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.updateDate(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis)))
                    }
                    showDatePicker = false
                }) { Text("Acceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel·lar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Diari de viatges", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            Text("Registra una nova ruta")
            OutlinedTextField(
                value = state.routeName, onValueChange = viewModel::updateRouteName,
                label = { Text("Nom de la ruta *") }, modifier = Modifier.fillMaxWidth(),
                isError = state.routeNameError != null, supportingText = { state.routeNameError?.let { Text(it) } },
                singleLine = true
            )
            OutlinedTextField(
                value = state.destination, onValueChange = viewModel::updateDestination,
                label = { Text("Destí *") }, modifier = Modifier.fillMaxWidth(),
                isError = state.destinationError != null, supportingText = { state.destinationError?.let { Text(it) } },
                singleLine = true
            )
            Text("Nivell de dificultat")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Difficulty.entries.forEach { difficulty ->
                    FilterChip(
                        selected = state.difficulty == difficulty,
                        onClick = { viewModel.updateDifficulty(difficulty) },
                        label = { Text(difficulty.label) }
                    )
                }
            }
            OutlinedTextField(
                value = state.budgetText, onValueChange = viewModel::updateBudget,
                label = { Text("Pressupost estimat (€) *") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = state.budgetError != null,
                supportingText = { state.budgetError?.let { Text(it) } },
                singleLine = true
            )
            Button(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.date.isBlank()) "Seleccionar data *" else "Data: ${state.date}") }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Ruta feta en solitari", modifier = Modifier.weight(1f))
                Switch(checked = state.isSolo, onCheckedChange = viewModel::updateSolo)
            }
            OutlinedTextField(
                value = state.notes, onValueChange = viewModel::updateNotes,
                label = { Text("Notes de l'experiència") }, modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )
            Button(onClick = onCreate, enabled = state.isFormValid, modifier = Modifier.fillMaxWidth()) {
                Text("Generar Postal / Crònica")
            }
            TextButton(onClick = onHistory, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Consultar històric de rutes")
            }
            if (state.date.isBlank()) Text("Selecciona una data per continuar.", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
        }
    }
}
