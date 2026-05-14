package com.example.madhu_siri

import android.util.Log
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

object AiHelper {
    private const val TAG = "AiHelper"
    // Selected from live /v1beta/models response for this API key:
    // "models/gemini-2.0-flash" supports generateContent.
    private const val MODEL_NAME = "gemini-2.5-flash"
    private const val GEMINI_ENDPOINT =
        "https://generativelanguage.googleapis.com/v1/models/$MODEL_NAME:generateContent"
    private val client: OkHttpClient by lazy { OkHttpClient() }

    /**
     * Calls Google Gemini to check if a pesticide is safe or harmful to bees.
     *
     * @param pesticideName Name of the pesticide to ask about.
     * @param apiKey Google Gemini API key (defaults to BuildConfig field).
     * @param callback Called with a short text result, or an error message on failure.
     */
    fun checkPesticideSafety(
        pesticideName: String,
        apiKey: String = BuildConfig.GEMINI_API_KEY,
        callback: (String) -> Unit
    ) {
        // Temporary debug log: confirms whether BuildConfig key is being injected.
        Log.d(
            TAG,
            "Gemini key empty=${apiKey.isBlank()}, length=${apiKey.length}"
        )

        if (pesticideName.isBlank()) {
            callback("Please enter a pesticide name.")
            return
        }

        if (apiKey.isBlank()) {
            callback("Missing Gemini API key.")
            return
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()

        val promptText =
            "Is the pesticide \"$pesticideName\" generally considered safe or harmful to bees? " +
                    "Answer in one short sentence."

        // Gemini generateContent payload for v1beta:
        // contents -> [{ role: "user", parts: [{ text: "..." }] }]
        val requestJson = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put(
                            "parts",
                            JSONArray().put(
                                JSONObject().put("text", promptText)
                            )
                        )
                )
            )
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.2)
                    .put("maxOutputTokens", 300)
            )
        }

        val urlWithKey = "$GEMINI_ENDPOINT?key=$apiKey"
        val requestBodyString = requestJson.toString()
        val body = requestBodyString.toRequestBody(mediaType)

        val request = Request.Builder()
            .url(urlWithKey)
            .post(body)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "Gemini request failed (network/client error).", e)
                callback("Failed to contact Gemini: ${e.message ?: "Unknown network error"}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    val responseBody = resp.body?.string().orEmpty()

                    if (!resp.isSuccessful) {
                        val parsedError = parseGoogleApiError(responseBody)
                        val reason = buildString {
                            append("Gemini API error: HTTP ${resp.code}")
                            if (!parsedError.isNullOrBlank()) {
                                append(" - ")
                                append(parsedError)
                            }
                        }

                        // Common HTTP 403 causes:
                        // 1) API key is restricted (wrong package/SHA-1/IP restrictions).
                        // 2) "Generative Language API" is not enabled for the project.
                        // 3) Billing is disabled/suspended for the linked Cloud project.
                        // 4) Key belongs to a different project than the enabled API.
                        // 5) API key is invalid, deleted, or rotated.
                        Log.e(
                            TAG,
                            "Gemini non-2xx response. code=${resp.code}, message=${resp.message}, body=$responseBody"
                        )
                        callback(reason)
                        return
                    }

                    if (responseBody.isBlank()) {
                        Log.e(TAG, "Gemini API returned empty response body on success.")
                        callback("Gemini API returned empty response.")
                        return
                    }

                    try {
                        val json = JSONObject(responseBody)
                        val text = extractTextFromGeminiResponse(json)
                        if (text.isNullOrBlank()) {
                            Log.e(TAG, "Gemini response missing candidate text. body=$responseBody")
                            callback("Could not read Gemini response text.")
                        } else {
                            callback(text.trim())
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to parse Gemini success response. body=$responseBody", e)
                        callback("Error parsing Gemini response: ${e.message ?: "Unknown parse error"}")
                    }
                }
            }
        })
    }

    /**
     * Tries to extract Google-style API error payload:
     * {
     *   "error": { "code": 403, "message": "...", "status": "PERMISSION_DENIED" }
     * }
     */
    private fun parseGoogleApiError(rawBody: String): String? {
        if (rawBody.isBlank()) return null
        return try {
            val root = JSONObject(rawBody)
            val error = root.optJSONObject("error") ?: return rawBody.take(500)
            val code = error.optInt("code")
            val status = error.optString("status")
            val message = error.optString("message")
            buildString {
                if (code > 0) append("code=$code")
                if (status.isNotBlank()) {
                    if (isNotEmpty()) append(", ")
                    append("status=$status")
                }
                if (message.isNotBlank()) {
                    if (isNotEmpty()) append(", ")
                    append("message=$message")
                }
            }.ifBlank { rawBody.take(500) }
        } catch (_: Exception) {
            rawBody.take(500)
        }
    }

    private fun extractTextFromGeminiResponse(json: JSONObject): String? {
        val blockReason = json.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
        if (blockReason.isNotBlank()) {
            return "Gemini blocked the prompt: $blockReason"
        }

        val candidates = json.optJSONArray("candidates") ?: return null
        if (candidates.length() == 0) return null

        val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return null
        val parts = content.optJSONArray("parts") ?: return null
        if (parts.length() == 0) return null

        val text = buildString {
            for (i in 0 until parts.length()) {
                val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (partText.isNotBlank()) {
                    if (isNotEmpty()) append("\n")
                    append(partText)
                }
            }
        }
        return text.ifBlank { null }
    }
    fun testModels(apiKey: String) {
        val url = "https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey"

        val request = Request.Builder().url(url).get().build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("MODEL_TEST", "Failed", e)
            }

            override fun onResponse(call: Call, response: Response) {
                Log.d("MODEL_TEST", response.body?.string().orEmpty())
            }
        })
    }
}
