package ca.gbc.comp3074.group88.kitchensync.data.network

import android.content.Context
import android.util.Log
import android.util.Log.e
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.CnfFoodDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

data class NutritionInfo(
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)
class NutritionRepository(
    context: Context,
    private val api: NutritionApiService = MealRetrofitInstance.NutritionRetrofitInstance.api
) {
    private val appContext = context.applicationContext
    private var foods: List<CnfFoodDto>? = null
    private var nutritionValues: Map<String, List<Double>>? = null

    private suspend fun loadNutritionValues(): Map<String, List<Double>> =
        withContext(Dispatchers.IO) {
            nutritionValues?.let { return@withContext it }

            val json = appContext.assets
                .open("cnf_nutrition.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object :
                TypeToken<Map<String, List<Double>>>() {}.type

            val values: Map<String, List<Double>> =
                Gson().fromJson(json, type)

            nutritionValues = values
            values
        }

    private var volumeDensities: Map<String, Double>? = null

    private suspend fun loadVolumeDensities(): Map<String, Double> =
        withContext(Dispatchers.IO) {
            volumeDensities?.let { return@withContext it }

            val json = appContext.assets
                .open("cnf_volume_conversions.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<Map<String, Double>>() {}.type

            val values: Map<String, Double> = Gson().fromJson(json, type)
            volumeDensities = values
            values
        }

    private val skipWords = setOf(
        "chopped", "sliced", "diced", "minced", "finely",
        "fresh", "large", "small", "medium", "of", "a", "the"
    )

    private fun loadFoods(): List<CnfFoodDto> {
        foods?.let { return it }
        val json = appContext.assets.open("cnf_foods.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<CnfFoodDto>>() {}.type
        val list: List<CnfFoodDto> = Gson().fromJson(json, type)
        foods = list
        return list
    }

    private fun singular(word: String): String {
        if (word.length > 4 && word.endsWith("oes")) return word.dropLast(2)
        if (word.length > 3 && word.endsWith("s")) return word.dropLast(1)
        return word
    }

    suspend fun searchFoods(query: String): List<CnfFoodDto> = withContext(Dispatchers.Default) {
        val words = query.lowercase()
            .split(" ", ",")
            .map { it.trim() }
            .filter { it.length > 1 && it !in skipWords }
            .map { singular(it) }
        if (words.isEmpty()) return@withContext emptyList()
        loadFoods()
            .filter { food ->
                val text = food.description.lowercase()
                words.all { text.contains(it) }
            }
            .sortedBy { it.description.length }
            .take(20)
    }

    // returns null when the unit is not supported or something fails
    suspend fun getNutrition(foodCode: Int, quantity: Double, unit: String): NutritionInfo? {
        return try {
            val grams = toGrams(foodCode, quantity, unit) ?: return null
            val scale = grams / 100.0

            // Try the Health Canada API first.
            val apiValues = try {
                withTimeout(3.seconds) {
                    val nutrients = api.getNutrients(foodCode)

                    if (nutrients.isEmpty()) {
                        null
                    } else {
                        fun per100(id: Int): Double? =
                            nutrients.firstOrNull {
                                it.nutrientId == id
                            }?.value

                        val calories = per100(208)
                        val protein = per100(203)
                        val carbs = per100(205)
                        val fat = per100(204)

                        if (
                            calories != null &&
                            protein != null &&
                            carbs != null &&
                            fat != null
                        ) {
                            listOf(calories, protein, carbs, fat)
                        } else {
                            null
                        }
                    }
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                null
            } catch (e: Exception) {
                android.util.Log.w(
                    "NutritionAPI",
                    "API failed for food $foodCode; using local data",
                    e
                )
                null
            }

            // Fall back to JSON if API fails
            val values = apiValues
                ?: loadNutritionValues()[foodCode.toString()]
                ?: return null

            if (values.size < 4) return null

            NutritionInfo(
                calories = (values[0] * scale).roundToInt(),
                protein = (values[1] * scale).roundToInt(),
                carbs = (values[2] * scale).roundToInt(),
                fat = (values[3] * scale).roundToInt()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e(
                "NutritionAPI",
                "Nutrition lookup failed",
                e
            )
            null
        }
    }

    private suspend fun toGrams(
        foodCode: Int,
        quantity: Double,
        unit: String
    ): Double? {
        if (!quantity.isFinite() || quantity <= 0.0) return null

        val u = unit.lowercase().trim()

        // Weight units need no food-specific conversion
        when (u) {
            "g", "gram", "grams" -> return quantity
            "kg" -> return quantity * 1000
            "oz" -> return quantity * 28.35
            "lb", "lbs" -> return quantity * 453.6
        }

        // Convert volume units to ml
        val ml = when (u) {
            "ml" -> quantity
            "l" -> quantity * 1000
            "tsp", "teaspoon", "teaspoons" -> quantity * 5
            "tbsp", "tablespoon", "tablespoons" -> quantity * 15
            "cup", "cups" -> quantity * 250
            else -> return null
        }

        // Look up food's weight per ml locally
        val gramsPerMl = loadVolumeDensities()[foodCode.toString()]
            ?: return null

        return ml * gramsPerMl
    }

}