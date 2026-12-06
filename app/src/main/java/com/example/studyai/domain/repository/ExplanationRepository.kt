package com.example.studyai.domain.repository

import com.example.studyai.domain.model.ExplanationRequest
import com.example.studyai.domain.model.ExplanationResult

interface ExplanationRepository {

    suspend fun explain(
        request: ExplanationRequest
    ): ExplanationResult
}
