package ca.gbc.comp3074.group88.kitchensync.utils

import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput

private val unicodeFractions = mapOf(
    '½' to "1/2",
    '⅓' to "1/3",
    '⅔' to "2/3",
    '¼' to "1/4",
    '¾' to "3/4",
    '⅕' to "1/5",
    '⅖' to "2/5",
    '⅗' to "3/5",
    '⅘' to "4/5",
    '⅛' to "1/8",
    '⅜' to "3/8",
    '⅝' to "5/8",
    '⅞' to "7/8"
)

private fun normalizeIngredientLine(line: String): String {
    var normalized = line.trim()

    // Expand common culinary shorthand
    if (normalized.equals("POS", ignoreCase = true)) {
        normalized = "Pinch of Salt"
    }

// Convert tt or tt. into "to taste"
    normalized = normalized.replace(
        Regex("""(?i)\btt\.?$"""),
        "to taste"
    )

    // Convert the pound symbol into a standard measurement
    normalized = normalized.replace(
        Regex("""^(\d+(?:\.\d+)?)\s*#\s*"""),
        "$1 lb "
    )

    // Convert Unicode fractions into regular fractions
    unicodeFractions.forEach { (symbol, fraction) ->
        normalized = normalized.replace(
            symbol.toString(),
            " $fraction "
        )
    }

    // Separate quantities from attached measurement units
    normalized = normalized.replace(
        Regex("""(?<=\d)(?=[a-zA-Z])"""),
        " "
    )

    // Remove extra whitespace
    normalized = normalized.replace(
        Regex("""\s+"""),
        " "
    ).trim()

    // Expand case-sensitive measurement abbreviations
    normalized = normalized.replace(
        Regex("""^(\d+(?:\s+\d+/\d+|/\d+|\.\d+)?)\s+T(?=\s|$)"""),
        "$1 tbsp"
    )

    normalized = normalized.replace(
        Regex("""^(\d+(?:\s+\d+/\d+|/\d+|\.\d+)?)\s+t(?=\s|$)"""),
        "$1 tsp"
    )

    // Normalize packaged ingredient measurements
    val packagePattern = Regex(
        """^(\d+)\s+(\d+(?:\.\d+)?)\s*(oz|g|kg|ml|lb)\.?\s+(cans?|packages?)\s+(.+)$""",
        RegexOption.IGNORE_CASE
    )

    normalized = normalized.replace(packagePattern) { match ->
        val quantity = match.groupValues[1]
        val packageSize = match.groupValues[2]
        val measurement = match.groupValues[3]
        val packageType = match.groupValues[4]
        val name = match.groupValues[5]

        "$quantity $packageType $name ($packageSize $measurement)"
    }

    return normalized
}

private const val QUANTITY_PATTERN =
    """(?:\d+\s+\d+/\d+|\d+/\d+|\d+(?:\.\d+)?)"""

private val rangePattern = Regex(
    """^($QUANTITY_PATTERN)\s*(?:-|–|—|to)\s*($QUANTITY_PATTERN)\s+(.+)$""",
    RegexOption.IGNORE_CASE
)

fun parseIngredientLine(line: String): RecipeIngredientInput? {
    val input = normalizeIngredientLine(line)

    if (input.isBlank()) return null

    // Check whether the ingredient contains a quantity range
    val rangeMatch = rangePattern.matchEntire(input)

    if (rangeMatch != null) {
        val minText = rangeMatch.groupValues[1]
        val maxText = rangeMatch.groupValues[2]
        val remainder = rangeMatch.groupValues[3]

        // Convert quantities into numerical values
        val minQuantity = parseMeasurement(minText).quantity
        val maxQuantity = parseMeasurement(maxText).quantity

        // Preserve invalid ranges for manual review
        if (minQuantity <= 0 || maxQuantity < minQuantity) {
            return RecipeIngredientInput(
                name = line.trim(),
                quantity = 0.0,
                unit = ""
            )
        }

        // Reuse existing ingredient parsing logic
        val ingredient = parseSingleIngredient(
            "$minText $remainder"
        ) ?: return null

        return ingredient.copy(
            quantity = minQuantity,
            maxQuantity = maxQuantity
        )
    }

    // Process ingredients without quantity ranges
    return parseSingleIngredient(input)
}

private fun parseSingleIngredient(line: String): RecipeIngredientInput? {
    val input = normalizeIngredientLine(line)
    if (input.isBlank()) return null

    // Handle informal measurements without numerical quantities
    val informalPattern = Regex(
        """^(pinch|dash|handful|splash|drizzle)(?:\s+of)?\s+(.+)$""",
        RegexOption.IGNORE_CASE
    )

    val informalMatch = informalPattern.matchEntire(input)

    if (informalMatch != null) {
        return RecipeIngredientInput(
            name = informalMatch.groupValues[2],
            quantity = 1.0,
            unit = informalMatch.groupValues[1].lowercase()
        )
    }

    // Common cooking measurement units
    val units = setOf(
        "cup", "cups", "c",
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
        "sprig", "sprigs",
        "bag", "bags",
        "jar", "jars",
        "box", "boxes",
        "bottle", "bottles",
        "carton", "cartons",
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

        if (unitIndex >= 0) {
            val unitText = words[unitIndex].trim(',', '.')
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

        // Handle quantities without measurement units
        if (remainder.isNotBlank() &&
            !remainder.startsWith("-") &&
            !remainder.startsWith("–") &&
            !remainder.startsWith("to ", ignoreCase = true)
        ) {
            val parsedQuantity = parseMeasurement(quantityText)

            return RecipeIngredientInput(
                name = remainder,
                quantity = parsedQuantity.quantity,
                unit = ""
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

