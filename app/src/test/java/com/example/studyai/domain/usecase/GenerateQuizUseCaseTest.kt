package com.example.studyai.domain.usecase

import com.example.studyai.data.repository.FakeQuizRepository
import com.example.studyai.domain.model.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class GenerateQuizUseCaseTest {

    @Test
    fun validTopicGeneratesFiveQuestions() = runBlocking {
        val useCase = GenerateQuizUseCase(FakeQuizRepository())
        val result = useCase("Docker", "intermediate")

        assertTrue(result is QuizResult.Success)
        val quiz = (result as QuizResult.Success).quiz

        assertEquals(5, quiz.questions.size)
        assertEquals("Docker", quiz.topic)
        assertTrue(quiz.questions.all { it.options.size == 4 })
    }

    @Test
    fun emptyTopicIsRejected() = runBlocking {
        val repository = FakeQuizRepository()
        val result = GenerateQuizUseCase(repository)("", "beginner")

        assertEquals(
            QuizResult.Failure(QuizError.EMPTY_TOPIC),
            result
        )
        assertEquals(0, repository.callCount)
    }

    @Test
    fun whitespaceTopicIsRejected() = runBlocking {
        val result = GenerateQuizUseCase(FakeQuizRepository())(
            "   ", "intermediate"
        )

        assertEquals(
            QuizResult.Failure(QuizError.EMPTY_TOPIC),
            result
        )
    }

    @Test
    fun longTopicIsRejected() = runBlocking {
        val result = GenerateQuizUseCase(FakeQuizRepository())(
            "a".repeat(501), "beginner"
        )

        assertEquals(
            QuizResult.Failure(QuizError.TOPIC_TOO_LONG),
            result
        )
    }

    @Test
    fun invalidDifficultyIsRejected() = runBlocking {
        val result = GenerateQuizUseCase(FakeQuizRepository())(
            "Docker", "expert"
        )

        assertEquals(
            QuizResult.Failure(QuizError.INVALID_DIFFICULTY),
            result
        )
    }

    @Test
    fun topicIsTrimmed() = runBlocking {
        val repository = FakeQuizRepository()

        GenerateQuizUseCase(repository)(
            "  Docker  ", "advanced"
        )

        assertEquals("Docker", repository.lastRequest?.topic)
    }

    @Test
    fun allDifficultyLevelsAreAccepted() = runBlocking {
        val useCase = GenerateQuizUseCase(FakeQuizRepository())

        for (level in listOf("beginner", "intermediate", "advanced")) {
            val result = useCase("Python", level)

            assertTrue(result is QuizResult.Success)
            assertEquals(
                level,
                (result as QuizResult.Success).quiz.difficulty
            )
        }
    }

    @Test
    fun networkErrorIsHandled() = runBlocking {
        val useCase = GenerateQuizUseCase(
            FakeQuizRepository(QuizError.NETWORK)
        )

        assertEquals(
            QuizResult.Failure(QuizError.NETWORK),
            useCase("Docker", "intermediate")
        )
    }

    @Test
    fun aiErrorIsHandled() = runBlocking {
        val useCase = GenerateQuizUseCase(
            FakeQuizRepository(QuizError.AI_ERROR)
        )

        assertEquals(
            QuizResult.Failure(QuizError.AI_ERROR),
            useCase("Docker", "intermediate")
        )
    }

    @Test
    fun timeoutIsHandled() = runBlocking {
        val useCase = GenerateQuizUseCase(
            FakeQuizRepository(QuizError.TIMEOUT)
        )

        assertEquals(
            QuizResult.Failure(QuizError.TIMEOUT),
            useCase("Docker", "intermediate")
        )
    }
}
