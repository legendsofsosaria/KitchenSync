package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientDetails
import kotlinx.coroutines.flow.Flow

// Handles links between recipes and ingredients
@Dao
interface RecipeIngredientDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addRecipeIngredient(recipeIngredient: RecipeIngredient)

    // Update the quantity and unit of an ingredient in a recipe
    @Query("""
        UPDATE recipe_ingredients
        SET quantity = :quantity, unit = :unit
        WHERE recipeID = :recipeID AND ingredientID = :ingredientID
    """)
    suspend fun updateRecipeIngredient(
        recipeID: Int,
        ingredientID: Int,
        quantity: Double,
        unit: String?)

    // Remove an ingredient from a recipe
    @Query("DELETE FROM recipe_ingredients " +
            "WHERE recipeID = :recipeID AND ingredientID = :ingredientID")
    suspend fun removeRecipeIngredient(recipeID: Int, ingredientID: Int)

    // Remove all ingredients from a recipe
    @Query("DELETE FROM recipe_ingredients WHERE recipeID = :recipeID")
    suspend fun removeAllRecipeIngredients(recipeID: Int)

    // Get all ingredients for a recipe
    @Transaction
    @Query("""
        SELECT ingredients.*, recipe_ingredients.quantity, recipe_ingredients.unit
        FROM ingredients
        INNER JOIN recipe_ingredients
        ON ingredients.ingredientID = recipe_ingredients.ingredientID
        WHERE recipe_ingredients.recipeID = :recipeID
        ORDER BY ingredients.name
    """)
    fun getRecipeIngredients(recipeID: Int): Flow<List<RecipeIngredientDetails>>

    // Get all recipes for an ingredient (??? not sure if we are going to use this or not)
    @Query("""
        SELECT recipes.*
        FROM recipes
        INNER JOIN recipe_ingredients
        ON recipes.recipeID = recipe_ingredients.recipeID
        WHERE recipe_ingredients.ingredientID = :ingredientID
        ORDER BY recipes.name
    """)
    fun getRecipesForIngredient(ingredientID: Int): Flow<List<Recipe>>
}