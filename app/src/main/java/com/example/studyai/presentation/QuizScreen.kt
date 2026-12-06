package com.example.studyai.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyai.domain.model.QuizError

private fun quizErrorMessage(error: QuizError): String {

    return when (error) {
        QuizError.EMPTY_TOPIC ->
            "Введіть навчальну тему"

        QuizError.TOPIC_TOO_LONG ->
            "Максимум 500 символів"

        QuizError.INVALID_DIFFICULTY ->
            "Некоректний рівень складності"

        QuizError.NETWORK ->
            "Не вдалося підключитися до сервера"

        QuizError.TIMEOUT ->
            "Перевищено час очікування"

        QuizError.INVALID_RESPONSE ->
            "Некоректна структура тесту"

        QuizError.INVALID_REQUEST ->
            "Некоректні вхідні дані"

        QuizError.AI_ERROR ->
            "AI не зміг згенерувати коректний тест"

        QuizError.SERVICE_UNAVAILABLE ->
            "AI-сервіс недоступний"

        QuizError.SERVER_ERROR ->
            "Помилка сервера"

        QuizError.UNKNOWN ->
            "Виникла невідома помилка"
    }
}

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onBack: () -> Unit
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler {
        onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text("Назад")
        }

        Text(
            text = "AI-тестування",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text("Перевір свої знання за допомогою AI")

        val quiz = state.quiz
        val score = state.score

        if (quiz == null) {

            OutlinedTextField(
                value = state.topic,
                onValueChange = viewModel::updateTopic,
                label = { Text("Навчальна тема") },
                placeholder = { Text("Наприклад, Docker") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading
            )

            Text(
                text = "Рівень складності",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            listOf(
                "beginner" to "Початковий",
                "intermediate" to "Середній",
                "advanced" to "Поглиблений"
            ).forEach { (value, label) ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = state.difficulty == value,
                        onClick = {
                            viewModel.updateDifficulty(value)
                        },
                        enabled = !state.isLoading
                    )

                    Text(label)
                }
            }

            Button(
                onClick = viewModel::generateQuiz,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Згенерувати тест")
            }

            if (state.isLoading) {
                CircularProgressIndicator()
                Text("AI генерує навчальний тест...")
            }

            state.error?.let { error ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {

                    Text(
                        text = quizErrorMessage(error),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

        } else if (score != null) {

            Text(
                text = "Тест завершено!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${score.percentage}%",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "Правильних відповідей: " +
                    "${score.correct} із ${score.total}"
            )

            LinearProgressIndicator(
                progress = {
                    score.percentage / 100f
                },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Аналіз відповідей",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            quiz.questions.forEachIndexed { index, question ->

                val selected = state.answers[index]
                val correct = selected == question.correctIndex

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            "${index + 1}. ${question.question}",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (correct)
                                "Правильно"
                            else
                                "Неправильно",

                            color = if (correct)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.error
                        )

                        Text(
                            "Твоя відповідь: " +
                                (selected?.let {
                                    question.options.getOrNull(it)
                                } ?: "Не вибрано")
                        )

                        Text(
                            "Правильна відповідь: " +
                                question.options[question.correctIndex]
                        )

                        Text(question.explanation)
                    }
                }
            }

            Text("Модель: ${quiz.model}")
            Text("Час генерації: ${quiz.responseTime} с")

            Button(
                onClick = viewModel::resetQuiz,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Новий тест")
            }

        } else {

            val question = quiz.questions[state.currentIndex]

            Text(
                text = "Тема: ${quiz.topic}",
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Запитання ${state.currentIndex + 1} " +
                    "із ${quiz.questions.size}",
                fontWeight = FontWeight.Bold
            )

            LinearProgressIndicator(
                progress = {
                    (state.currentIndex + 1).toFloat() /
                        quiz.questions.size
                },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = question.question,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            question.options.forEachIndexed { index, option ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = state.selectedIndex == index,
                        onClick = {
                            viewModel.selectAnswer(index)
                        },
                        enabled = !state.isChecked
                    )

                    Text(option)
                }
            }

            if (!state.isChecked) {

                Button(
                    onClick = viewModel::checkAnswer,
                    enabled = state.selectedIndex != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Перевірити відповідь")
                }

            } else {

                val correct =
                    state.selectedIndex == question.correctIndex

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (correct)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = if (correct)
                                "Правильна відповідь!"
                            else
                                "Неправильна відповідь",

                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Правильний варіант: " +
                                question.options[question.correctIndex]
                        )

                        Text(question.explanation)
                    }
                }

                Button(
                    onClick = viewModel::nextQuestion,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (state.currentIndex ==
                            quiz.questions.lastIndex
                        )
                            "Завершити тест"
                        else
                            "Наступне запитання"
                    )
                }
            }
        }
    }
}
