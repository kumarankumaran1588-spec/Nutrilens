package com.kumaran.nutrilens.data

/**
 * Controls which rows appear in the nutrition table on the result screen.
 *
 * [macroRows] are the core values (always available from every analysis).
 * [extraNutrients] are additional columns — their values are matched by name
 * against the micronutrients the AI returns for the food (e.g. Sodium, Calcium,
 * Iron, Potassium). Add or remove names here to change the table.
 */
object NutrientColumns {
    val extraNutrients: List<String> = listOf(
        "Sodium",
        "Calcium",
        "Iron",
        "Potassium"
    )
}
