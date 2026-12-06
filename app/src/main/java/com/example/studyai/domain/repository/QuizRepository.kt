package com.example.studyai.domain.repository

import com.example.studyai.domain.model.QuizRequest
import com.example.studyai.domain.model.QuizResult

interface QuizRepository {

    suspend fun generateQuiz(
        request: QuizRequest
    ): QuizResult
}
