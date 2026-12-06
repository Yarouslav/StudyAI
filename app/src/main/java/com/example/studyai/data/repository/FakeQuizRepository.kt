package com.example.studyai.data.repository

import com.example.studyai.domain.model.*
import com.example.studyai.domain.repository.QuizRepository

class FakeQuizRepository(
    private val failure: QuizError? = null
) : QuizRepository {

    var callCount = 0
        private set

    var lastRequest: QuizRequest? = null
        private set

    override suspend fun generateQuiz(
        request: QuizRequest
    ): QuizResult {

        callCount++
        lastRequest = request

        failure?.let {
            return QuizResult.Failure(it)
        }

        val questions = (1..5).map { number ->

            QuizQuestion(
                question = "Test question $number: ${request.topic}",
                options = listOf(
                    "Option A",
                    "Option B",
                    "Option C",
                    "Option D"
                ),
                correctIndex = (number - 1) % 4,
                explanation = "Test explanation $number"
            )
        }

        return QuizResult.Success(
            Quiz(
                topic = request.topic,
                difficulty = request.difficulty,
                questions = questions,
                model = "fake-model",
                responseTime = 0.1
            )
        )
    }
}
