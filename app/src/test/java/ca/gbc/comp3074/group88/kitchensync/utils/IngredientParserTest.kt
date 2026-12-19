package ca.gbc.comp3074.group88.kitchensync.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.Assert.assertNull

class IngredientParserTest {

    @Test
    fun parseIngredient_attachedUnit() {
        val result = requireNotNull(
            parseIngredientLine("250g All Purpose Flour")
        )

        assertEquals("All Purpose Flour", result.name)
        assertEquals(250.0, result.quantity, 0.001)
        assertEquals("g", result.unit)
    }

    @Test
    fun parseIngredient_unicodeFraction() {
        val result = requireNotNull(
            parseIngredientLine("½ cup Milk")
        )

        assertEquals("Milk", result.name)
        assertEquals(0.5, result.quantity, 0.001)
        assertEquals("cup", result.unit)
    }

    @Test
    fun parseIngredient_mixedUnicodeFraction() {
        val result = requireNotNull(
            parseIngredientLine("1½ cups Flour")
        )

        assertEquals("Flour", result.name)
        assertEquals(1.5, result.quantity, 0.001)
        assertEquals("cups", result.unit)
    }

    @Test
    fun parseIngredient_abbreviatedCup() {
        val result = requireNotNull(
            parseIngredientLine("1c Hot Coffee")
        )

        assertEquals("Hot Coffee", result.name)
        assertEquals(1.0, result.quantity, 0.001)
        assertEquals("c", result.unit)
    }

    @Test
    fun parseIngredient_uppercaseTablespoon() {
        val result = requireNotNull(
            parseIngredientLine("4T Butter")
        )

        assertEquals("Butter", result.name)
        assertEquals(4.0, result.quantity, 0.001)
        assertEquals("tbsp", result.unit)
    }

    @Test
    fun parseIngredient_lowercaseTeaspoon() {
        val result = requireNotNull(
            parseIngredientLine("1t Salt")
        )

        assertEquals("Salt", result.name)
        assertEquals(1.0, result.quantity, 0.001)
        assertEquals("tsp", result.unit)
    }

    @Test
    fun parseIngredient_fractionalTablespoon() {
        val result = requireNotNull(
            parseIngredientLine("1½T Sugar")
        )

        assertEquals("Sugar", result.name)
        assertEquals(1.5, result.quantity, 0.001)
        assertEquals("tbsp", result.unit)
    }

    @Test
    fun parseIngredient_quantityWithoutUnit() {
        val result = requireNotNull(
            parseIngredientLine("2 Eggs")
        )

        assertEquals("Eggs", result.name)
        assertEquals(2.0, result.quantity, 0.001)
        assertEquals("", result.unit)
    }

    @Test
    fun parseIngredient_noQuantity() {
        val result = requireNotNull(
            parseIngredientLine("Fresh Basil")
        )

        assertEquals("Fresh Basil", result.name)
        assertEquals(0.0, result.quantity, 0.001)
        assertEquals("", result.unit)
    }

    @Test
    fun parseIngredient_descriptiveMeasurement() {
        val result = requireNotNull(
            parseIngredientLine("Salt to taste")
        )

        assertEquals("Salt", result.name)
        assertEquals(0.0, result.quantity, 0.001)
        assertEquals("to taste", result.unit)
    }

    @Test
    fun parseIngredient_quantityRange() {
        val result = requireNotNull(
            parseIngredientLine("5-6 c Flour")
        )

        assertEquals("Flour", result.name)
        assertEquals(5.0, result.quantity, 0.001)
        assertEquals(6.0, requireNotNull(result.maxQuantity), 0.001)
        assertEquals("c", result.unit)
    }

    @Test
    fun parseIngredient_rangeWithSpaces() {
        val result = requireNotNull(
            parseIngredientLine("6 - 8 oz Butter")
        )

        assertEquals("Butter", result.name)
        assertEquals(6.0, result.quantity, 0.001)
        assertEquals(8.0, requireNotNull(result.maxQuantity), 0.001)
        assertEquals("oz", result.unit)
    }

    @Test
    fun parseIngredient_fractionalRange() {
        val result = requireNotNull(
            parseIngredientLine("½ to 1 tsp Salt")
        )

        assertEquals("Salt", result.name)
        assertEquals(0.5, result.quantity, 0.001)
        assertEquals(1.0, requireNotNull(result.maxQuantity), 0.001)
        assertEquals("tsp", result.unit)
    }

    @Test
    fun parseIngredient_mixedFractionRange() {
        val result = requireNotNull(
            parseIngredientLine("1½–2 cups Sugar")
        )

        assertEquals("Sugar", result.name)
        assertEquals(1.5, result.quantity, 0.001)
        assertEquals(2.0, requireNotNull(result.maxQuantity), 0.001)
        assertEquals("cups", result.unit)
    }

    @Test
    fun parseIngredient_rangeWithoutUnit() {
        val result = requireNotNull(
            parseIngredientLine("2-3 Eggs")
        )

        assertEquals("Eggs", result.name)
        assertEquals(2.0, result.quantity, 0.001)
        assertEquals(3.0, requireNotNull(result.maxQuantity), 0.001)
        assertEquals("", result.unit)
    }

    @Test
    fun parseIngredient_singleQuantityHasNoMaximum() {
        val result = requireNotNull(
            parseIngredientLine("250g Flour")
        )

        assertEquals(250.0, result.quantity, 0.001)
        assertNull(result.maxQuantity)
    }

    @Test
    fun parseIngredient_rangeWithAdditionalWeight() {
        val result = requireNotNull(
            parseIngredientLine("5-6 c All Purpose Flour (625-750g)")
        )

        assertEquals("All Purpose Flour (625-750 g)", result.name)
        assertEquals(5.0, result.quantity, 0.001)
        assertEquals(6.0, requireNotNull(result.maxQuantity), 0.001)
        assertEquals("c", result.unit)
    }

    @Test
    fun parseIngredient_poundSymbol() {
        val result = requireNotNull(
            parseIngredientLine("2# Ground Beef")
        )

        assertEquals("Ground Beef", result.name)
        assertEquals(2.0, result.quantity, 0.001)
        assertEquals("lb", result.unit)
    }

    @Test
    fun parseIngredient_packagedCan() {
        val result = requireNotNull(
            parseIngredientLine(
                "1 15 oz. can black beans, drained and rinsed"
            )
        )

        assertEquals(
            "black beans, drained and rinsed (15 oz)",
            result.name
        )
        assertEquals(1.0, result.quantity, 0.001)
        assertEquals("can", result.unit)
    }

    @Test
    fun parseIngredient_multiplePackages() {
        val result = requireNotNull(
            parseIngredientLine("2 500g packages Pasta")
        )

        assertEquals("Pasta (500 g)", result.name)
        assertEquals(2.0, result.quantity, 0.001)
        assertEquals("packages", result.unit)
    }

    @Test
    fun parseIngredient_pinchOfSaltShorthand() {
        val result = requireNotNull(
            parseIngredientLine("POS")
        )

        assertEquals("Salt", result.name)
        assertEquals(1.0, result.quantity, 0.001)
        assertEquals("pinch", result.unit)
    }

    @Test
    fun parseIngredient_toTasteShorthand() {
        val result = requireNotNull(
            parseIngredientLine("Creole Seasoning tt")
        )

        assertEquals("Creole Seasoning", result.name)
        assertEquals(0.0, result.quantity, 0.001)
        assertEquals("to taste", result.unit)
    }

    @Test
    fun parseIngredient_toTasteShorthandWithPeriod() {
        val result = requireNotNull(
            parseIngredientLine("Salt & pepper tt.")
        )

        assertEquals("Salt & pepper", result.name)
        assertEquals("to taste", result.unit)
    }

    @Test
    fun parseIngredient_informalMeasurement() {
        val result = requireNotNull(
            parseIngredientLine("dash cayenne")
        )

        assertEquals("cayenne", result.name)
        assertEquals(1.0, result.quantity, 0.001)
        assertEquals("dash", result.unit)
    }
}