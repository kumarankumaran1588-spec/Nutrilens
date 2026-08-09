package com.kumaran.nutrilens.util

import android.content.Context
import com.kumaran.nutrilens.data.MacroBreakdown
import com.kumaran.nutrilens.data.Micronutrient
import com.kumaran.nutrilens.data.NutritionResult
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Saves scan/entry history to a JSON file so the day persists across restarts. */
object HistoryStore {

    private const val FILE = "history.json"

    fun load(context: Context): List<NutritionResult> {
        return try {
            val f = File(context.filesDir, FILE)
            if (!f.exists()) return emptyList()
            val arr = JSONArray(f.readText())
            (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let { fromJson(it) } }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, items: List<NutritionResult>) {
        try {
            val arr = JSONArray()
            items.forEach { arr.put(toJson(it)) }
            File(context.filesDir, FILE).writeText(arr.toString())
        } catch (_: Exception) {
            // Persistence is best-effort; never crash the app over it.
        }
    }

    private fun toJson(r: NutritionResult): JSONObject {
        val macros = JSONObject()
            .put("protein", r.macros.proteinG)
            .put("carbs", r.macros.carbsG)
            .put("fat", r.macros.fatG)
            .put("fibre", r.macros.fibreG)
            .put("sugar", r.macros.sugarG)

        val micros = JSONArray()
        r.micros.forEach {
            micros.put(
                JSONObject()
                    .put("name", it.name)
                    .put("amount", it.amount)
                    .put("unit", it.unit)
                    .put("dv", it.percentDv)
            )
        }

        val ingredients = JSONArray()
        r.ingredients.forEach { ingredients.put(it) }
        val flags = JSONArray()
        r.flags.forEach { flags.put(it) }

        return JSONObject()
            .put("dish", r.dishName)
            .put("confidence", r.confidence)
            .put("serving", r.servingEstimate)
            .put("calories", r.calories)
            .put("macros", macros)
            .put("micros", micros)
            .put("ingredients", ingredients)
            .put("advice", r.advice)
            .put("flags", flags)
            .put("imageUri", r.imageUri ?: JSONObject.NULL)
            .put("timestamp", r.timestamp)
    }

    private fun fromJson(o: JSONObject): NutritionResult {
        val m = o.optJSONObject("macros") ?: JSONObject()
        val macros = MacroBreakdown(
            proteinG = m.optDouble("protein", 0.0),
            carbsG = m.optDouble("carbs", 0.0),
            fatG = m.optDouble("fat", 0.0),
            fibreG = m.optDouble("fibre", 0.0),
            sugarG = m.optDouble("sugar", 0.0)
        )

        val micros = mutableListOf<Micronutrient>()
        o.optJSONArray("micros")?.let { a ->
            for (i in 0 until a.length()) {
                val x = a.optJSONObject(i) ?: continue
                micros.add(
                    Micronutrient(
                        name = x.optString("name", "—"),
                        amount = x.optDouble("amount", 0.0),
                        unit = x.optString("unit", ""),
                        percentDv = x.optDouble("dv", 0.0)
                    )
                )
            }
        }

        val ingredients = mutableListOf<String>()
        o.optJSONArray("ingredients")?.let { a -> for (i in 0 until a.length()) ingredients.add(a.optString(i)) }
        val flags = mutableListOf<String>()
        o.optJSONArray("flags")?.let { a -> for (i in 0 until a.length()) flags.add(a.optString(i)) }

        val img = if (o.isNull("imageUri")) null else o.optString("imageUri")

        return NutritionResult(
            dishName = o.optString("dish", "Unknown"),
            confidence = o.optString("confidence", "medium"),
            servingEstimate = o.optString("serving", "—"),
            calories = o.optDouble("calories", 0.0),
            macros = macros,
            micros = micros,
            ingredients = ingredients,
            advice = o.optString("advice", ""),
            flags = flags,
            imageUri = img,
            timestamp = o.optLong("timestamp", System.currentTimeMillis())
        )
    }
}
