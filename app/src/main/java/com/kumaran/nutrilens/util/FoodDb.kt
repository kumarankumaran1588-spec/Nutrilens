package com.kumaran.nutrilens.util

import android.content.Context
import com.kumaran.nutrilens.data.FoodEntry
import org.json.JSONArray

/** Loads and searches the bundled USDA food database (assets/foods.json). Fully offline. */
object FoodDb {

    @Volatile private var cache: List<FoodEntry>? = null

    fun load(context: Context): List<FoodEntry> {
        cache?.let { return it }
        val text = context.assets.open("foods.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        val list = ArrayList<FoodEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            list.add(
                FoodEntry(
                    name = o.optString("n"),
                    kcal = o.optDouble("k", 0.0),
                    protein = o.optDouble("p", 0.0),
                    carbs = o.optDouble("c", 0.0),
                    fat = o.optDouble("f", 0.0),
                    fibre = o.optDouble("fb", 0.0),
                    sugar = o.optDouble("sg", 0.0),
                    sodium = o.optDouble("na", 0.0),
                    calcium = o.optDouble("ca", 0.0),
                    iron = o.optDouble("fe", 0.0),
                    potassium = o.optDouble("po", 0.0)
                )
            )
        }
        cache = list
        return list
    }

    /** Ranks startsWith matches above contains matches, shorter names first. */
    fun search(all: List<FoodEntry>, query: String, limit: Int = 40): List<FoodEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val starts = ArrayList<FoodEntry>()
        val contains = ArrayList<FoodEntry>()
        for (f in all) {
            val n = f.name.lowercase()
            when {
                n.startsWith(q) -> starts.add(f)
                n.contains(q) -> contains.add(f)
            }
        }
        val result = ArrayList<FoodEntry>()
        result.addAll(starts.sortedBy { it.name.length })
        if (result.size < limit) {
            result.addAll(contains.sortedBy { it.name.length }.take(limit - result.size))
        }
        return result.take(limit)
    }
}
