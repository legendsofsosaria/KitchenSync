package ca.gbc.comp3074.group88.kitchensync.utils

import android.content.Context
import android.content.Intent
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientDetails

fun shareRecipe(context: Context, recipe: Recipe, ingredients: List<RecipeIngredientDetails>) {
    val recipeText = buildString {
        append("Recipe: ${recipe.name}\n")
        appendLine()

        append("Cook Time: ${recipe.cookTime} min\n")
        append("Meal Type: ${recipe.mealType.name.lowercase().replaceFirstChar { it.uppercase() }}\n")
        append("Difficulty: ${recipe.difficulty}\n")
        append("Servings: ${recipe.servings}\n")
        appendLine()

        append("Nutrition:\n")
        append("Calories: ${recipe.calories}\n")
        append("Protein: ${recipe.protein}\n")
        append("Carbs: ${recipe.carbs}\n")
        append("Fat: ${recipe.fat}\n")
        appendLine()

        append("Ingredients:\n")
        ingredients.forEach { item ->
            val unit = item.unit?.let { " $it" } ?: ""
            val quantity = item.quantity.toString()
                .removeSuffix(".0")
            appendLine("• ${quantity}$unit ${item.ingredient.name}")
        }
        appendLine()
        append("Instructions:\n")
        append(recipe.instructions.orEmpty())
        appendLine()
        appendLine()
        append("Notes:\n")
        append(recipe.notes.orEmpty())
        appendLine()
        appendLine()
        append("Shared using KitchenSync")
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Recipe: ${recipe.name}")
        putExtra(Intent.EXTRA_TEXT, recipeText)
    }

    val chooser = Intent.createChooser(
        sendIntent,
        "Share Recipe"
    )

    context.startActivity(
        chooser
    )
}