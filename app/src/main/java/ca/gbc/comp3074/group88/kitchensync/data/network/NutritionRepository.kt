package ca.gbc.comp3074.group88.kitchensync.data.network

import android.content.Context
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.CnfFoodDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
            val nutrients = api.getNutrients(foodCode)
            val scale = grams / 100.0
            fun per100(id: Int): Double = nutrients.firstOrNull { it.nutrientId == id }?.value ?: 0.0
            NutritionInfo(
                calories = (per100(208) * scale).roundToInt(),
                protein = (per100(203) * scale).roundToInt(),
                carbs = (per100(205) * scale).roundToInt(),
                fat = (per100(204) * scale).roundToInt()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun toGrams(foodCode: Int, quantity: Double, unit: String): Double? {
        val u = unit.lowercase().trim()
        when (u) {
            "g", "gram", "grams" -> return quantity
            "kg" -> return quantity * 1000
            "oz" -> return quantity * 28.35
            "lb", "lbs" -> return quantity * 453.6
        }
        val ml = when (u) {
            "ml" -> quantity
            "l" -> quantity * 1000
            "tsp", "teaspoon" -> quantity * 5
            "tbsp", "tablespoon" -> quantity * 15
            "cup", "cups" -> quantity * 250
            else -> return null
        }
        val mlRegex = Regex("^(\\d+(\\.\\d+)?)\\s*ml$", RegexOption.IGNORE_CASE)
        var gramsPerMl = 1.0
        for (serving in api.getServings(foodCode)) {
            val match = mlRegex.find(serving.measureName.trim()) ?: continue
            val measureMl = match.groupValues[1].toDouble()
            if (serving.factor > 0 && measureMl > 0) {
                gramsPerMl = serving.factor * 100 / measureMl
                break
            }
        }
        return ml * gramsPerMl
    }
}