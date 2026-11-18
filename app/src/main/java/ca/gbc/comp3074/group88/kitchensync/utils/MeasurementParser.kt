package ca.gbc.comp3074.group88.kitchensync.utils

data class ParsedMeasurement(
    val quantity: Double,
    val unit: String
)

fun parseMeasurement(measurement: String?): ParsedMeasurement {
    val input = measurement?.trim().orEmpty() // remove whitespace

    // if the input is empty, return a default result
    if (input.isBlank()) {
        return ParsedMeasurement(0.0, "")
    }

    // look for inputs like 1 1/2, 1/2, 2, 2.5, etc
    val quantityPattern = Regex(
        """^(\d+\s+\d+/\d+|\d+/\d+|\d+(?:\.\d+)?)"""
    )

    // look for a match
    val match = quantityPattern.find(input)

    // if there isn't one, we probably got something input like to taste, a dash or a pinch
    if (match == null)
    {
        return ParsedMeasurement(quantity = 0.0, unit = input)
    }
    else
    {
        // Extract and convert the quantity
        val quantityText = match.value.trim()
        val quantity = if (quantityText.contains(" ") && quantityText.contains("/")) {
            val parts = quantityText.split(" ", limit = 2)
            val whole = parts[0].toDoubleOrNull() ?: 0.0
            val fraction = parseQuantity(parts[1]) ?: 0.0

            whole + fraction
        } else {
            parseQuantity(quantityText) ?: 0.0
        }
        val unit = input.removePrefix(match.value).trim()

        // return the parsed quantity and unit in one object
        return ParsedMeasurement(
            quantity = quantity,
            unit = unit
        )
    }
}
private fun parseQuantity(value: String): Double? {
    // If no slash, assume it's a regular number
    if (!value.contains("/")) {
        return value.toDoubleOrNull()
    }

    // If there's a slash, we are dealing w/ a fraction. split the numerator and denominator
    val parts = value.split("/")
    if (parts.size != 2) return null

    // Convert each part to a double
    val numerator = parts[0].toDoubleOrNull() ?: return null
    val denominator = parts[1].toDoubleOrNull() ?: return null

    // make sure we don't divide by 0
    if (denominator == 0.0) return null

    // perform the division and return the double
    return numerator / denominator
}