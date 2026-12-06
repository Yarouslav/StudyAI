package com.example.studyai.domain.usecase

import com.example.studyai.domain.model.QuizQuestion
import com.example.studyai.domain.model.QuizScore

class CalculateQuizScoreUseCase {

    operator fun invoke(
        questions: List<QuizQuestion>,
        answers: Map<Int, Int>
    ): QuizScore {

        val correct = questions.indices.count { index ->

            val selected = answers[index]

            selected != null &&
                selected in questions[index].options.indices &&
                selected == questions[index].correctIndex
        }

        return QuizScore(
            correct = correct,
            total = questions.size
        )
    }
}
