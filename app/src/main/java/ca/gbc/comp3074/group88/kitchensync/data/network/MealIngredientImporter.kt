package ca.gbc.comp3074.group88.kitchensync.data.network

import androidx.room.withTransaction
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealDto
import ca.gbc.comp3074.group88.kitchensync.data.network.mapper.toIngredients
import ca.gbc.comp3074.group88.kitchensync.data.network.mapper.toRecipe
import ca.gbc.comp3074.group88.kitchensync.data.network.mapper.toRecipeIngredientInput
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput
import kotlin.collections.map

class MealIngredientImporter(
    private val database: AppDatabase
) {
    private val ingredientDAO = database.ingredientDao()
    private val recipeDAO = database.recipeDao()
    private val recipeIngredientDAO = database.recipeIngredientDao()

    suspend fun importRecipe(
        meal: MealDto,
        mealType: MealType,
        servings: Int
    ): Long {
        return database.withTransaction {
            val existingRecipe = recipeDAO.getRecipeByMealDbID(meal.id)

            // Check if the recipe already exists in the database
            if (existingRecipe != null) {
                return@withTransaction existingRecipe.recipeID.toLong()
            }

            // Convert API response into our Recipe entity
            val recipe = meal.toRecipe(mealType, servings)

            // Insert recipe and get its generated ID
            val recipeID = recipeDAO.insertRecipe(recipe)

            // Convert and import ingredients
            val ingredients = meal.toIngredients()
                .map {
                    it.toRecipeIngredientInput()
                }

            importIngredients(recipeID.toInt(), ingredients)

            recipeID
        }
    }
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