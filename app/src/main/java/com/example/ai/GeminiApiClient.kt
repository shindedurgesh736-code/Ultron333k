package com.example.ai

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiApiClient {

    companion object {
        private const val TAG = "GeminiApiClient"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        const val ULTRON_SYSTEM_INSTRUCTION =
            "You are Ultron AI, an advanced Android personal AI assistant and productivity engine. You assist users with technical questions, programming, mathematics, everyday tasks, and device actions. You understand English, Hindi (हिंदी), and Hinglish fluently and respond naturally in the user's preferred language. For technical and coding questions, provide clean, well-formatted code blocks with clear explanations. Keep responses helpful, precise, and concise."
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    sealed class ApiResponse {
        data class Success(val text: String, val latencyMs: Long) : ApiResponse()
        data class Error(val statusCode: Int, val userMessage: String, val technicalDetails: String) : ApiResponse()
    }

    /**
     * Sends prompt (and optional base64 screenshot image) to Google Gemini API
     */
    suspend fun generateContent(
        apiKey: String,
        model: String,
        prompt: String,
        history: List<Pair<String, String>> = emptyList(), // role, text
        imageBase64Jpeg: String? = null,
        customProxyUrl: String? = null
    ): ApiResponse = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext ApiResponse.Error(
                statusCode = 401,
                userMessage = "No Gemini API key detected. Please connect your API key in Settings.",
                technicalDetails = "Missing API key in client"
            )
        }

        val startTime = System.currentTimeMillis()
        try {
            val url = if (!customProxyUrl.isNullOrBlank()) {
                if (customProxyUrl.contains("{model}")) {
                    customProxyUrl.replace("{model}", model).replace("{key}", apiKey)
                } else {
                    "$customProxyUrl/models/$model:generateContent?key=$apiKey"
                }
            } else {
                "$BASE_URL$model:generateContent?key=$apiKey"
            }

            val requestBodyJson = buildRequestBody(prompt, history, imageBase64Jpeg)
            val request = Request.Builder()
                .url(url)
                .post(requestBodyJson.toString().toRequestBody(JSON_MEDIA_TYPE))
                .header("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val latency = System.currentTimeMillis() - startTime
                val responseBody = response.body?.string().orEmpty()
                val code = response.code

                if (!response.isSuccessful) {
                    val errorMsg = parseErrorMessage(code, responseBody)
                    Log.e(TAG, "Gemini API Error $code: $responseBody")
                    return@withContext ApiResponse.Error(
                        statusCode = code,
                        userMessage = errorMsg,
                        technicalDetails = "HTTP $code: $responseBody"
                    )
                }

                val generatedText = parseResponseText(responseBody)
                return@withContext ApiResponse.Success(generatedText, latency)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network failure calling Gemini", e)
            return@withContext ApiResponse.Error(
                statusCode = 0,
                userMessage = "Network error. Unable to reach Gemini servers. You can continue using Ultron in Offline Mode.",
                technicalDetails = e.localizedMessage ?: "IOException"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error in GeminiApiClient", e)
            return@withContext ApiResponse.Error(
                statusCode = -1,
                userMessage = "Ultron core encountered an internal processing error: ${e.message}",
                technicalDetails = e.stackTraceToString()
            )
        }
    }

    /**
     * Quick latency and connectivity test for Settings
     */
    suspend fun testConnection(
        apiKey: String,
        model: String,
        customProxyUrl: String? = null
    ): Result<Long> = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        when (val res = generateContent(apiKey, model, "Ping. Respond with one word: Online.", emptyList(), null, customProxyUrl)) {
            is ApiResponse.Success -> Result.success(System.currentTimeMillis() - startTime)
            is ApiResponse.Error -> Result.failure(Exception(res.userMessage))
        }
    }

    private fun buildRequestBody(
        prompt: String,
        history: List<Pair<String, String>>,
        imageBase64: String?
    ): JSONObject {
        val root = JSONObject()

        // System Instruction
        val sysInstruction = JSONObject().apply {
            val parts = JSONArray().apply {
                put(JSONObject().put("text", ULTRON_SYSTEM_INSTRUCTION))
            }
            put("parts", parts)
        }
        root.put("systemInstruction", sysInstruction)

        // Contents
        val contentsArray = JSONArray()

        // Append recent conversation context
        for ((role, text) in history) {
            val roleName = if (role.equals("model", ignoreCase = true) || role.equals("assistant", ignoreCase = true)) "model" else "user"
            val contentObj = JSONObject().apply {
                put("role", roleName)
                val parts = JSONArray().apply {
                    put(JSONObject().put("text", text))
                }
                put("parts", parts)
            }
            contentsArray.put(contentObj)
        }

        // Current message
        val currentContent = JSONObject().apply {
            put("role", "user")
            val parts = JSONArray()
            parts.put(JSONObject().put("text", prompt))

            // Multimodal image part if screen capture is active
            if (!imageBase64.isNullOrBlank()) {
                val inlineData = JSONObject().apply {
                    put("mime_type", "image/jpeg")
                    put("data", imageBase64)
                }
                parts.put(JSONObject().put("inline_data", inlineData))
            }

            put("parts", parts)
        }
        contentsArray.put(currentContent)
        root.put("contents", contentsArray)

        // Generation Config
        val genConfig = JSONObject().apply {
            put("temperature", 0.7)
            put("maxOutputTokens", 2048)
        }
        root.put("generationConfig", genConfig)

        return root
    }

    private fun parseResponseText(responseBody: String): String {
        return try {
            val json = JSONObject(responseBody)
            val candidates = json.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val sb = StringBuilder()
                    for (i in 0 until parts.length()) {
                        val part = parts.getJSONObject(i)
                        val text = part.optString("text", "")
                        sb.append(text)
                    }
                    return sb.toString().trim()
                }
            }
            "Ultron received an empty response from the intelligence core."
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse Gemini response JSON", e)
            "Ultron core response parsing anomaly."
        }
    }

    private fun parseErrorMessage(code: Int, body: String): String {
        return try {
            val json = JSONObject(body)
            val errorObj = json.optJSONObject("error")
            val message = errorObj?.optString("message", "") ?: ""

            when (code) {
                400 -> "HTTP 400 Bad Request: $message. Please check request parameters or selected model."
                401 -> "HTTP 401 Unauthorized: Invalid Gemini API key. Please verify your API key in Settings."
                403 -> "HTTP 403 Forbidden: API key permissions error or region restriction ($message)."
                429 -> "HTTP 429 Quota Exceeded: Too many requests. Rate limit reached for this API key. Try again in a moment."
                503 -> "HTTP 503 Service Unavailable: Google Gemini servers are temporarily overloaded. Please try again soon."
                else -> if (message.isNotBlank()) "Error ($code): $message" else "Gemini returned error code $code."
            }
        } catch (_: Exception) {
            when (code) {
                400 -> "HTTP 400: Bad Request sent to Gemini."
                401 -> "HTTP 401: Invalid API Key. Please attach a valid Gemini key in Settings."
                403 -> "HTTP 403: Forbidden access for this Gemini API key."
                429 -> "HTTP 429: Gemini rate limit exceeded. Please wait a moment."
                503 -> "HTTP 503: Gemini servers temporarily unavailable."
                else -> "Gemini API error (HTTP $code)."
            }
        }
    }
}
