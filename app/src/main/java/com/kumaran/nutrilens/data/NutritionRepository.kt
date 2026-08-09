package com.kumaran.nutrilens.data

import com.kumaran.nutrilens.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Talks to the Anthropic Messages API with a food photo and asks for structured
 * nutrition JSON back. All heavy work happens off the main thread (see ViewModel).
 */
class NutritionRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    // ── Change this to whichever vision-capable model your key can access ──
    // (confirm the exact string in the Anthropic console). Sonnet is a good
    // balance of accuracy, speed and cost for image analysis.
    private val model = "claude-sonnet-4-5"

    private val dietContext = """
        The user eats mostly South Indian home cooking (idli, dosa, rice with
        kuzhambu/sambar, dal, poriyal, chapati) plus Singapore hawker and kopitiam
        food. Interpret Tamil food terms correctly, e.g. sundakkai (turkey berry),
        murungakkai (drumstick), vendakkai (okra), kovakkai (ivy gourd), puli kuzhambu
        (tamarind gravy). Interpret kopitiam drinks: "kopi C" = coffee with evaporated
        milk, "kosong" = no sugar, "siew dai" = less sugar. The user is lacto-vegetarian
        and egg-free during a fasting period, so prefer vegetarian interpretations.
    """.trimIndent()

    private val systemPrompt: String
        get() = """
        You are a precise nutrition analyst. You are given a photo of a meal or food item.
        Identify the dish, estimate a realistic portion size, and estimate its nutrition.
        Values are best-effort estimates from a single photo, not lab measurements.

        $dietContext

        Respond with ONLY a valid JSON object and nothing else — no markdown, no code
        fences, no commentary. Use this exact schema:

        {
          "dish_name": "short name of the dish",
          "confidence": "high | medium | low",
          "serving_estimate": "e.g. 1 plate (~350 g)",
          "calories_kcal": number,
          "macros": {
            "protein_g": number,
            "carbs_g": number,
            "fat_g": number,
            "fibre_g": number,
            "sugar_g": number
          },
          "micros": [
            { "name": "Vitamin C", "amount": number, "unit": "mg", "percent_dv": number }
          ],
          "ingredients": ["likely ingredient", "..."],
          "health_advice": "2-4 sentences of practical, non-judgemental advice",
          "flags": ["e.g. high sodium", "high sugar"]
        }

        Provide 8 to 12 of the most relevant micronutrients in "micros"
        (vitamins and minerals), each with a % of daily value. Always include
        Sodium, Calcium, Iron and Potassium among them when at all reasonable.
        Keep numbers plain (no units inside numbers). If the image is not food, set
        dish_name to "Not a food item", calories to 0, and explain in health_advice.
    """.trimIndent()

    private val textSystemPrompt: String
        get() = """
        You are a precise nutrition analyst. You are given a text description of a meal
        or food item (it may use brand names, local dishes, quantities, or shorthand).
        Estimate its nutrition. Values are best-effort estimates, not lab measurements.

        $dietContext

        ${Staples.promptBlock()}

        Respond with ONLY a valid JSON object and nothing else — no markdown, no code
        fences, no commentary. Use this exact schema:

        {
          "dish_name": "short name of the item(s)",
          "confidence": "high | medium | low",
          "serving_estimate": "e.g. 2 buns + 1 bottle",
          "calories_kcal": number,
          "macros": {
            "protein_g": number,
            "carbs_g": number,
            "fat_g": number,
            "fibre_g": number,
            "sugar_g": number
          },
          "micros": [
            { "name": "Vitamin C", "amount": number, "unit": "mg", "percent_dv": number }
          ],
          "ingredients": ["item", "..."],
          "health_advice": "2-4 sentences of practical, non-judgemental advice",
          "flags": ["e.g. high sodium"]
        }

        If several foods are described, SUM them into one combined result and list each
        in "ingredients". Provide 8 to 12 relevant micronutrients with a % of daily value,
        always including Sodium, Calcium, Iron and Potassium when reasonable.
        Keep numbers plain (no units inside numbers). If the text is not food, set
        dish_name to "Not a food item", calories to 0, and explain in health_advice.
        """.trimIndent()

    fun analyzeText(description: String): NutritionResult {
        val key = BuildConfig.ANTHROPIC_API_KEY
        require(key.isNotBlank()) {
            "No API key found. Add ANTHROPIC_API_KEY to local.properties and rebuild."
        }

        val message = JSONObject()
            .put("role", "user")
            .put("content", "Food description: $description")

        val payload = JSONObject()
            .put("model", model)
            .put("max_tokens", 1500)
            .put("system", textSystemPrompt)
            .put("messages", JSONArray().put(message))

        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", key)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw RuntimeException("API error ${resp.code}: ${raw.take(400)}")
            }
            val modelText = extractText(raw)
            return parse(JSONObject(extractJsonBlock(modelText)))
        }
    }

    fun analyze(base64: String, mediaType: String): NutritionResult {
        val key = BuildConfig.ANTHROPIC_API_KEY
        require(key.isNotBlank()) {
            "No API key found. Add ANTHROPIC_API_KEY to local.properties and rebuild."
        }

        val payload = buildPayload(base64, mediaType)
        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", key)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw RuntimeException("API error ${resp.code}: ${raw.take(400)}")
            }
            val modelText = extractText(raw)
            val json = JSONObject(extractJsonBlock(modelText))
            return parse(json)
        }
    }

    private val healthPrompt = """
        You are reading a screenshot from the Huawei Health app. It may show sleep,
        daily activity/calories, steps, or a workout. Extract whatever is present.

        Respond with ONLY valid JSON, no markdown, using this schema (use 0 or "" if a
        field is not shown):
        {
          "sleep_hours": number,      // total sleep in hours, e.g. 6.5
          "sleep_score": number,      // 0-100 if shown
          "active_calories": number,  // calories burned (active/exercise); if only total
                                      // calories are shown, use that number
          "steps": number,
          "exercise": "short note, e.g. 45 min run, or empty"
        }
    """.trimIndent()

    fun analyzeHealth(base64: String, mediaType: String): HealthReading {
        val key = BuildConfig.ANTHROPIC_API_KEY
        require(key.isNotBlank()) {
            "No API key found. Add ANTHROPIC_API_KEY to local.properties and rebuild."
        }

        val imageSource = JSONObject()
            .put("type", "base64").put("media_type", mediaType).put("data", base64)
        val content = JSONArray()
            .put(JSONObject().put("type", "image").put("source", imageSource))
            .put(JSONObject().put("type", "text").put("text", "Read this Huawei Health screenshot and return the JSON."))
        val payload = JSONObject()
            .put("model", model)
            .put("max_tokens", 600)
            .put("system", healthPrompt)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", content)))

        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", key)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw RuntimeException("API error ${resp.code}: ${raw.take(400)}")
            }
            val o = JSONObject(extractJsonBlock(extractText(raw)))
            return HealthReading(
                sleepHours = o.optDouble("sleep_hours", 0.0),
                sleepScore = o.optInt("sleep_score", 0),
                activeCalories = o.optDouble("active_calories", 0.0),
                steps = o.optInt("steps", 0),
                exercise = o.optString("exercise", "")
            )
        }
    }

    private fun buildPayload(base64: String, mediaType: String): JSONObject {
        val imageSource = JSONObject()
            .put("type", "base64")
            .put("media_type", mediaType)
            .put("data", base64)

        val imageBlock = JSONObject()
            .put("type", "image")
            .put("source", imageSource)

        val textBlock = JSONObject()
            .put("type", "text")
            .put("text", "Analyse this food photo and return the nutrition JSON.")

        val content = JSONArray().put(imageBlock).put(textBlock)

        val message = JSONObject()
            .put("role", "user")
            .put("content", content)

        return JSONObject()
            .put("model", model)
            .put("max_tokens", 1500)
            .put("system", systemPrompt)
            .put("messages", JSONArray().put(message))
    }

    /** Pulls the concatenated text out of the Anthropic response envelope. */
    private fun extractText(raw: String): String {
        val root = JSONObject(raw)
        val content = root.optJSONArray("content") ?: return raw
        val sb = StringBuilder()
        for (i in 0 until content.length()) {
            val block = content.optJSONObject(i) ?: continue
            if (block.optString("type") == "text") {
                sb.append(block.optString("text"))
            }
        }
        return sb.toString().ifBlank { raw }
    }

    /** Strips fences / preamble and isolates the JSON object. */
    private fun extractJsonBlock(text: String): String {
        val cleaned = text.replace("```json", "").replace("```", "").trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        return if (start >= 0 && end > start) cleaned.substring(start, end + 1) else cleaned
    }

    private fun parse(o: JSONObject): NutritionResult {
        val macrosObj = o.optJSONObject("macros") ?: JSONObject()
        val macros = MacroBreakdown(
            proteinG = macrosObj.optDouble("protein_g", 0.0),
            carbsG = macrosObj.optDouble("carbs_g", 0.0),
            fatG = macrosObj.optDouble("fat_g", 0.0),
            fibreG = macrosObj.optDouble("fibre_g", 0.0),
            sugarG = macrosObj.optDouble("sugar_g", 0.0)
        )

        val micros = mutableListOf<Micronutrient>()
        o.optJSONArray("micros")?.let { arr ->
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                micros.add(
                    Micronutrient(
                        name = m.optString("name", "—"),
                        amount = m.optDouble("amount", 0.0),
                        unit = m.optString("unit", ""),
                        percentDv = m.optDouble("percent_dv", 0.0)
                    )
                )
            }
        }

        val ingredients = mutableListOf<String>()
        o.optJSONArray("ingredients")?.let { arr ->
            for (i in 0 until arr.length()) ingredients.add(arr.optString(i))
        }

        val flags = mutableListOf<String>()
        o.optJSONArray("flags")?.let { arr ->
            for (i in 0 until arr.length()) flags.add(arr.optString(i))
        }

        return NutritionResult(
            dishName = o.optString("dish_name", "Unknown dish"),
            confidence = o.optString("confidence", "medium"),
            servingEstimate = o.optString("serving_estimate", "—"),
            calories = o.optDouble("calories_kcal", 0.0),
            macros = macros,
            micros = micros,
            ingredients = ingredients,
            advice = o.optString("health_advice", ""),
            flags = flags
        )
    }
}
