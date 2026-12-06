package com.example.studyai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import com.example.studyai.ui.theme.StudyAITheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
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
            it.write(json.toString().toByteArray(Charsets.UTF_8))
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

    var question by rememberSaveable { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var responseTime by remember { mutableStateOf(0.0) }
    var isLoading by remember { mutableStateOf(false) }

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
            value = question,
            onValueChange = { question = it },
            label = { Text("Навчальне запитання") },
            placeholder = {
                Text("Наприклад, що таке Docker?")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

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
                    onClick = { difficulty = value },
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

        Button(
            onClick = {

                error = ""
                answer = ""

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

                            val result = getExplanation(
                                requestedQuestion,
                                requestedDifficulty
                            )

                            answer = result.answer
                            model = result.model
                            responseTime = result.responseTime
                            answerDifficulty = requestedDifficulty

                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e

                        } catch (e: java.net.SocketTimeoutException) {
                            error = "Перевищено час очікування"

                        } catch (e: java.io.IOException) {
                            error = "Не вдалося підключитися до сервера"

                        } catch (e: org.json.JSONException) {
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

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(12.dp))

            Text("AI генерує відповідь...")
        }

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
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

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