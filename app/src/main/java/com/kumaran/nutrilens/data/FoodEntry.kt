package com.kumaran.nutrilens.data

/** One USDA food, values per 100 g. */
data class FoodEntry(
    val name: String,
    val kcal: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fibre: Double,
    val sugar: Double,
    val sodium: Double,
    val calcium: Double,
    val iron: Double,
    val potassium: Double
) {
    /** Scales this food to [grams] and produces a full result (no API needed). */
    fun toResult(grams: Double): NutritionResult {
        val s = grams / 100.0
        val micros = buildList {
            if (sodium > 0) add(Micronutrient("Sodium", sodium * s, "mg", sodium * s / 2300.0 * 100))
            if (calcium > 0) add(Micronutrient("Calcium", calcium * s, "mg", calcium * s / 1300.0 * 100))
            if (iron > 0) add(Micronutrient("Iron", iron * s, "mg", iron * s / 18.0 * 100))
            if (potassium > 0) add(Micronutrient("Potassium", potassium * s, "mg", potassium * s / 4700.0 * 100))
        }
        return NutritionResult(
            dishName = name,
            confidence = "USDA",
            servingEstimate = "${grams.toInt()} g",
            calories = kcal * s,
            macros = MacroBreakdown(
                proteinG = protein * s,
                carbsG = carbs * s,
                fatG = fat * s,
                fibreG = fibre * s,
                sugarG = sugar * s
            ),
            micros = micros,
            ingredients = emptyList(),
            advice = "Values from the USDA database, scaled to ${grams.toInt()} g. No AI call used.",
            flags = emptyList()
        )
    }
}
