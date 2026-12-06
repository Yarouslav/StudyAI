package com.example.studyai

import android.os.Bundle
import com.example.studyai.ui.theme.StudyAITheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyai.HistoryScreen
import com.example.studyai.data.HistoryEntity
import com.example.studyai.data.HistoryRepository
import com.example.studyai.data.StudyDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            StudyAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StudyAIScreen()
                }
            }
        }
    }
}

data class AIResponse(
    val answer: String,
    val model: String,
    val responseTime: Double
)

suspend fun getExplanation(
    question: String,
    difficulty: String = "intermediate"
): AIResponse = withContext(Dispatchers.IO) {

    val url = URL("http://10.0.2.2:8000/explain")
    val connection = url.openConnection() as HttpURLConnection

    try {

        connection.requestMethod = "POST"

        connection.setRequestProperty(
            "Content-Type", "application/json"
        )

        connection.setRequestProperty(
            "Accept", "application/json"
        )

        connection.connectTimeout = 10000
        connection.readTimeout = 60000
        connection.doOutput = true

        val json = JSONObject()

        json.put("question", question)
        json.put("difficulty", difficulty)

        connection.outputStream.use {
            it.write(
                json.toString().toByteArray(Charsets.UTF_8)
            )
        }

        val status = connection.responseCode

        if (status != 200) {

            val message = when (status) {
                422 -> "Некоректне запитання або рівень складності"
                502 -> "Помилка AI-сервісу"
                503 -> "AI-сервіс недоступний"
                else -> "Помилка сервера: $status"
            }

            throw Exception(message)
        }

        val response = connection.inputStream
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val result = JSONObject(response)

        if (
            result.isNull("answer") ||
            result.isNull("model") ||
            result.isNull("response_time")
        ) {
            throw JSONException("Incomplete AI response")
        }

        AIResponse(
            answer = result.getString("answer"),
            model = result.getString("model"),
            responseTime = result.getDouble("response_time")
        )

    } finally {
        connection.disconnect()
    }
}

@Composable
fun StudyAIScreen() {

    // Підключення локальної бази даних Room

    val context = LocalContext.current

    val repository = remember {
        HistoryRepository(
            StudyDatabase.getDatabase(context).historyDao()
        )
    }

    // Стан екрана історії

    var showHistory by rememberSaveable {
        mutableStateOf(false)
    }

    // Основні змінні застосунку

    var question by rememberSaveable {
        mutableStateOf("")
    }

    var answer by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf("")
    }

    var model by remember {
        mutableStateOf("")
    }

    var responseTime by remember {
        mutableStateOf(0.0)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var saveMessage by remember {
        mutableStateOf("")
    }

    var difficulty by rememberSaveable {
        mutableStateOf("intermediate")
    }

    var answerDifficulty by remember {
        mutableStateOf("")
    }

    val difficultyLevels = listOf(
        "beginner" to "Початковий",
        "intermediate" to "Середній",
        "advanced" to "Поглиблений"
    )

    val scope = rememberCoroutineScope()

    // Навігація до історії

    BackHandler(enabled = showHistory) {
        showHistory = false
    }

    if (showHistory) {

        HistoryScreen(
            repository = repository,
            onBack = {
                showHistory = false
            }
        )

        return
    }

    // Головний екран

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

        // Поле введення запитання

        OutlinedTextField(
            value = question,
            onValueChange = {
                question = it
            },
            label = {
                Text("Навчальне запитання")
            },
            placeholder = {
                Text("Наприклад, що таке Docker?")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Вибір рівня складності

        Text(
            text = "Рівень складності пояснення",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        difficultyLevels.forEach { (value, label) ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                RadioButton(
                    selected = difficulty == value,
                    onClick = {
                        difficulty = value
                    },
                    enabled = !isLoading
                )

                Text(text = label)
            }
        }

        Text(
            text = when (difficulty) {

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

        // Кнопка генерації відповіді

        Button(
            onClick = {

                error = ""
                answer = ""
                saveMessage = ""

                if (question.isBlank()) {

                    error = "Введіть запитання"

                } else if (question.length > 2000) {

                    error = "Максимум 2000 символів"

                } else {

                    val requestedDifficulty = difficulty
                    val requestedQuestion = question.trim()

                    isLoading = true

                    scope.launch {

                        try {

                            // Отримання відповіді від backend

                            val result = getExplanation(
                                requestedQuestion,
                                requestedDifficulty
                            )

                            // Перевірка коректності відповіді

                            if (
                                result.answer.isBlank() ||
                                result.model.isBlank() ||
                                !result.responseTime.isFinite() ||
                                result.responseTime < 0
                            ) {
                                throw JSONException(
                                    "Invalid AI response"
                                )
                            }

                            // Відображення відповіді

                            answer = result.answer
                            model = result.model
                            responseTime = result.responseTime
                            answerDifficulty = requestedDifficulty

                            // Збереження успішної відповіді в Room

                            try {

                                repository.insert(
                                    HistoryEntity(
                                        question = requestedQuestion,
                                        answer = result.answer,
                                        difficulty = requestedDifficulty,
                                        model = result.model,
                                        responseTime = result.responseTime,
                                        createdAt = System.currentTimeMillis(),
                                        status = "готово"
                                    )
                                )

                                saveMessage =
                                    "Відповідь збережено в історії"

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                error =
                                    "Не вдалося зберегти відповідь в історії"
                            }

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: SocketTimeoutException) {

                            error = "Перевищено час очікування"

                        } catch (e: IOException) {

                            error =
                                "Не вдалося підключитися до сервера"

                        } catch (e: JSONException) {

                            error = "Некоректна відповідь сервера"

                        } catch (e: Exception) {

                            error = e.message ?: "Виникла помилка"

                        } finally {

                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isLoading
        ) {
            Text("Отримати пояснення")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Нова кнопка історії запитів

        OutlinedButton(
            onClick = {
                showHistory = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !isLoading
        ) {
            Text("Історія запитів")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Індикатор завантаження

        if (isLoading) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(12.dp))

            Text("AI генерує відповідь...")
        }

        // Відображення помилок

        if (error.isNotEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {

                Text(
                    text = error,
                    modifier = Modifier.padding(16.dp),
                    color =
                        MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Повідомлення про збереження

        if (saveMessage.isNotEmpty()) {

            Text(
                text = saveMessage,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Відображення відповіді AI

        if (answer.isNotEmpty()) {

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
                        text = answer,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Рівень: " + when (answerDifficulty) {
                            "beginner" -> "Початковий"
                            "intermediate" -> "Середній"
                            "advanced" -> "Поглиблений"
                            else -> "Не визначено"
                        },
                        fontSize = 12.sp
                    )

                    Text(
                        text = "Модель: $model",
                        fontSize = 12.sp
                    )

                    Text(
                        text = "Час генерації: $responseTime с",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}