package com.example.studyai.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyai.domain.model.*
import com.example.studyai.domain.usecase.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizViewModel(
    private val generateQuizUseCase: GenerateQuizUseCase,
    private val calculateScore: CalculateQuizScoreUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())

    val uiState = _uiState.asStateFlow()

    fun updateTopic(topic: String) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(topic = topic, error = null)
        }
    }

    fun updateDifficulty(difficulty: String) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(difficulty = difficulty)
        }
    }

    fun generateQuiz() {

        val state = _uiState.value

        if (state.isLoading) return

        _uiState.value = QuizUiState(
            topic = state.topic,
            difficulty = state.difficulty,
            isLoading = true
        )

        viewModelScope.launch {

            try {

                when (
                    val result = generateQuizUseCase(
                        state.topic,
                        state.difficulty
                    )
                ) {

                    is QuizResult.Success -> {
                        _uiState.update {
                            it.copy(quiz = result.quiz)
                        }
                    }

                    is QuizResult.Failure -> {
                        _uiState.update {
                            it.copy(error = result.error)
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = QuizError.UNKNOWN)
                }

            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun selectAnswer(index: Int) {

        val state = _uiState.value
        val quiz = state.quiz ?: return

        if (state.isChecked || state.score != null) return

        val question = quiz.questions[state.currentIndex]

        if (index !in question.options.indices) return

        _uiState.update {
            it.copy(selectedIndex = index)
        }
    }

    fun checkAnswer() {

        val state = _uiState.value

        if (state.quiz == null || state.isChecked ||
            state.score != null) return

        val selected = state.selectedIndex ?: return

        _uiState.update {
            it.copy(
                isChecked = true,
                answers = it.answers +
                    (it.currentIndex to selected)
            )
        }
    }

    fun nextQuestion() {

        val state = _uiState.value
        val quiz = state.quiz ?: return

        if (!state.isChecked || state.score != null) return

        if (state.currentIndex == quiz.questions.lastIndex) {

            _uiState.update {
                it.copy(
                    score = calculateScore(
                        quiz.questions,
                        state.answers
                    )
                )
            }

        } else {

            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedIndex = null,
                    isChecked = false
                )
            }
        }
    }

    fun resetQuiz() {

        val state = _uiState.value

        if (state.isLoading) return

        _uiState.value = QuizUiState(
            topic = state.topic,
            difficulty = state.difficulty
        )
    }
}
