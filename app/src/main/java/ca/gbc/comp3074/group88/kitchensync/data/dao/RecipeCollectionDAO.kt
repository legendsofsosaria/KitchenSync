package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeCollectionDAO {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCollection(recipeCollection: RecipeCollection) : Long

    @Delete
    suspend fun deleteRecipeCollection(recipeCollection: RecipeCollection)

    @Query("SELECT * FROM recipe_collections")
    fun getAllRecipeCollections(): Flow<List<RecipeCollection>>

    @Query("SELECT * FROM recipe_collections WHERE name LIKE '%' || :collectionName || '%'")
    fun getRecipeCollectionByName(collectionName: String): Flow<List<RecipeCollection>>

    @Query("SELECT * FROM recipe_collections WHERE collectionID = :collectionID")
    fun getRecipeCollectionByID(collectionID: Int): Flow<RecipeCollection?>

    @Query("""
    UPDATE recipe_collections
    SET name = :name, tag = :tag, imageURI = :imageURI
    WHERE collectionID = :collectionID
""")
    suspend fun updateRecipeCollection(
        collectionID: Int,
        name: String,
        tag: String?,
        imageURI: String?
    )
}