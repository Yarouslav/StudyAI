package com.example.studyai.domain.usecase

import com.example.studyai.domain.model.*
import com.example.studyai.domain.repository.ExplanationRepository

class ExplainUseCase(
    private val repository: ExplanationRepository
) {

    suspend operator fun invoke(
        question: String,
        difficulty: String
    ): ExplanationResult {

        if (question.isBlank()) {
            return ExplanationResult.Failure(
                ExplanationError.EMPTY_QUESTION
            )
        }

        if (question.length > 2000) {
            return ExplanationResult.Failure(
                ExplanationError.QUESTION_TOO_LONG
            )
        }

        if (difficulty !in setOf(
                "beginner",
                "intermediate",
                "advanced"
            )
        ) {
            return ExplanationResult.Failure(
                ExplanationError.INVALID_DIFFICULTY
            )
        }

        val result = repository.explain(
            ExplanationRequest(
                question = question.trim(),
                difficulty = difficulty
            )
        )

        if (result is ExplanationResult.Success) {
            val explanation = result.explanation

            if (
                explanation.answer.isBlank() ||
                explanation.model.isBlank() ||
                !explanation.responseTime.isFinite() ||
                explanation.responseTime < 0
            ) {
                return ExplanationResult.Failure(
                    ExplanationError.INVALID_RESPONSE
                )
            }
        }

        return result
    }
}
