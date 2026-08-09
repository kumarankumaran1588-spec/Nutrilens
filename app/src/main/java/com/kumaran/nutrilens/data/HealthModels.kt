package com.kumaran.nutrilens.data

/** A parsed reading from a Huawei Health screenshot (transient, from the AI). */
data class HealthReading(
    val sleepHours: Double = 0.0,
    val sleepScore: Int = 0,
    val activeCalories: Double = 0.0,
    val steps: Int = 0,
    val exercise: String = ""
)

/** A day's stored activity, merged from one or more imports. */
data class DailyActivity(
    val dateKey: String,          // yyyyMMdd
    val sleepHours: Double = 0.0,
    val sleepScore: Int = 0,
    val activeCalories: Double = 0.0,
    val steps: Int = 0,
    val exercise: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    val hasSleep: Boolean get() = sleepHours > 0 || sleepScore > 0
    val hasActivity: Boolean get() = activeCalories > 0 || steps > 0 || exercise.isNotBlank()
}
