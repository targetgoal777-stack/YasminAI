package com.yasmin.ai.ai

import com.yasmin.ai.data.Message
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GeminiException(val code: Int, message: String) : Exception(message)

/** Minimal Gemini REST client (no SDK dependency). */
class GeminiClient {

    private val base = "https://generativelanguage.googleapis.com/v1beta"

    suspend fun generate(
        apiKey: String,
        model: String,
        systemPrompt: String,
        history: List<Message>
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val contents = JSONArray()
            history.forEach { m ->
                contents.put(
                    JSONObject()
                        .put("role", if (m.role == "user") "user" else "model")
                        .put("parts", JSONArray().put(JSONObject().put("text", m.text)))
                )
            }
            val body = JSONObject()
                .put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                )
                .put("contents", contents)
                .put(
                    "generationConfig",
                    JSONObject().put("temperature", 0.8).put("maxOutputTokens", 4096)
                )

            val name = model.trim().removePrefix("models/")
            val conn = open("$base/models/$name:generateContent", apiKey, "POST")
            try {
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val text = readBody(conn)
                parseReply(text)
            } finally {
                conn.disconnect()
            }
        }
    }

    /** Lists model ids that support generateContent for this API key. */
    suspend fun listModels(apiKey: String): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = open("$base/models?pageSize=200", apiKey, "GET")
            try {
                val root = JSONObject(readBody(conn))
                val arr = root.optJSONArray("models") ?: JSONArray()
                val out = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val methods = o.optJSONArray("supportedGenerationMethods")
                    var ok = false
                    if (methods != null) {
                        for (j in 0 until methods.length()) {
                            if (methods.getString(j) == "generateContent") ok = true
                        }
                    }
                    val id = o.optString("name").removePrefix("models/")
                    if (ok && id.startsWith("gemini")) out.add(id)
                }
                out.sorted()
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun open(url: String, apiKey: String, method: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 20000
        conn.readTimeout = 60000
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("x-goog-api-key", apiKey.trim())
        if (method == "POST") conn.doOutput = true
        return conn
    }

    private fun readBody(conn: HttpURLConnection): String {
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
        if (code !in 200..299) throw GeminiException(code, parseError(text, code))
        return text
    }

    private fun parseError(text: String, code: Int): String {
        return try {
            JSONObject(text).getJSONObject("error").optString("message", "HTTP $code")
        } catch (e: Exception) {
            "HTTP $code"
        }
    }

    private fun parseReply(text: String): String {
        val root = JSONObject(text)
        val cands = root.optJSONArray("candidates")
        if (cands == null || cands.length() == 0) {
            val reason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            throw GeminiException(
                0,
                if (reason.isNotEmpty()) "Request block ho gayi ($reason)." else "Gemini se khaali jawab aaya."
            )
        }
        val cand = cands.getJSONObject(0)
        val parts = cand.optJSONObject("content")?.optJSONArray("parts")
        val sb = StringBuilder()
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val p = parts.getJSONObject(i)
                if (!p.optBoolean("thought", false)) sb.append(p.optString("text", ""))
            }
        }
        val out = sb.toString().trim()
        if (out.isEmpty()) {
            throw GeminiException(0, "Gemini ne khaali jawab diya (${cand.optString("finishReason", "unknown")}).")
        }
        return out
    }
}
