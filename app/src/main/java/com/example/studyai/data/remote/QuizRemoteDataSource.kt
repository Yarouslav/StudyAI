package com.example.studyai.data.remote

import com.example.studyai.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

class QuizRemoteDataSource(
    private val baseUrl: String = "http://10.0.2.2:8000"
) {

    suspend fun generateQuiz(
        request: QuizRequest
    ): QuizResult = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {

            val http = URL("$baseUrl/quiz")
                .openConnection() as HttpURLConnection

            connection = http

            http.requestMethod = "POST"

            http.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            http.setRequestProperty(
                "Accept",
                "application/json"
            )

            http.connectTimeout = 10000
            http.readTimeout = 60000
            http.doOutput = true

            val body = JSONObject().apply {
                put("topic", request.topic)
                put("difficulty", request.difficulty)
            }

            http.outputStream.use {
                it.write(
                    body.toString().toByteArray(Charsets.UTF_8)
                )
            }

            val status = http.responseCode

            if (status != 200) {

                val error = when (status) {
                    422 -> QuizError.INVALID_REQUEST
                    502 -> QuizError.AI_ERROR
                    503 -> QuizError.SERVICE_UNAVAILABLE
                    else -> QuizError.SERVER_ERROR
                }

                return@withContext QuizResult.Failure(error)
            }

            val response = http.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            val json = JSONObject(response)

            val array = json.getJSONArray("questions")

            val questions = (0 until array.length()).map { index ->

                val item = array.getJSONObject(index)
                val optionsArray = item.getJSONArray("options")

                val options = (0 until optionsArray.length()).map {
                    optionsArray.get(it) as? String
                        ?: throw JSONException("Invalid option")
                }

                QuizQuestion(
                    question = item.get("question") as? String
                        ?: throw JSONException("Invalid question"),

                    options = options,

                    correctIndex = item.get("correct_index") as? Int
                        ?: throw JSONException("Invalid correct index"),

                    explanation = item.get("explanation") as? String
                        ?: throw JSONException("Invalid explanation")
                )
            }

            QuizResult.Success(
                Quiz(
                    topic = json.get("topic") as? String
                        ?: throw JSONException("Invalid topic"),

                    difficulty = json.get("difficulty") as? String
                        ?: throw JSONException("Invalid difficulty"),

                    questions = questions,

                    model = json.get("model") as? String
                        ?: throw JSONException("Invalid model"),

                    responseTime =
                        (json.get("response_time") as? Number)?.toDouble()
                            ?: throw JSONException("Invalid response time")
                )
            )

        } catch (e: CancellationException) {
            throw e

        } catch (e: SocketTimeoutException) {
            QuizResult.Failure(QuizError.TIMEOUT)

        } catch (e: IOException) {
            QuizResult.Failure(QuizError.NETWORK)

        } catch (e: JSONException) {
            QuizResult.Failure(QuizError.INVALID_RESPONSE)

        } catch (e: Exception) {
            QuizResult.Failure(QuizError.UNKNOWN)

        } finally {
            connection?.disconnect()
        }
    }
}
