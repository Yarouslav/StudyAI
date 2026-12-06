package com.example.studyai.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.studyai.data.HistoryRepository
import com.example.studyai.data.StudyDatabase
import com.example.studyai.data.remote.ExplanationRemoteDataSource
import com.example.studyai.data.repository.RealExplanationRepository
import com.example.studyai.domain.repository.ExplanationRepository
import com.example.studyai.domain.usecase.ExplainUseCase
import com.example.studyai.presentation.StudyViewModel

class AppContainer(
    context: Context,
    repository: ExplanationRepository =
        RealExplanationRepository(
            ExplanationRemoteDataSource()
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

    val viewModelFactory = object : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (
                modelClass.isAssignableFrom(
                    StudyViewModel::class.java
                )
            ) {
                return StudyViewModel(
                    explainUseCase,
                    { entity -> historyRepository.insert(entity); Unit }
                ) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class"
            )
        }
    }
}

