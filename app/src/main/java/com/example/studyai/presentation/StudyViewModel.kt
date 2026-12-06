package com.example.studyai.presentation


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyai.data.HistoryEntity

import com.example.studyai.domain.model.*
import com.example.studyai.domain.usecase.ExplainUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudyViewModel(
    private val explainUseCase: ExplainUseCase,
    private val saveHistory: suspend (HistoryEntity) -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyUiState())

    val uiState = _uiState.asStateFlow()

    private var lastFailedRequest: ExplanationRequest? = null

    private var lastAcceptedClickTime: Long? = null

    fun updateQuestion(question: String) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(question = question)
        }
    }

    fun updateDifficulty(difficulty: String) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(difficulty = difficulty)
        }
    }

    fun generateExplanation() {
        val state = _uiState.value

        if (state.isLoading) return

        val now = (System.nanoTime() / 1_000_000L)
        val previous = lastAcceptedClickTime

        if (previous != null && now - previous < 1000L) return

        lastAcceptedClickTime = now

        executeRequest(
            ExplanationRequest(
                question = state.question,
                difficulty = state.difficulty
            )
        )
    }

    fun retryLastRequest() {
        if (_uiState.value.isLoading) return

        val request = lastFailedRequest ?: return

        _uiState.update {
            it.copy(
                question = request.question,
                difficulty = request.difficulty
            )
        }

        executeRequest(request)
    }

    private fun isRetryable(error: ExplanationError): Boolean {
        return error in setOf(
            ExplanationError.NETWORK,
            ExplanationError.TIMEOUT,
            ExplanationError.AI_ERROR,
            ExplanationError.SERVICE_UNAVAILABLE,
            ExplanationError.SERVER_ERROR
        )
    }

    private fun executeRequest(request: ExplanationRequest) {

        val currentState = _uiState.value

        if (currentState.isLoading) return

        val loadingState = currentState.copy(
            isLoading = true,
            explanation = null,
            error = null,
            isSaved = false,
            saveError = false,
            canRetry = false
        )

        if (!_uiState.compareAndSet(currentState, loadingState)) return

        lastFailedRequest = null

        viewModelScope.launch {

            try {

                when (
                    val result = explainUseCase(
                        request.question,
                        request.difficulty
                    )
                ) {

                    is ExplanationResult.Success -> {

                        val explanation = result.explanation

                        lastFailedRequest = null

                        _uiState.update {
                            it.copy(
                                explanation = explanation,
                                answerDifficulty = request.difficulty,
                                canRetry = false
                            )
                        }

                        try {

                            saveHistory(
                                HistoryEntity(
                                    question = request.question.trim(),
                                    answer = explanation.answer,
                                    difficulty = request.difficulty,
                                    model = explanation.model,
                                    responseTime = explanation.responseTime
                                )
                            )

                            _uiState.update {
                                it.copy(isSaved = true)
                            }

                        } catch (e: CancellationException) {
                            throw e

                        } catch (e: Exception) {

                            _uiState.update {
                                it.copy(saveError = true)
                            }
                        }
                    }

                    is ExplanationResult.Failure -> {

                        val retryable = isRetryable(result.error)

                        lastFailedRequest =
                            if (retryable) request else null

                        _uiState.update {
                            it.copy(
                                error = result.error,
                                canRetry = retryable
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        error = ExplanationError.UNKNOWN,
                        canRetry = false
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }
}




