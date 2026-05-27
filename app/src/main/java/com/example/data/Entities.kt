package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val expression: String,
    val result: String,
    val mode: String, // "BASIC", "SCIENTIFIC", "EQUATION", "MATRIX"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_study_notes")
data class AiStudyNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String,
    val prompt: String,
    val response: String,
    val timestamp: Long = System.currentTimeMillis()
)
