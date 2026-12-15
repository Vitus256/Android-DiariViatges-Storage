package com.example.diarioviatges.ui

import com.example.diarioviatges.data.Difficulty
import com.example.diarioviatges.data.RouteEntry

data class TravelDiaryUiState(
    val routeName: String = "",
    val destination: String = "",
    val difficulty: Difficulty = Difficulty.EASY,
    val budgetText: String = "",
    val date: String = "",
    val isSolo: Boolean = false,
    val notes: String = "",
    val routeNameError: String? = null,
    val destinationError: String? = null,
    val budgetError: String? = null,
    val routes: List<RouteEntry> = emptyList(),
    val selectedRoute: RouteEntry? = null
) {
    val isFormValid: Boolean
        get() = routeName.isNotBlank() &&
            destination.isNotBlank() &&
            budgetText.toDoubleOrNull()?.let { it >= 0.0 } == true &&
            date.isNotBlank()
}
