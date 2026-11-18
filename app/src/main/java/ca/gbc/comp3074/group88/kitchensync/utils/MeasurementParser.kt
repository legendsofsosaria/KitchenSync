
package ca.gbc.comp3074.group88.kitchensync.utils

data class ParsedMeasurement(
    val quantity: Double,
    val unit: String
)

fun parseMeasurement(measurement: String?): ParsedMeasurement {
    val input = measurement?.trim().orEmpty()

    // If the input is empty, return a default result
    if (input.isBlank()) {
        return ParsedMeasurement(0.0, "")
    }

    // Match whole numbers, decimals, fractions, and mixed fractions
    val quantityPattern = Regex(
        """^(\d+\s+\d+/\d+|\d+/\d+|\d+(?:\.\d+)?)(?=\s|$)"""
    )

    val match = quantityPattern.find(input) ?: return ParsedMeasurement(
        quantity = 0.0,
        unit = input
    )

    // If no numeric quantity exists, preserve the measurement as the unit

    // Extract and convert the quantity
    val quantityText = match.value.trim()

    val quantity = if (quantityText.contains(" ") && quantityText.contains("/")) {
        val parts = quantityText.split(Regex("\\s+"), limit = 2)
        val whole = parts[0].toDoubleOrNull() ?: 0.0
        val fraction = parseQuantity(parts[1]) ?: 0.0

        whole + fraction
    } else {
        parseQuantity(quantityText) ?: 0.0
    }

    // Everything after the quantity is the measurement unit
    val unit = input.substring(match.range.last + 1).trim()

    return ParsedMeasurement(
        quantity = quantity,
        unit = unit
    )
}

private fun parseQuantity(value: String): Double? {
    // If no slash, assume it's a regular number
    if (!value.contains("/")) {
        return value.toDoubleOrNull()
    }

    // Split the numerator and denominator
    val parts = value.split("/")
    if (parts.size != 2) return null

    val numerator = parts[0].toDoubleOrNull() ?: return null
    val denominator = parts[1].toDoubleOrNull() ?: return null

    // Prevent division by zero
    if (denominator == 0.0) return null

    return numerator / denominator
}
