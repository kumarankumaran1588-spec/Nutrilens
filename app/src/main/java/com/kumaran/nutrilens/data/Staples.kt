package com.kumaran.nutrilens.data

/**
 * Your saved "quick foods". Two things happen with this list:
 *
 *  1) The [promptBlock] is sent to the AI so that when you type a shorthand
 *     (e.g. "meiji", "whey") it uses YOUR exact values instead of guessing.
 *  2) [quickChips] appear as tappable chips on the Describe screen so you can
 *     log a staple in one tap.
 *
 * To add a staple: copy a line in [items] and edit it. The `keyword` is what you
 * type; the `definition` is what the AI should treat it as.
 */
object Staples {

    data class Staple(
        val keyword: String,     // what you type / the chip label
        val definition: String   // full description + values the AI should use
    )

    // -- Edit this list to add or change your staples --
    val items: List<Staple> = listOf(
        Staple(
            keyword = "Meiji",
            definition = "1 bottle Meiji Low Fat High Protein Milk (plain): " +
                    "180 kcal, 32 g protein, low fat, no added sugar, ~14 g carbs."
        ),
        Staple(
            keyword = "Whey",
            definition = "1 scoop Isopure whey protein: 110 kcal, 25 g protein, " +
                    "~1 g carbs, ~1 g fat."
        ),
        Staple(
            keyword = "Regular bread",
            definition = "1 Sunshine wholemeal bun (65 g): 191 kcal, 6.6 g protein, " +
                    "6.6 g fat, 30 g carbs, 2.7 g fibre."
        ),
        Staple(
            keyword = "Chia",
            definition = "Overnight-soaked chia seeds, per 15 g dry: ~73 kcal, " +
                    "2.5 g protein, 6 g carbs (5 g fibre), 4.6 g fat, high omega-3."
        ),
        Staple(
            keyword = "Creatine",
            definition = "6 g creatine gummies: ~24 kcal, negligible macros (supplement)."
        )
        // Staple("Your food", "Full description with kcal, protein, carbs, fat, fibre."),
    )

    /** Labels shown as one-tap chips on the Describe screen. */
    val quickChips: List<String> get() = items.map { it.keyword }

    /** Injected into the AI prompt so shorthands resolve to your exact values. */
    fun promptBlock(): String {
        if (items.isEmpty()) return ""
        val lines = items.joinToString("\n") { "- \"${it.keyword}\" = ${it.definition}" }
        return "The user refers to some foods by shorthand. When any of these appear " +
                "in the description, use these exact definitions instead of guessing:\n" + lines
    }
}
