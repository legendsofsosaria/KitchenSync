package ca.gbc.comp3074.group88.kitchensync.utils

import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput
import ca.gbc.comp3074.group88.kitchensync.models.ImportedRecipe
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import java.time.Duration


private fun parseTime(time: String?): Int? {
    if (time.isNullOrBlank()) return null

    return runCatching {
        Duration.parse(time).toMinutes().toInt()
    }.getOrNull()?.takeIf { it > 0 }
}

private fun parseMealType(courses: List<String>): MealType {
    for (course in courses) {
        when (course.trim().lowercase()) {
            "breakfast" -> return MealType.BREAKFAST
            "brunch" -> return MealType.BRUNCH
            "lunch" -> return MealType.LUNCH
            "dinner", "main dish" -> return MealType.DINNER
            "dessert" -> return MealType.DESSERT
            "snack" -> return MealType.SNACK
        }
    }

    return MealType.OTHER
}

private fun parseServings(recipeYield: String?): Int {
    if (recipeYield.isNullOrBlank()) return 1

    val pattern = Regex(
        """^(\d+)\s*(servings?|people|portions?)?$""",
        RegexOption.IGNORE_CASE
    )

    val match = pattern.matchEntire(recipeYield.trim())

    return match?.groupValues?.get(1)
        ?.toIntOrNull()
        ?.takeIf { it > 0 }
        ?: 1
}

fun ImportedRecipe.toRecipe(): Recipe {
    return Recipe(
        name = name,
        imageURI = null,
        cookTime = parseTime(cookTime),
        mealType = parseMealType(courses),
        difficulty = null,
        rating = rating?.takeIf { it in 1..5 },
        servings = parseServings(recipeYield),
        recipeYield = recipeYield,
        calories = null,
        protein = null,
        carbs = null,
        fat = null,
        notes = notes,
        instructions = instructions,
        prepTime = parseTime(prepTime),
        source = source?.trim()?.takeIf { it.isNotBlank() },
        importSourceId = sourceId
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { "html:$it" }
    )
}

private fun isSectionHeading(
    ingredients: List<String>,
    index: Int,
    parsed: RecipeIngredientInput
): Boolean {

    val line = ingredients[index].trim()

    val isFirst = index == 0

    val previousBlank =
        index > 0 && ingredients[index - 1].isBlank()

    val endsWithColon = line.endsWith(":")

    val startsWithCapital =
        line.firstOrNull()?.isUpperCase() == true

    val nextLine = ingredients.getOrNull(index + 1)

    return (isFirst || previousBlank || endsWithColon) &&
            (startsWithCapital || endsWithColon) &&
            parsed.quantity == 0.0 &&
            parsed.unit.isBlank() &&
            !nextLine.isNullOrBlank()
}

fun ImportedRecipe.toRecipeIngredients(): List<RecipeIngredientInput> {

    val result = mutableListOf<RecipeIngredientInput>()

    var currentSection: String? = null

    ingredients.forEachIndexed { index, line ->

        // Skip empty lines
        if (line.isBlank()) return@forEachIndexed

        // Parse the ingredient
        val parsed = parseIngredientLine(line)
            ?: return@forEachIndexed

        // Check whether this line is a section heading
        if (isSectionHeading(ingredients, index, parsed)) {
            currentSection = line.trim().removeSuffix(":").trim()
            return@forEachIndexed
        }

        // Assign the current section to the ingredient
        result.add(
            parsed.copy(
                sectionName = currentSection
            )
        )
    }

    return result
}

fun ImportedRecipe.toTagNames(): List<String> {
    return (courses + categories)
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase() }
}