package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDAO {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRecipe(recipe: Recipe) : Long

    @Update
    suspend fun updateRecipe(recipe: Recipe)

    @Delete
    suspend fun deleteRecipe(recipe: Recipe)

    @Query("SELECT * FROM recipes")
    fun getAllRecipes(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE recipeID = :recipeID")
    fun getRecipeByID(recipeID: Int): Flow<Recipe?>

    // Allow user to search for partial matches when we are searching for recipe names
    @Query("SELECT * FROM recipes WHERE name LIKE '%' || :recipeName || '%'")
    fun getRecipeByName(recipeName: String): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE mealType = :mealType")
    fun getRecipesByMealType(mealType: String): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE mealDbID = :mealDbID LIMIT 1")
    suspend fun getRecipeByMealDbID(mealDbID: String): Recipe?

    // Check whether a recipe has already been imported
    @Query("""
    SELECT EXISTS(
        SELECT 1 FROM recipes
        WHERE importSourceId = :importSourceId
    )
""")
    suspend fun recipeExistsByImportSourceId(
        importSourceId: String
    ): Boolean

    @Query("UPDATE recipes SET rating = :rating WHERE recipeID = :recipeID")
    suspend fun updateRecipeRating(recipeID: Int, rating: Int?)

    @Query("UPDATE recipes SET imageURI = :imageURI WHERE recipeID = :recipeID")
    suspend fun updateRecipeImage(recipeID: Int, imageURI: String?)
}