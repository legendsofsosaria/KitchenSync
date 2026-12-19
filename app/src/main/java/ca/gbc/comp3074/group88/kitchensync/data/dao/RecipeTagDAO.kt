package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeTag
import ca.gbc.comp3074.group88.kitchensync.models.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeTagDAO {

    // Assign a tag to a recipe
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addRecipeTag(recipeTag: RecipeTag)

    // Assign multiple tags to a recipe
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addRecipeTags(recipeTags: List<RecipeTag>)

    // Remove a specific tag from a recipe
    @Query("""
        DELETE FROM recipe_tags
        WHERE recipeID = :recipeID
        AND tagID = :tagID
    """)
    suspend fun removeRecipeTag(
        recipeID: Int,
        tagID: Int
    )

    // Remove all tags from a recipe
    @Query("""
        DELETE FROM recipe_tags
        WHERE recipeID = :recipeID
    """)
    suspend fun removeAllRecipeTags(recipeID: Int)

    // Get all tags assigned to a recipe
    @Query("""
        SELECT tags.*
        FROM tags
        INNER JOIN recipe_tags
            ON tags.tagID = recipe_tags.tagID
        WHERE recipe_tags.recipeID = :recipeID
        ORDER BY tags.tagName ASC
    """)
    fun getTagsForRecipe(recipeID: Int): Flow<List<Tag>>

    // Get all recipes assigned to a specific tag
    @Query("""
        SELECT recipes.*
        FROM recipes
        INNER JOIN recipe_tags
            ON recipes.recipeID = recipe_tags.recipeID
        WHERE recipe_tags.tagID = :tagID
        ORDER BY recipes.name ASC
    """)
    fun getRecipesForTag(tagID: Int): Flow<List<Recipe>>

    // Get recipes containing at least one selected tag
    @Query("""
    SELECT DISTINCT recipes.*
    FROM recipes
    INNER JOIN recipe_tags
        ON recipes.recipeID = recipe_tags.recipeID
    WHERE recipe_tags.tagID IN (:tagIDs)
    ORDER BY recipes.name ASC
""")
    fun getRecipesMatchingAnyTag(
        tagIDs: List<Int>
    ): Flow<List<Recipe>>

    // Get recipes containing every selected tag
    @Query("""
    SELECT recipes.*
    FROM recipes
    INNER JOIN recipe_tags
        ON recipes.recipeID = recipe_tags.recipeID
    WHERE recipe_tags.tagID IN (:tagIDs)
    GROUP BY recipes.recipeID
    HAVING COUNT(DISTINCT recipe_tags.tagID) = :tagCount
    ORDER BY recipes.name ASC
""")
    fun getRecipesMatchingAllTags(
        tagIDs: List<Int>,
        tagCount: Int
    ): Flow<List<Recipe>>
}