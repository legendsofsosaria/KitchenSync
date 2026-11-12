package ca.gbc.comp3074.group88.kitchensync.utils

import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput

/*
    Ingredient input is currently limited to numeric quantities and common units.
    Unrecognized units default to "piece".
    Future improvements could support fractions, additional units, and inputs like "salt to taste".
 */
fun parseIngredientLine(line: String): RecipeIngredientInput? {
    val parts = line.trim().split(Regex("\\s+"))

    // First part of ingredient input must be a positive quantity (1 <--- egg)
    val quantity = parts.firstOrNull()?.toDoubleOrNull()
        ?: return null

    if (quantity <= 0.0 || !quantity.isFinite() || parts.size < 2) {
        return null
    }

    // Common measurement units
    val units = setOf(
        "cup", "cups",
        "tbsp", "tsp",
        "g", "kg",
        "ml", "l",
        "piece", "pieces",
        "slice", "slices"
    )

    val hasUnit = parts[1].lowercase() in units

    val unit = if (hasUnit) parts[1] else "piece"
    val name = parts.drop(if (hasUnit) 2 else 1)
        .joinToString(" ")

    if (name.isBlank()) return null

    return RecipeIngredientInput(
        name = name,
        quantity = quantity,
        unit = unit
    )
}
