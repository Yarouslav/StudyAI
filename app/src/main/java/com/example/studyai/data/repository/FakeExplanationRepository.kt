package com.example.studyai.data.repository

import com.example.studyai.domain.model.*
import com.example.studyai.domain.repository.ExplanationRepository

class FakeExplanationRepository(
    var result: ExplanationResult = ExplanationResult.Success(
        Explanation(
            answer = "Test AI explanation",
            model = "fake-model",
            responseTime = 0.1
        )
    )
) : ExplanationRepository {

    var callCount: Int = 0
        private set

    var lastRequest: ExplanationRequest? = null
        private set

    override suspend fun explain(
        request: ExplanationRequest
    ): ExplanationResult {

        callCount++
        lastRequest = request

        return result
    }
}
