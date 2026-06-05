package com.example.network

import android.util.Log
import com.example.model.Message
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AiClient {
  private val client = OkHttpClient.Builder()
    .connectTimeout(12, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .build()

  private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

  suspend fun callOpenRouter(
    model: String,
    systemPrompt: String,
    history: List<Message>,
    apiKey: String,
    maxTokens: Int = 600
  ): String {
    val url = "https://openrouter.ai/api/v1/chat/completions"
    
    val messagesArray = JSONArray()
    messagesArray.put(JSONObject().apply {
      put("role", "system")
      put("content", systemPrompt)
    })
    
    for (msg in history) {
      messagesArray.put(JSONObject().apply {
        put("role", msg.role)
        put("content", msg.content)
      })
    }

    val requestJson = JSONObject().apply {
      put("model", model)
      put("messages", messagesArray)
      put("max_tokens", maxTokens)
      put("temperature", 0.7)
    }

    val body = requestJson.toString().toRequestBody(JSON_MEDIA_TYPE)
    val request = Request.Builder()
      .url(url)
      .header("Content-Type", "application/json")
      .header("Authorization", "Bearer $apiKey")
      .header("HTTP-Referer", "https://kredy.com.tr")
      .header("X-Title", "Kredy Simurg Android Client")
      .post(body)
      .build()

    client.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        val errStr = response.body?.string() ?: ""
        Log.e("AiClient", "Error response: $errStr")
        throw Exception("HTTP Error: ${response.code}. Root: $errStr")
      }
      val responseString = response.body?.string() ?: throw Exception("Empty response body")
      val responseJson = JSONObject(responseString)
      val choices = responseJson.optJSONArray("choices")
      if (choices != null && choices.length() > 0) {
        val messageObj = choices.getJSONObject(0).optJSONObject("message")
        return messageObj?.optString("content") ?: throw Exception("No content inside message payload")
      } else {
        throw Exception("Malformed response: $responseString")
      }
    }
  }

  suspend fun callGemini(
    model: String,
    systemPrompt: String,
    history: List<Message>,
    apiKey: String,
    maxTokens: Int = 600
  ): String {
    // Standard Gemini 1.5/2.0 API call
    val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

    val contentsArray = JSONArray()
    for (msg in history) {
      val partsArray = JSONArray().put(JSONObject().apply { put("text", msg.content) })
      contentsArray.put(JSONObject().apply {
        put("role", if (msg.role == "assistant") "model" else "user")
        put("parts", partsArray)
      })
    }

    val requestJson = JSONObject().apply {
      put("system_instruction", JSONObject().apply {
        put("parts", JSONArray().put(JSONObject().apply { put("text", systemPrompt) }))
      })
      put("contents", contentsArray)
      put("generationConfig", JSONObject().apply {
        put("maxOutputTokens", maxTokens)
        put("temperature", 0.7)
      })
    }

    val body = requestJson.toString().toRequestBody(JSON_MEDIA_TYPE)
    val request = Request.Builder()
      .url(url)
      .post(body)
      .build()

    client.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        val errStr = response.body?.string() ?: ""
        Log.e("AiClient", "Error response: $errStr")
        throw Exception("HTTP Error: ${response.code}. Root: $errStr")
      }
      val responseString = response.body?.string() ?: throw Exception("Empty response body")
      val responseJson = JSONObject(responseString)
      val candidates = responseJson.optJSONArray("candidates")
      if (candidates != null && candidates.length() > 0) {
        val content = candidates.getJSONObject(0).optJSONObject("content")
        val parts = content?.optJSONArray("parts")
        if (parts != null && parts.length() > 0) {
          return parts.getJSONObject(0).optString("text")
        }
      }
      throw Exception("Malformed Gemini response: $responseString")
    }
  }
}
