package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.CollectionRecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeCollectionDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.models.CollectionRecipe
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class CollectionRecipeDAOTest {
    private lateinit var database: AppDatabase
    private lateinit var collectionRecipeDao: CollectionRecipeDAO
    private lateinit var recipeCollectionDao: RecipeCollectionDAO
    private lateinit var recipeDao: RecipeDAO

    @Before
    fun setup() {
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        collectionRecipeDao = database.collectionRecipeDao()
        recipeCollectionDao = database.recipeCollectionDao()
        recipeDao = database.recipeDao()
    }

    // Helper to create a recipe for testing
    private suspend fun createRecipe(name: String): Recipe {
        val recipe = Recipe(
            name = name,
            imageURI = "",
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 4,
            calories = 400,
            protein = 25,
            carbs = 40,
            fat = 15,
            notes = "Test recipe"
        )

        val insertedID = recipeDao.insertRecipe(recipe)
        return recipe.copy(recipeID = insertedID.toInt())
    }

    // Helper to create a collection for testing
    private suspend fun createCollection(name: String): RecipeCollection {
        val collection = RecipeCollection(name = name)
        val insertedID = recipeCollectionDao.insertCollection(collection)
        return collection.copy(collectionID = insertedID.toInt())
    }

    @Test
    fun addRecipeToCollection() = runTest {
        val collection = createCollection("Test Collection")
        val recipe = createRecipe("Test Recipe")

        collectionRecipeDao.addRecipeToCollection(
            CollectionRecipe(collection.collectionID, recipe.recipeID)
        )

        val recipes = collectionRecipeDao
            .getRecipesInCollection(collection.collectionID).first()

        assertEquals(1, recipes.size)
        assertEquals("Test Recipe", recipes.first().name)
    }

    @Test
    fun removeRecipeFromCollection() = runTest {
        val collection = createCollection("Test Collection")
        val recipe = createRecipe("Test Recipe")

        collectionRecipeDao.addRecipeToCollection(
            CollectionRecipe(collection.collectionID, recipe.recipeID)
        )

        collectionRecipeDao.removeRecipeFromCollection(
            collection.collectionID,
            recipe.recipeID
        )

        val recipes = collectionRecipeDao
            .getRecipesInCollection(collection.collectionID).first()

        // The recipe should no longer be associated with the collection
        assertEquals(0, recipes.size)

        // The recipe itself should still exist
        val existingRecipe = recipeDao.getRecipeByID(recipe.recipeID).first()
        assertNotNull(existingRecipe)
    }

    @Test
    fun addDuplicateRecipeToCollection() = runTest {
        val collection = createCollection("Test Collection")
        val recipe = createRecipe("Test Recipe")

        val collectionRecipe = CollectionRecipe(
            collection.collectionID,
            recipe.recipeID
        )

        collectionRecipeDao.addRecipeToCollection(collectionRecipe)
        collectionRecipeDao.addRecipeToCollection(collectionRecipe)

        val recipes = collectionRecipeDao
            .getRecipesInCollection(collection.collectionID).first()

        // The duplicate association should be ignored
        assertEquals(1, recipes.size)
    }

    @Test
    fun getRecipesInEmptyCollection() = runTest {
        val collection = createCollection("Empty Collection")

        val recipes = collectionRecipeDao
            .getRecipesInCollection(collection.collectionID).first()

        assertEquals(0, recipes.size)
    }

    @Test
    fun getRecipesInCollection() = runTest {
        val collection = createCollection("Test Collection")
        val recipe1 = createRecipe("Apple Pie")
        val recipe2 = createRecipe("Chicken Dinner")
        val recipe3 = createRecipe("Zucchini Soup")

        collectionRecipeDao.addRecipeToCollection(
            CollectionRecipe(collection.collectionID, recipe1.recipeID)
        )
        collectionRecipeDao.addRecipeToCollection(
            CollectionRecipe(collection.collectionID, recipe2.recipeID)
        )
        collectionRecipeDao.addRecipeToCollection(
            CollectionRecipe(collection.collectionID, recipe3.recipeID)
        )

        val recipes = collectionRecipeDao
            .getRecipesInCollection(collection.collectionID).first()

        assertEquals(3, recipes.size)
        assertEquals("Apple Pie", recipes[0].name)
        assertEquals("Chicken Dinner", recipes[1].name)
        assertEquals("Zucchini Soup", recipes[2].name)
    }

    @Test
    fun deletingCollectionRemovesAssociationsButKeepsRecipes() = runTest {
        val collection = createCollection("Test Collection")
        val recipe1 = createRecipe("Chicken Stir Fry")
        val recipe2 = createRecipe("Chicken Soup")

        collectionRecipeDao.addRecipeToCollection(
            CollectionRecipe(collection.collectionID, recipe1.recipeID)
        )
        collectionRecipeDao.addRecipeToCollection(
            CollectionRecipe(collection.collectionID, recipe2.recipeID)
        )

        // Delete the collection
        recipeCollectionDao.deleteRecipeCollection(collection)

        // Verify the collection no longer exists
        val deletedCollection = recipeCollectionDao
            .getRecipeCollectionByID(collection.collectionID).first()
        assertEquals(null, deletedCollection)

        // Verify the junction records were cascade-deleted
        val recipesInCollection = collectionRecipeDao
            .getRecipesInCollection(collection.collectionID).first()
        assertEquals(0, recipesInCollection.size)

        // Verify the actual recipes still exist
        val existingRecipe1 = recipeDao.getRecipeByID(recipe1.recipeID).first()
        val existingRecipe2 = recipeDao.getRecipeByID(recipe2.recipeID).first()

        assertNotNull(existingRecipe1)
        assertNotNull(existingRecipe2)
    }

    @After
    fun cleanup() {
        database.close()
    }
}