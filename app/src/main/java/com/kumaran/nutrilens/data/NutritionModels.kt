package com.kumaran.nutrilens.data

data class MacroBreakdown(
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fibreG: Double,
    val sugarG: Double
) {
    /** Approx calories contributed by each macro (4/4/9 rule). */
    val proteinKcal get() = proteinG * 4
    val carbsKcal get() = carbsG * 4
    val fatKcal get() = fatG * 9
}

data class Micronutrient(
    val name: String,
    val amount: Double,
    val unit: String,
    val percentDv: Double
)

data class NutritionResult(
    val dishName: String,
    val confidence: String,
    val servingEstimate: String,
    val calories: Double,
    val macros: MacroBreakdown,
    val micros: List<Micronutrient>,
    val ingredients: List<String>,
    val advice: String,
    val flags: List<String>,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
