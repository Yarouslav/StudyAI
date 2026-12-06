package com.example.studyai.domain.model

data class QuizRequest(
    val topic: String,
    val difficulty: String
)

data class Quiz(
    val topic: String,
    val difficulty: String,
    val questions: List<QuizQuestion>,
    val model: String,
    val responseTime: Double
)

enum class QuizError {
    EMPTY_TOPIC,
    TOPIC_TOO_LONG,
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

sealed interface QuizResult {

    data class Success(
        val quiz: Quiz
    ) : QuizResult

    data class Failure(
        val error: QuizError
    ) : QuizResult
}

data class QuizScore(
    val correct: Int,
    val total: Int
) {
    val percentage: Int
        get() = if (total == 0) 0 else correct * 100 / total
}
