package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ca.gbc.comp3074.group88.kitchensync.models.CollectionRecipe
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import kotlinx.coroutines.flow.Flow

// handles links between recipes and collections
@Dao
interface CollectionRecipeDAO {

    // adds a recipe to a collection
    // if already there, nothing happens
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addRecipeToCollection(collectionRecipe: CollectionRecipe)

    // removes a recipe from a collection
    // the recipe itself is not deleted
    @Query("DELETE FROM collection_recipes WHERE collectionID = :collectionID AND recipeID = :recipeID")
    suspend fun removeRecipeFromCollection(collectionID: Int, recipeID: Int)

    // gets all the recipes in a collection and updates automatically when they change
    @Query(
        """
        SELECT recipes.* FROM recipes
        INNER JOIN collection_recipes ON recipes.recipeID = collection_recipes.recipeID
        WHERE collection_recipes.collectionID = :collectionID
        ORDER BY recipes.name
        """
    )
    fun getRecipesInCollection(collectionID: Int): Flow<List<Recipe>>
}