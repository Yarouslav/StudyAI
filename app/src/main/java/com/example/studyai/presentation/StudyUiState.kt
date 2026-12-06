package com.example.studyai.presentation

import com.example.studyai.domain.model.Explanation
import com.example.studyai.domain.model.ExplanationError

data class StudyUiState(
    val question: String = "",
    val difficulty: String = "intermediate",
    val explanation: Explanation? = null,
    val answerDifficulty: String = "",
    val isLoading: Boolean = false,
    val error: ExplanationError? = null,
    val isSaved: Boolean = false,
    val saveError: Boolean = false,
    val canRetry: Boolean = false
)
