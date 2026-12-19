package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientDetails
import kotlinx.coroutines.flow.Flow

// Handles links between recipes and ingredients
@Dao
interface RecipeIngredientDAO {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addRecipeIngredient(
        recipeIngredient: RecipeIngredient
    ): Long

    // Update an individual ingredient entry
    @Update
    suspend fun updateRecipeIngredient(
        recipeIngredient: RecipeIngredient
    )

    // Remove an ingredient from a recipe
    @Query("DELETE FROM recipe_ingredients " +
            "WHERE recipeID = :recipeID AND ingredientID = :ingredientID")
    suspend fun removeRecipeIngredient(recipeID: Int, ingredientID: Int)

    // Remove all ingredients from a recipe
    // Remove an individual ingredient entry
    @Query("""
    DELETE FROM recipe_ingredients
    WHERE recipeIngredientID = :recipeIngredientID
""")
    suspend fun removeRecipeIngredient(
        recipeIngredientID: Int
    )

    // Remove all ingredient entries for a recipe
    @Query("""
    DELETE FROM recipe_ingredients
    WHERE recipeID = :recipeID
""")
    suspend fun removeAllRecipeIngredients(recipeID: Int)

    // Get all ingredients for a recipe
    // Get all ingredients for a recipe in their specified order
    @Transaction
    @Query("""
    SELECT
        ingredients.*,
        recipe_ingredients.recipeIngredientID,
        recipe_ingredients.quantity,
        recipe_ingredients.maxQuantity,
        recipe_ingredients.unit,
        recipe_ingredients.sectionName,
        recipe_ingredients.sortOrder
    FROM ingredients
    INNER JOIN recipe_ingredients
        ON ingredients.ingredientID = recipe_ingredients.ingredientID
    WHERE recipe_ingredients.recipeID = :recipeID
    ORDER BY
        recipe_ingredients.sortOrder ASC,
        recipe_ingredients.recipeIngredientID ASC
""")
    fun getRecipeIngredients(
        recipeID: Int
    ): Flow<List<RecipeIngredientDetails>>

    // Get all recipes for an ingredient (??? not sure if we are going to use this or not)
    // Get all unique recipes containing an ingredient
    @Transaction
    @Query("""
    SELECT DISTINCT recipes.*
    FROM recipes
    INNER JOIN recipe_ingredients
        ON recipes.recipeID = recipe_ingredients.recipeID
    WHERE recipe_ingredients.ingredientID = :ingredientID
    ORDER BY recipes.name
""")
    fun getRecipesForIngredient(
        ingredientID: Int
    ): Flow<List<Recipe>>
}