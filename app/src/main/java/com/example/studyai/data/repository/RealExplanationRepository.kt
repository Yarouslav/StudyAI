package com.example.studyai.data.repository

import com.example.studyai.data.remote.ExplanationRemoteDataSource
import com.example.studyai.domain.model.ExplanationRequest
import com.example.studyai.domain.model.ExplanationResult
import com.example.studyai.domain.repository.ExplanationRepository

class RealExplanationRepository(
    private val remoteDataSource: ExplanationRemoteDataSource
) : ExplanationRepository {

    override suspend fun explain(
        request: ExplanationRequest
    ): ExplanationResult {
        return remoteDataSource.explain(request)
    }
}
