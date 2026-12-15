package com.example.diarioviatges.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.diarioviatges.data.RouteEntry
import com.example.diarioviatges.data.RouteStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TravelDiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = RouteStorage(application)
    private val _uiState = MutableStateFlow(TravelDiaryUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val saved = storage.readAll()
            _uiState.update { it.copy(routes = saved) }
        }
    }

    fun updateRouteName(value: String) = _uiState.update {
        it.copy(routeName = value, routeNameError = if (value.isBlank()) "El nom és obligatori" else null)
    }

    fun updateDestination(value: String) = _uiState.update {
        it.copy(destination = value, destinationError = if (value.isBlank()) "El destí és obligatori" else null)
    }

    fun updateDifficulty(value: com.example.diarioviatges.data.Difficulty) =
        _uiState.update { it.copy(difficulty = value) }

    fun updateBudget(value: String) = _uiState.update {
        val parsed = value.toDoubleOrNull()
        it.copy(
            budgetText = value,
            budgetError = if (value.isNotBlank() && (parsed == null || parsed < 0.0))
                "Introdueix un pressupost vàlid (0 o superior)" else null
        )
    }

    fun updateDate(value: String) = _uiState.update { it.copy(date = value) }
    fun updateSolo(value: Boolean) = _uiState.update { it.copy(isSolo = value) }
    fun updateNotes(value: String) = _uiState.update { it.copy(notes = value) }

    fun createRoute(): RouteEntry? {
        val current = _uiState.value
        val budget = current.budgetText.toDoubleOrNull()
        val nameError = if (current.routeName.isBlank()) "El nom és obligatori" else null
        val destinationError = if (current.destination.isBlank()) "El destí és obligatori" else null
        val budgetError = if (budget == null || budget < 0.0) "Introdueix un pressupost vàlid" else null

        _uiState.update {
            it.copy(
                routeNameError = nameError,
                destinationError = destinationError,
                budgetError = budgetError
            )
        }
        if (nameError != null || destinationError != null || budgetError != null || current.date.isBlank()) return null

        val route = RouteEntry(
            routeName = current.routeName.trim(),
            destination = current.destination.trim(),
            difficulty = current.difficulty,
            estimatedBudget = budget!!,
            date = current.date,
            isSolo = current.isSolo,
            notes = current.notes.trim()
        )

        _uiState.update { it.copy(selectedRoute = route) }
        viewModelScope.launch(Dispatchers.IO) {
            val updated = storage.readAll().filterNot { it.id == route.id } + route
            storage.writeAll(updated)
            _uiState.update { it.copy(routes = updated) }
        }
        return route
    }

    fun selectRoute(route: RouteEntry) {
        _uiState.update { it.copy(selectedRoute = route) }
    }

    fun clearForm() {
        _uiState.update {
            it.copy(
                routeName = "", destination = "", budgetText = "", date = "",
                isSolo = false, notes = "", routeNameError = null,
                destinationError = null, budgetError = null, selectedRoute = null
            )
        }
    }

    fun exportText(route: RouteEntry): String = buildString {
        appendLine("# ${route.routeName}")
        appendLine()
        appendLine("**Destinació:** ${route.destination}")
        appendLine("**Data:** ${route.date}")
        appendLine("**Dificultat:** ${route.difficulty.label}")
        appendLine("**Pressupost estimat:** ${"%.2f".format(Locale.getDefault(), route.estimatedBudget)} €")
        appendLine("**Viatge en solitari:** ${if (route.isSolo) "Sí" else "No"}")
        appendLine()
        appendLine("## Crònica")
        appendLine(route.notes.ifBlank { "Sense notes." })
    }
}
