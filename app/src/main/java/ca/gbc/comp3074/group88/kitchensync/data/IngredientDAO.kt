package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientDAO {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertIngredient(ingredient: Ingredient): Long

    @Update
    suspend fun updateIngredient(ingredient: Ingredient)

    @Delete
    suspend fun deleteIngredient(ingredient: Ingredient)

    @Query("DELETE FROM ingredients WHERE recipeID = :recipeID")
    suspend fun deleteIngredientsByRecipeID(recipeID: Int)

    @Query("SELECT * FROM ingredients")
    fun getAllIngredients(): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE recipeID = :recipeID")
    fun getIngredientsByRecipeID(recipeID: Int): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE name LIKE '%' || :ingredientName || '%'")
    fun getIngredientsByName(ingredientName: String): Flow<List<Ingredient>>
}