package com.example.studyai.presentation

import com.example.studyai.domain.model.*

data class QuizUiState(
    val topic: String = "",
    val difficulty: String = "intermediate",
    val isLoading: Boolean = false,
    val quiz: Quiz? = null,
    val error: QuizError? = null,
    val currentIndex: Int = 0,
    val selectedIndex: Int? = null,
    val answers: Map<Int, Int> = emptyMap(),
    val isChecked: Boolean = false,
    val score: QuizScore? = null
)
