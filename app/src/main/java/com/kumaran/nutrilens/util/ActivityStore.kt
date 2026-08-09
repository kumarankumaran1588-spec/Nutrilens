package com.kumaran.nutrilens.util

import android.content.Context
import com.kumaran.nutrilens.data.DailyActivity
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Stores per-day activity (sleep + calories burned) as a JSON map keyed by yyyyMMdd. */
object ActivityStore {

    private const val FILE = "activity.json"

    fun todayKey(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    fun loadToday(context: Context): DailyActivity? = load(context)[todayKey()]

    fun load(context: Context): Map<String, DailyActivity> {
        return try {
            val f = File(context.filesDir, FILE)
            if (!f.exists()) return emptyMap()
            val root = JSONObject(f.readText())
            val map = mutableMapOf<String, DailyActivity>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val o = root.optJSONObject(k) ?: continue
                map[k] = DailyActivity(
                    dateKey = k,
                    sleepHours = o.optDouble("sleepHours", 0.0),
                    sleepScore = o.optInt("sleepScore", 0),
                    activeCalories = o.optDouble("activeCalories", 0.0),
                    steps = o.optInt("steps", 0),
                    exercise = o.optString("exercise", ""),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            }
            map
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun save(context: Context, map: Map<String, DailyActivity>) {
        try {
            val root = JSONObject()
            map.forEach { (k, a) ->
                root.put(
                    k,
                    JSONObject()
                        .put("sleepHours", a.sleepHours)
                        .put("sleepScore", a.sleepScore)
                        .put("activeCalories", a.activeCalories)
                        .put("steps", a.steps)
                        .put("exercise", a.exercise)
                        .put("timestamp", a.timestamp)
                )
            }
            File(context.filesDir, FILE).writeText(root.toString())
        } catch (_: Exception) {
        }
    }
}
