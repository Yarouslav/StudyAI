package com.example.studyai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val question: String,
    val answer: String,
    val difficulty: String,
    val model: String,
    val responseTime: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "готово"
)