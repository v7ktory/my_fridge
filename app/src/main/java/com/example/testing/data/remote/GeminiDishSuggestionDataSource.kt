package com.example.testing.data.remote

import com.example.testing.BuildConfig
import com.example.testing.domain.model.DishSuggestion
import com.example.testing.domain.model.Product
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class GeminiDishSuggestionDataSource @Inject constructor() {

    suspend fun getDishSuggestions(products: List<Product>): List<DishSuggestion> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isBlank()) {
            throw IllegalStateException("Gemini API ключ не задан. Добавьте GEMINI_API_KEY в local.properties.")
        }

        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" +
            "${BuildConfig.GEMINI_MODEL}:generateContent"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 30_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", apiKey)
        }

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(buildRequestBody(products).toString())
            }

            val code = connection.responseCode
            val body = readBody(connection, code)
            if (code !in 200..299) {
                throw IllegalStateException(parseGeminiError(body) ?: "Gemini API вернул ошибку $code")
            }
            parseDishSuggestions(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun buildRequestBody(products: List<Product>): JSONObject {
        return JSONObject()
            .put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(
                        JSONObject().put(
                            "text",
                            "Ты кулинарный помощник. Предлагай 3-4 простых блюда на русском языке " +
                                "по продуктам из холодильника. Приоритет отдавай продуктам, которые скоро испортятся. " +
                                "Ответ должен быть только JSON по заданной схеме."
                        )
                    )
                )
            )
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put("text", buildProductsPrompt(products))
                        )
                    )
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.7)
                    .put("response_mime_type", "application/json")
                    .put("response_schema", buildResponseSchema())
            )
    }

    private fun buildProductsPrompt(products: List<Product>): String {
        val productArray = JSONArray()
        products.forEach { product ->
            productArray.put(
                JSONObject()
                    .put("name", product.name)
                    .put("category", product.category.displayName)
                    .put("quantity", product.quantity)
                    .put("unit", product.unit)
                    .put("daysUntilExpiration", product.daysUntilExpiration())
                    .put("note", product.note.orEmpty())
            )
        }
        return "Продукты в холодильнике: $productArray. " +
            "Верни JSON-массив из 3-4 блюд. Не добавляй markdown."
    }

    private fun buildResponseSchema(): JSONObject {
        return JSONObject()
            .put("type", "ARRAY")
            .put("minItems", 3)
            .put("maxItems", 4)
            .put(
                "items",
                JSONObject()
                    .put("type", "OBJECT")
                    .put(
                        "properties",
                        JSONObject()
                            .put("title", JSONObject().put("type", "STRING"))
                            .put(
                                "usedProducts",
                                JSONObject()
                                    .put("type", "ARRAY")
                                    .put("items", JSONObject().put("type", "STRING"))
                            )
                            .put(
                                "missingProducts",
                                JSONObject()
                                    .put("type", "ARRAY")
                                    .put("items", JSONObject().put("type", "STRING"))
                            )
                            .put("timeMinutes", JSONObject().put("type", "INTEGER"))
                            .put("description", JSONObject().put("type", "STRING"))
                    )
                    .put(
                        "required",
                        JSONArray()
                            .put("title")
                            .put("usedProducts")
                            .put("missingProducts")
                            .put("timeMinutes")
                            .put("description")
                    )
            )
    }

    private fun readBody(connection: HttpURLConnection, responseCode: Int): String {
        val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun parseGeminiError(body: String): String? {
        return runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message")
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun parseDishSuggestions(body: String): List<DishSuggestion> {
        val text = extractGeminiText(JSONObject(body))
            ?: throw IllegalStateException("Gemini API вернул пустой ответ")
        val trimmed = text.trim()
        val dishes = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            JSONObject(trimmed).getJSONArray("dishes")
        }
        return buildList {
            for (index in 0 until dishes.length()) {
                val item = dishes.getJSONObject(index)
                add(
                    DishSuggestion(
                        title = item.getString("title"),
                        usedProducts = item.getJSONArray("usedProducts").toStringList(),
                        missingProducts = item.getJSONArray("missingProducts").toStringList(),
                        timeMinutes = item.optInt("timeMinutes", 0),
                        description = item.getString("description")
                    )
                )
            }
        }
    }

    private fun extractGeminiText(response: JSONObject): String? {
        val candidates = response.optJSONArray("candidates") ?: return null
        for (candidateIndex in 0 until candidates.length()) {
            val candidate = candidates.optJSONObject(candidateIndex) ?: continue
            val content = candidate.optJSONObject("content") ?: continue
            val parts = content.optJSONArray("parts") ?: continue
            for (partIndex in 0 until parts.length()) {
                val text = parts.optJSONObject(partIndex)?.optString("text").orEmpty()
                if (text.isNotBlank()) return text
            }
        }
        return null
    }

    private fun JSONArray.toStringList(): List<String> {
        return buildList {
            for (index in 0 until length()) {
                add(getString(index))
            }
        }
    }
}
