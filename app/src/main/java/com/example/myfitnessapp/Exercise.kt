package com.example.myfitnessapp

import java.util.UUID

data class Exercise(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val muscleGroup: String,
    val sets: String,
    val reps: String,
    val durationMin: Int = 0, // Yeni özellik: Süre
    val calories: Int = 0,    // Yeni özellik: Kalori
    val date: Long = System.currentTimeMillis()
)