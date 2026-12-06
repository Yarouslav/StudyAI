package com.example.studyai.data.repository

import com.example.studyai.data.remote.QuizRemoteDataSource
import com.example.studyai.domain.model.*
import com.example.studyai.domain.repository.QuizRepository

class RealQuizRepository(
    private val remoteDataSource: QuizRemoteDataSource
) : QuizRepository {

    override suspend fun generateQuiz(
        request: QuizRequest
    ): QuizResult {

        return remoteDataSource.generateQuiz(request)
    }
}
