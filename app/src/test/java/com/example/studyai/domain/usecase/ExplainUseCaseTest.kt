package com.example.studyai.domain.usecase

import com.example.studyai.data.repository.FakeExplanationRepository
import com.example.studyai.domain.model.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ExplainUseCaseTest {

    @Test
    fun validQuestionReturnsSuccess() = runTest {
        val repository = FakeExplanationRepository()
        val useCase = ExplainUseCase(repository)

        val result = useCase(
            "What is Docker?",
            "intermediate"
        )

        assertTrue(result is ExplanationResult.Success)
        assertEquals(1, repository.callCount)
    }

    @Test
    fun emptyQuestionReturnsError() = runTest {
        val repository = FakeExplanationRepository()
        val useCase = ExplainUseCase(repository)

        val result = useCase("", "intermediate")

        assertEquals(
            ExplanationResult.Failure(
                ExplanationError.EMPTY_QUESTION
            ),
            result
        )

        assertEquals(0, repository.callCount)
    }

    @Test
    fun blankQuestionReturnsError() = runTest {
        val repository = FakeExplanationRepository()
        val useCase = ExplainUseCase(repository)

        val result = useCase("   ", "beginner")

        assertEquals(
            ExplanationResult.Failure(
                ExplanationError.EMPTY_QUESTION
            ),
            result
        )

        assertEquals(0, repository.callCount)
    }

    @Test
    fun longQuestionReturnsError() = runTest {
        val repository = FakeExplanationRepository()
        val useCase = ExplainUseCase(repository)

        val result = useCase(
            "a".repeat(2001),
            "intermediate"
        )

        assertEquals(
            ExplanationResult.Failure(
                ExplanationError.QUESTION_TOO_LONG
            ),
            result
        )

        assertEquals(0, repository.callCount)
    }

    @Test
    fun invalidDifficultyReturnsError() = runTest {
        val repository = FakeExplanationRepository()
        val useCase = ExplainUseCase(repository)

        val result = useCase("Docker", "expert")

        assertEquals(
            ExplanationResult.Failure(
                ExplanationError.INVALID_DIFFICULTY
            ),
            result
        )

        assertEquals(0, repository.callCount)
    }

    @Test
    fun networkErrorIsHandled() = runTest {
        val repository = FakeExplanationRepository(
            ExplanationResult.Failure(
                ExplanationError.NETWORK
            )
        )

        val useCase = ExplainUseCase(repository)

        val result = useCase("Docker", "advanced")

        assertEquals(
            ExplanationResult.Failure(
                ExplanationError.NETWORK
            ),
            result
        )
    }

    @Test
    fun invalidResponseIsRejected() = runTest {
        val repository = FakeExplanationRepository(
            ExplanationResult.Success(
                Explanation(
                    answer = "",
                    model = "fake-model",
                    responseTime = 0.1
                )
            )
        )

        val useCase = ExplainUseCase(repository)

        val result = useCase("Docker", "intermediate")

        assertEquals(
            ExplanationResult.Failure(
                ExplanationError.INVALID_RESPONSE
            ),
            result
        )
    }

    @Test
    fun difficultyIsPassedToRepository() = runTest {
        val repository = FakeExplanationRepository()
        val useCase = ExplainUseCase(repository)

        useCase("What is TCP/IP?", "advanced")

        assertEquals(
            "advanced",
            repository.lastRequest?.difficulty
        )
    }

    @Test
    fun questionIsTrimmed() = runTest {
        val repository = FakeExplanationRepository()
        val useCase = ExplainUseCase(repository)

        useCase("  Docker  ", "beginner")

        assertEquals(
            "Docker",
            repository.lastRequest?.question
        )
    }

    @Test
    fun timeoutErrorIsHandled() = runTest {
        val repository = FakeExplanationRepository(
            ExplanationResult.Failure(
                ExplanationError.TIMEOUT
            )
        )

        val useCase = ExplainUseCase(repository)

        val result = useCase("Docker", "advanced")

        assertEquals(
            ExplanationResult.Failure(
                ExplanationError.TIMEOUT
            ),
            result
        )
    }
}
