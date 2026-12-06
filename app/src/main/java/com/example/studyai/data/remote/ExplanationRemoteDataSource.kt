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

class ExplanationRemoteDataSource(
    private val baseUrl: String = "http://10.0.2.2:8000"
) {

    suspend fun explain(
        request: ExplanationRequest
    ): ExplanationResult = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {
            val http = URL("$baseUrl/explain")
                .openConnection() as HttpURLConnection

            connection = http

            http.requestMethod = "POST"
            http.setRequestProperty(
                "Content-Type", "application/json"
            )
            http.setRequestProperty(
                "Accept", "application/json"
            )

            http.connectTimeout = 10000
            http.readTimeout = 60000
            http.doOutput = true

            val json = JSONObject().apply {
                put("question", request.question)
                put("difficulty", request.difficulty)
            }

            http.outputStream.use {
                it.write(
                    json.toString().toByteArray(Charsets.UTF_8)
                )
            }

            val status = http.responseCode

            if (status != 200) {
                val error = when (status) {
                    422 -> ExplanationError.INVALID_REQUEST
                    502 -> ExplanationError.AI_ERROR
                    503 -> ExplanationError.SERVICE_UNAVAILABLE
                    else -> ExplanationError.SERVER_ERROR
                }

                return@withContext ExplanationResult.Failure(error)
            }

            val response = http.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            val result = JSONObject(response)

            if (
                result.isNull("answer") ||
                result.isNull("model") ||
                result.isNull("response_time")
            ) {
                return@withContext ExplanationResult.Failure(
                    ExplanationError.INVALID_RESPONSE
                )
            }

            ExplanationResult.Success(
                Explanation(
                    answer = result.getString("answer"),
                    model = result.getString("model"),
                    responseTime = result.getDouble("response_time")
                )
            )

        } catch (e: CancellationException) {
            throw e

        } catch (e: SocketTimeoutException) {
            ExplanationResult.Failure(
                ExplanationError.TIMEOUT
            )

        } catch (e: IOException) {
            ExplanationResult.Failure(
                ExplanationError.NETWORK
            )

        } catch (e: JSONException) {
            ExplanationResult.Failure(
                ExplanationError.INVALID_RESPONSE
            )

        } catch (e: Exception) {
            ExplanationResult.Failure(
                ExplanationError.UNKNOWN
            )

        } finally {
            connection?.disconnect()
        }
    }
}
