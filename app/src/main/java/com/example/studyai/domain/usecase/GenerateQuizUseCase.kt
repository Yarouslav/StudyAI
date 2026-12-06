package com.example.studyai.domain.usecase

import com.example.studyai.domain.model.*
import com.example.studyai.domain.repository.QuizRepository

class GenerateQuizUseCase(
    private val repository: QuizRepository
) {

    suspend operator fun invoke(
        topic: String,
        difficulty: String
    ): QuizResult {

        val cleanTopic = topic.trim()

        if (cleanTopic.isBlank()) {
            return QuizResult.Failure(
                QuizError.EMPTY_TOPIC
            )
        }

        if (cleanTopic.length > 500) {
            return QuizResult.Failure(
                QuizError.TOPIC_TOO_LONG
            )
        }

        if (difficulty !in setOf(
                "beginner",
                "intermediate",
                "advanced"
            )
        ) {
            return QuizResult.Failure(
                QuizError.INVALID_DIFFICULTY
            )
        }

        val result = repository.generateQuiz(
            QuizRequest(cleanTopic, difficulty)
        )

        if (result is QuizResult.Success) {

            val quiz = result.quiz

            val valid = quiz.topic == cleanTopic &&
                quiz.difficulty == difficulty &&
                quiz.questions.size == 5 &&
                quiz.model.isNotBlank() &&
                quiz.responseTime.isFinite() &&
                quiz.responseTime >= 0 &&
                quiz.questions.map {
                    it.question.trim().lowercase()
                }.distinct().size == 5 &&
                quiz.questions.all { question ->

                    question.question.isNotBlank() &&
                    question.explanation.isNotBlank() &&
                    question.options.size == 4 &&
                    question.options.all {
                        it.isNotBlank()
                    } &&
                    question.options.map {
                        it.trim().lowercase()
                    }.distinct().size == 4 &&
                    question.correctIndex in 0..3
                }

            if (!valid) {
                return QuizResult.Failure(
                    QuizError.INVALID_RESPONSE
                )
            }
        }

        return result
    }
}
