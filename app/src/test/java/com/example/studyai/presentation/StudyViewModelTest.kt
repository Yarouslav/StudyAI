package com.example.studyai.presentation

import com.example.studyai.data.HistoryEntity
import com.example.studyai.data.repository.FakeExplanationRepository
import com.example.studyai.domain.model.*
import com.example.studyai.domain.usecase.ExplainUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun retryAfterNetworkFailureReturnsSuccess() = runTest {

        val repository = FakeExplanationRepository(
            ExplanationResult.Failure(
                ExplanationError.NETWORK
            )
        )

        val saved = mutableListOf<HistoryEntity>()

        val viewModel = StudyViewModel(
            ExplainUseCase(repository),
            { entity -> saved.add(entity); Unit }
        )

        viewModel.updateQuestion("What is Docker?")
        viewModel.updateDifficulty("advanced")

        viewModel.generateExplanation()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canRetry)
        assertEquals(0, saved.size)

        repository.result = ExplanationResult.Success(
            Explanation(
                answer = "Docker explanation",
                model = "fake-model",
                responseTime = 0.1
            )
        )

        viewModel.retryLastRequest()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canRetry)
        assertNull(viewModel.uiState.value.error)
        assertNotNull(viewModel.uiState.value.explanation)
        assertTrue(viewModel.uiState.value.isSaved)

        assertEquals(2, repository.callCount)
        assertEquals(1, saved.size)

        assertEquals(
            "What is Docker?",
            repository.lastRequest?.question
        )

        assertEquals(
            "advanced",
            repository.lastRequest?.difficulty
        )
    }

    @Test
    fun emptyQuestionDoesNotAllowRetry() = runTest {

        val repository = FakeExplanationRepository()

        val viewModel = StudyViewModel(
            ExplainUseCase(repository),
            { _ -> Unit }
        )

        viewModel.generateExplanation()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canRetry)

        assertEquals(
            ExplanationError.EMPTY_QUESTION,
            viewModel.uiState.value.error
        )

        assertEquals(0, repository.callCount)
    }

    @Test
    fun repeatedNetworkFailureKeepsRetryAvailable() = runTest {

        val repository = FakeExplanationRepository(
            ExplanationResult.Failure(
                ExplanationError.NETWORK
            )
        )

        val saved = mutableListOf<HistoryEntity>()

        val viewModel = StudyViewModel(
            ExplainUseCase(repository),
            { entity -> saved.add(entity); Unit }
        )

        viewModel.updateQuestion("Docker")

        viewModel.generateExplanation()
        advanceUntilIdle()

        viewModel.retryLastRequest()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canRetry)
        assertEquals(2, repository.callCount)
        assertEquals(0, saved.size)
    }

    @Test
    fun retryPreservesOriginalRequest() = runTest {

        val repository = FakeExplanationRepository(
            ExplanationResult.Failure(
                ExplanationError.NETWORK
            )
        )

        val viewModel = StudyViewModel(
            ExplainUseCase(repository),
            { _ -> Unit }
        )

        viewModel.updateQuestion("Docker")
        viewModel.updateDifficulty("advanced")

        viewModel.generateExplanation()
        advanceUntilIdle()

        viewModel.updateQuestion("Kubernetes")
        viewModel.updateDifficulty("beginner")

        viewModel.retryLastRequest()
        advanceUntilIdle()

        assertEquals(
            "Docker",
            repository.lastRequest?.question
        )

        assertEquals(
            "advanced",
            repository.lastRequest?.difficulty
        )
    }
}
