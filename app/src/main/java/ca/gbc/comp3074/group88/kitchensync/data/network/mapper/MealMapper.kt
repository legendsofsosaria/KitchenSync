package ca.gbc.comp3074.group88.kitchensync.data.network.mapper

import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealDto
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealIngredientDto
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput
import ca.gbc.comp3074.group88.kitchensync.utils.parseMeasurement
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe

fun MealDto.toIngredients(): List<MealIngredientDto> {
    val ingredientNames = listOf(
        ingredient1, ingredient2, ingredient3, ingredient4, ingredient5,
        ingredient6, ingredient7, ingredient8, ingredient9, ingredient10,
        ingredient11, ingredient12, ingredient13, ingredient14, ingredient15,
        ingredient16, ingredient17, ingredient18, ingredient19, ingredient20
    )

    val measurements = listOf(
        measure1, measure2, measure3, measure4, measure5,
        measure6, measure7, measure8, measure9, measure10,
        measure11, measure12, measure13, measure14, measure15,
        measure16, measure17, measure18, measure19, measure20
    )

    // Build list of ingredients w/ their corresponding measurements to use for the API call
    return buildList {
        for (i in ingredientNames.indices) {
            val name = ingredientNames[i]?.trim() // Only trim if ingredient isn't null

            // Skip empty or null ingredient slots
            if (!name.isNullOrEmpty()) {
                val measurement = measurements[i]?.trim().orEmpty() // gets corresponding measurement. if null, use empty string

                // Add the ingredient and its corresponding measurement to the list
                add(
                    MealIngredientDto(
                        name = name,
                        measurement = measurement
                    )
                )
            }
        }
    }
}
fun MealIngredientDto.toRecipeIngredientInput(): RecipeIngredientInput {
    val parsedMeasurement = parseMeasurement(measurement)

    return RecipeIngredientInput(
        name = name,
        quantity = parsedMeasurement.quantity,
        unit = parsedMeasurement.unit
    )
}

fun MealDto.toRecipe(
    mealType: MealType,
    servings: Int
): Recipe {
    return Recipe(mealDbID = id,
        name = name,
        imageURI = imageURI,
        cookTime = null,
        mealType = mealType,
        difficulty = null,
        servings = servings,
        calories = null,
        protein = null,
        carbs = null,
        fat = null,
        instructions = instructions)
}