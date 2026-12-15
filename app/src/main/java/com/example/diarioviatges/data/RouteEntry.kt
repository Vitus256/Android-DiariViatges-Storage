package com.example.diarioviatges.data

enum class Difficulty(val label: String) {
    EASY("Fàcil"),
    MODERATE("Moderada"),
    HARD("Exigent")
}

/** Immutable data model: one saved travel route. */
data class RouteEntry(
    val id: Long = System.currentTimeMillis(),
    val routeName: String,
    val destination: String,
    val difficulty: Difficulty,
    val estimatedBudget: Double,
    val date: String,
    val isSolo: Boolean,
    val notes: String
)
