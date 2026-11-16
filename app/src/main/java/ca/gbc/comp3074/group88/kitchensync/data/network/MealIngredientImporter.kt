package ca.gbc.comp3074.group88.kitchensync.data.network

import androidx.room.withTransaction
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput

class MealIngredientImporter(
    private val database: AppDatabase
) {
    private val ingredientDAO = database.ingredientDao()
    private val recipeIngredientDAO = database.recipeIngredientDao()

    suspend fun importIngredients(
        recipeID: Int,
        ingredients: List<RecipeIngredientInput>
    ) {
        database.withTransaction {
            for (ingredientInput in ingredients) {

                // Check whether this ingredient already exists
                val existingIngredient =
                    ingredientDAO.getIngredientByName(ingredientInput.name)

                // Reuse the existing ID, or insert a new ingredient
                val ingredientID = if (existingIngredient != null) {
                    existingIngredient.ingredientID
                } else {
                    ingredientDAO.insertIngredient(
                        Ingredient(
                            name = ingredientInput.name,
                            caloriesPerServing = null,
                            proteinPerServing = null,
                            carbsPerServing = null,
                            fatPerServing = null
                        )
                    ).toInt()
                }

                // Link the ingredient to the recipe
                recipeIngredientDAO.addRecipeIngredient(
                    RecipeIngredient(
                        recipeID = recipeID,
                        ingredientID = ingredientID,
                        quantity = ingredientInput.quantity,
                        unit = ingredientInput.unit
                    )
                )
            }
        }
    }
}