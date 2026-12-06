package com.example.studyai.domain.model

data class ExplanationRequest(
    val question: String,
    val difficulty: String = "intermediate"
)

data class Explanation(
    val answer: String,
    val model: String,
    val responseTime: Double
)

enum class ExplanationError {
    EMPTY_QUESTION,
    QUESTION_TOO_LONG,
    INVALID_DIFFICULTY,
    NETWORK,
    TIMEOUT,
    INVALID_RESPONSE,
    INVALID_REQUEST,
    AI_ERROR,
    SERVICE_UNAVAILABLE,
    SERVER_ERROR,
    UNKNOWN
}

sealed interface ExplanationResult {

    data class Success(
        val explanation: Explanation
    ) : ExplanationResult

    data class Failure(
        val error: ExplanationError
    ) : ExplanationResult
}
