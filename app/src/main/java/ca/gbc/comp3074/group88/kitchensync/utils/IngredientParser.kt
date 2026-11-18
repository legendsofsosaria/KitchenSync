package ca.gbc.comp3074.group88.kitchensync.utils

import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput


fun parseIngredientLine(line: String): RecipeIngredientInput? {
    val input = line.trim()
    if (input.isBlank()) return null

    // Common cooking measurement units
    val units = setOf(
        "cup", "cups",
        "tbsp", "tbs", "tablespoon", "tablespoons",
        "tsp", "teaspoon", "teaspoons",
        "g", "kg", "mg",
        "ml", "l", "litre", "litres", "liter", "liters",
        "oz", "ounce", "ounces",
        "lb", "lbs", "pound", "pounds",
        "pinch", "dash",
        "stick", "sticks",
        "clove", "cloves",
        "slice", "slices",
        "piece", "pieces",
        "ea", "each",
        "can", "cans",
        "package", "packages",
        "bunch", "bunches",
        "sprig", "sprigs"
    )

    // Match a numeric quantity at the beginning
    val quantityPattern = Regex(
        """^(\d+\s+\d+/\d+|\d+/\d+|\d+(?:\.\d+)?)(?=\s|$)"""
    )

    val match = quantityPattern.find(input)

    if (match != null) {
        val quantityText = match.value.trim()
        val remainder = input.substring(match.range.last + 1).trim()
        val words = remainder.split(Regex("\\s+"))

        // Find the first recognized unit
        val unitIndex = words.indexOfFirst {
            it.lowercase().trim(',', '.') in units
        }

        val measurement: ParsedMeasurement
        val name: String

        if (unitIndex >= 0) {
            val unitText = words[unitIndex]
            measurement = parseMeasurement("$quantityText $unitText")

            // Keep descriptive words before and after the measurement unit
            val name = (
                    words.take(unitIndex) + words.drop(unitIndex + 1)
                    ).joinToString(" ")

            if (name.isBlank()) return null

            return RecipeIngredientInput(
                name = name,
                quantity = measurement.quantity,
                unit = measurement.unit
            )
        }
    }

    // Handle descriptive measurements such as "salt to taste"
    val descriptiveMeasurements = listOf(
        "to taste",
        "as needed",
        "as desired"
    )

    for (description in descriptiveMeasurements) {
        if (input.endsWith(description, ignoreCase = true)) {
            val name = input.dropLast(description.length).trim()
            if (name.isNotBlank()) {
                return RecipeIngredientInput(
                    name = name,
                    quantity = 0.0,
                    unit = description
                )
            }
        }
    }

    // No quantity or descriptive measurement
    return RecipeIngredientInput(
        name = input,
        quantity = 0.0,
        unit = ""
    )
}

