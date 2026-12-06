package com.example.studyai.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyai.data.HistoryEntity
import com.example.studyai.data.HistoryRepository
import com.example.studyai.domain.model.*
import com.example.studyai.domain.usecase.ExplainUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudyViewModel(
    private val explainUseCase: ExplainUseCase,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyUiState())

    val uiState = _uiState.asStateFlow()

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

        val currentState = _uiState.value

        if (currentState.isLoading) return

        val question = currentState.question
        val difficulty = currentState.difficulty

        _uiState.update {
            it.copy(
                isLoading = true,
                explanation = null,
                error = null,
                isSaved = false,
                saveError = false
            )
        }

        viewModelScope.launch {

            try {

                when (
                    val result = explainUseCase(
                        question,
                        difficulty
                    )
                ) {

                    is ExplanationResult.Success -> {

                        val explanation = result.explanation

                        _uiState.update {
                            it.copy(
                                explanation = explanation,
                                answerDifficulty = difficulty
                            )
                        }

                        try {

                            historyRepository.insert(
                                HistoryEntity(
                                    question = question.trim(),
                                    answer = explanation.answer,
                                    difficulty = difficulty,
                                    model = explanation.model,
                                    responseTime =
                                        explanation.responseTime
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

                        _uiState.update {
                            it.copy(error = result.error)
                        }
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        error = ExplanationError.UNKNOWN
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
