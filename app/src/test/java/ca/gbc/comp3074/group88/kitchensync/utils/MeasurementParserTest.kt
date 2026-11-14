package ca.gbc.comp3074.group88.kitchensync.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class MeasurementParserTest {

    @Test
    fun `parse whole number measurement`() {
        val result = parseMeasurement("2 cups")

        assertEquals(2.0, result.quantity, 0.001)
        assertEquals("cups", result.unit)
    }

    @Test
    fun `parse fraction measurement`() {
        val result = parseMeasurement("1/2 tsp")

        assertEquals(0.5, result.quantity, 0.001)
        assertEquals("tsp", result.unit)
    }

    @Test
    fun `parse mixed fraction measurement`() {
        val result = parseMeasurement("1 1/2 cups")

        assertEquals(1.5, result.quantity, 0.001)
        assertEquals("cups", result.unit)
    }

    @Test
    fun `parse measurement without quantity`() {
        val result = parseMeasurement("to taste")

        assertEquals(0.0, result.quantity, 0.001)
        assertEquals("to taste", result.unit)
    }

    @Test
    fun `parse measurement without space`() {
        val result = parseMeasurement("500g")

        assertEquals(500.0, result.quantity, 0.001)
        assertEquals("g", result.unit)
    }
}