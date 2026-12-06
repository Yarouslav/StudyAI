package com.example.studyai.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.studyai.data.HistoryRepository
import com.example.studyai.data.StudyDatabase
import com.example.studyai.data.remote.*
import com.example.studyai.data.repository.*
import com.example.studyai.domain.repository.*
import com.example.studyai.domain.usecase.*
import com.example.studyai.presentation.*

class AppContainer(
    context: Context,

    repository: ExplanationRepository =
        RealExplanationRepository(
            ExplanationRemoteDataSource()
        ),

    quizRepository: QuizRepository =
        RealQuizRepository(
            QuizRemoteDataSource()
        )
) {

    val historyRepository = HistoryRepository(
        StudyDatabase.getDatabase(
            context.applicationContext
        ).historyDao()
    )

    private val explainUseCase = ExplainUseCase(
        repository
    )

    private val generateQuizUseCase = GenerateQuizUseCase(
        quizRepository
    )

    private val calculateQuizScoreUseCase =
        CalculateQuizScoreUseCase()

    val viewModelFactory = object : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (modelClass == StudyViewModel::class.java) {

                return StudyViewModel(
                    explainUseCase,
                    { entity ->
                        historyRepository.insert(entity)
                        Unit
                    }
                ) as T
            }

            if (modelClass == QuizViewModel::class.java) {

                return QuizViewModel(
                    generateQuizUseCase,
                    calculateQuizScoreUseCase
                ) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class"
            )
        }
    }
}
