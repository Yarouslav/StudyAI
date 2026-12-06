package com.example.studyai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyai.data.HistoryRepository
import com.example.studyai.di.AppContainer
import com.example.studyai.domain.model.ExplanationError
import com.example.studyai.presentation.StudyViewModel
import com.example.studyai.presentation.QuizViewModel
import com.example.studyai.presentation.QuizScreen
import com.example.studyai.ui.theme.StudyAITheme

class MainActivity : ComponentActivity() {

    private val container by lazy {
        AppContainer(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            StudyAITheme {

                val studyViewModel: StudyViewModel = viewModel(
                    factory = container.viewModelFactory
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showQuiz by rememberSaveable {
                        mutableStateOf(false)
                    }

                    val quizViewModel: QuizViewModel = viewModel(
                        factory = container.viewModelFactory
                    )

                    if (showQuiz) {

                        QuizScreen(
                            viewModel = quizViewModel,
                            onBack = { showQuiz = false }
                        )

                    } else {

                        StudyAIScreen(
                            viewModel = studyViewModel,
                            historyRepository = container.historyRepository,
                            onOpenQuiz = { showQuiz = true }
                        )
                    }
                }
            }
        }
    }
}

private fun difficultyLabel(value: String): String {
    return when (value) {
        "beginner" -> "Початковий"
        "intermediate" -> "Середній"
        "advanced" -> "Поглиблений"
        else -> "Не визначено"
    }
}

private fun errorMessage(error: ExplanationError): String {
    return when (error) {
        ExplanationError.EMPTY_QUESTION ->
            "Введіть запитання"

        ExplanationError.QUESTION_TOO_LONG ->
            "Максимум 2000 символів"

        ExplanationError.INVALID_DIFFICULTY ->
            "Некоректний рівень складності"

        ExplanationError.NETWORK ->
            "Не вдалося підключитися до сервера"

        ExplanationError.TIMEOUT ->
            "Перевищено час очікування"

        ExplanationError.INVALID_RESPONSE ->
            "Некоректна відповідь сервера"

        ExplanationError.INVALID_REQUEST ->
            "Некоректне запитання або рівень складності"

        ExplanationError.AI_ERROR ->
            "Помилка AI-сервісу"

        ExplanationError.SERVICE_UNAVAILABLE ->
            "AI-сервіс недоступний"

        ExplanationError.SERVER_ERROR ->
            "Помилка сервера"

        ExplanationError.UNKNOWN ->
            "Виникла невідома помилка"
    }
}

@Composable
fun StudyAIScreen(
    viewModel: StudyViewModel,
    historyRepository: HistoryRepository,
    onOpenQuiz: () -> Unit
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showHistory by rememberSaveable {
        mutableStateOf(false)
    }

    BackHandler(enabled = showHistory) {
        showHistory = false
    }

    if (showHistory) {
        HistoryScreen(
            repository = historyRepository,
            onBack = {
                showHistory = false
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "StudyAI",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Твій AI-помічник для навчання",
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = state.question,
            onValueChange = viewModel::updateQuestion,
            label = {
                Text("Навчальне запитання")
            },
            placeholder = {
                Text("Наприклад, що таке Docker?")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Рівень складності пояснення",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        listOf(
            "beginner",
            "intermediate",
            "advanced"
        ).forEach { difficulty ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                RadioButton(
                    selected = state.difficulty == difficulty,
                    onClick = {
                        viewModel.updateDifficulty(difficulty)
                    },
                    enabled = !state.isLoading
                )

                Text(difficultyLabel(difficulty))
            }
        }

        Text(
            text = when (state.difficulty) {
                "beginner" ->
                    "Прості слова та зрозумілі приклади."

                "intermediate" ->
                    "Термінологія з поясненнями та практичні приклади."

                else ->
                    "Детальне технічне пояснення."
            },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = viewModel::generateExplanation,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !state.isLoading
        ) {
            Text("Отримати пояснення")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                showHistory = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !state.isLoading
        ) {
            Text("Історія запитів")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onOpenQuiz,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !state.isLoading
        ) {
            Text("AI-тестування")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (state.isLoading) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(12.dp))

            Text("AI генерує відповідь...")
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
                    text = errorMessage(error),
                    modifier = Modifier.padding(16.dp),
                    color =
                        MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.canRetry && !state.isLoading) {

            OutlinedButton(
                onClick = viewModel::retryLastRequest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Повторити запит")
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.saveError) {

            Text(
                text = "Не вдалося зберегти відповідь в історії",
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.isSaved) {

            Text(
                text = "Відповідь збережено в історії",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        state.explanation?.let { explanation ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Відповідь AI",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = explanation.answer,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Рівень: " +
                            difficultyLabel(state.answerDifficulty),
                        fontSize = 12.sp
                    )

                    Text(
                        text = "Модель: ${explanation.model}",
                        fontSize = 12.sp
                    )

                    Text(
                        text = "Час генерації: ${explanation.responseTime} с",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}


