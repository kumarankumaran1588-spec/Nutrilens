package com.kumaran.nutrilens.data

import java.util.Calendar

object Analytics {

    data class DayTotal(
        val startMillis: Long,
        val kcal: Double,
        val protein: Double,
        val carbs: Double,
        val fat: Double,
        val fibre: Double
    ) {
        val hasData: Boolean get() = kcal > 0 || protein > 0 || carbs > 0 || fat > 0
    }

    /** Returns per-day totals for the last [days] days, oldest first (includes today). */
    fun lastNDays(history: List<NutritionResult>, days: Int): List<DayTotal> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startToday = cal.timeInMillis
        val dayMs = 24L * 60 * 60 * 1000
        val out = ArrayList<DayTotal>()
        for (offset in (days - 1) downTo 0) {
            val dayStart = startToday - offset * dayMs
            val dayEnd = dayStart + dayMs
            val items = history.filter { it.timestamp in dayStart until dayEnd }
            out.add(
                DayTotal(
                    startMillis = dayStart,
                    kcal = items.sumOf { it.calories },
                    protein = items.sumOf { it.macros.proteinG },
                    carbs = items.sumOf { it.macros.carbsG },
                    fat = items.sumOf { it.macros.fatG },
                    fibre = items.sumOf { it.macros.fibreG }
                )
            )
        }
        return out
    }
}
