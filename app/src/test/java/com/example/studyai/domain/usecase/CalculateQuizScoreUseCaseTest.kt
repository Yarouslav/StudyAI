package com.example.studyai.domain.usecase

import com.example.studyai.domain.model.QuizQuestion
import org.junit.Assert.*
import org.junit.Test

class CalculateQuizScoreUseCaseTest {

    private val calculate = CalculateQuizScoreUseCase()

    private val questions = (1..5).map {
        QuizQuestion(
            question = "Question $it",
            options = listOf("A", "B", "C", "D"),
            correctIndex = 0,
            explanation = "Explanation $it"
        )
    }

    @Test
    fun allCorrectAnswersGive100Percent() {
        val answers = (0..4).associateWith { 0 }
        val score = calculate(questions, answers)

        assertEquals(5, score.correct)
        assertEquals(100, score.percentage)
    }

    @Test
    fun allWrongAnswersGiveZeroPercent() {
        val answers = (0..4).associateWith { 1 }
        val score = calculate(questions, answers)

        assertEquals(0, score.correct)
        assertEquals(0, score.percentage)
    }

    @Test
    fun threeCorrectAnswersGive60Percent() {
        val answers = mapOf(
            0 to 0,
            1 to 0,
            2 to 0,
            3 to 1,
            4 to 1
        )

        val score = calculate(questions, answers)

        assertEquals(3, score.correct)
        assertEquals(5, score.total)
        assertEquals(60, score.percentage)
    }

    @Test
    fun unansweredQuestionsAreNotCorrect() {
        val score = calculate(
            questions,
            mapOf(0 to 0)
        )

        assertEquals(1, score.correct)
        assertEquals(20, score.percentage)
    }

    @Test
    fun invalidAnswerIndexIsNotCorrect() {
        val score = calculate(
            questions,
            mapOf(0 to 99)
        )

        assertEquals(0, score.correct)
    }

    @Test
    fun emptyQuizDoesNotCauseDivisionByZero() {
        val score = calculate(
            emptyList(),
            emptyMap()
        )

        assertEquals(0, score.total)
        assertEquals(0, score.percentage)
    }
}
