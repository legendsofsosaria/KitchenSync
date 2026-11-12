package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDAOTest {

    private lateinit var database: AppDatabase
    private lateinit var recipeDao: RecipeDAO

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).allowMainThreadQueries().build()

        recipeDao = database.recipeDao()
    }

    @Test
    fun insertRecipeAndGetAllRecipes() = runTest {
        // Create a recipe
        val chickenRecipe = Recipe(
            name = "Chicken",
            imageURI = "",
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 2,
            calories = 450,
            protein = 35,
            carbs = 40,
            fat = 15,
            notes = "Test recipe"
        )

        // Insert the recipe
        val insertedID = recipeDao.insertRecipe(chickenRecipe)

        // Retrieve all recipes from the database
        val recipes = recipeDao.getAllRecipes().first()

        // Verify the recipe was inserted
        assertEquals(1, recipes.size)
        assertEquals(insertedID.toInt(), recipes.first().recipeID)
        assertEquals("Chicken", recipes.first().name)
        assertEquals(30, recipes.first().cookTime)
        assertEquals(MealType.DINNER, recipes.first().mealType)
        assertEquals("Easy", recipes.first().difficulty)
        assertEquals(2, recipes.first().servings)
        assertEquals(450, recipes.first().calories)
        assertEquals(35, recipes.first().protein)
        assertEquals(40, recipes.first().carbs)
        assertEquals(15, recipes.first().fat)
        assertEquals("Test recipe", recipes.first().notes)
    }

    @Test
    fun updateRecipe() = runTest {
        // Create a recipe
        val chickenRecipe = Recipe(
            name = "Butter Chicken",
            imageURI = "",
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 2,
            calories = 650,
            protein = 35,
            carbs = 40,
            fat = 15,
            notes = "Test recipe"
        )

        val insertedID = recipeDao.insertRecipe(chickenRecipe)

        // Create an updated version using the same ID
        val updatedRecipe = chickenRecipe.copy(
            recipeID = insertedID.toInt(), name = "Creamy Butter Chicken", calories = 550
        )

        // Update the existing recipe
        recipeDao.updateRecipe(updatedRecipe)

        // Retrieve the updated recipe
        val recipes = recipeDao.getAllRecipes().first()

        // Verify the changes
        assertEquals(1, recipes.size)
        assertEquals("Creamy Butter Chicken", recipes.first().name)
        assertEquals(550, recipes.first().calories)
    }

    @Test
    fun deleteRecipe() = runTest {
        // Insert a recipe
        val chickenRecipe = Recipe(
            name = "Butter Chicken",
            imageURI = "",
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 2,
            calories = 650,
            protein = 35,
            carbs = 40,
            fat = 15,
            notes = "Test recipe"
        )

        val insertedID = recipeDao.insertRecipe(chickenRecipe)

        // Create recipe with its generated database ID
        val recipeToDelete = chickenRecipe.copy(
            recipeID = insertedID.toInt()
        )

        // Delete the recipe
        recipeDao.deleteRecipe(recipeToDelete)

        // Verify the recipe is gone
        val recipes = recipeDao.getAllRecipes().first()

        assertEquals(0, recipes.size)
    }

    @Test
    fun getRecipeByID() = runTest {
        // Create a recipe
        val burger = Recipe(
            name = "Burger",
            imageURI = "",
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 2,
            calories = 750,
            protein = 70,
            carbs = 40,
            fat = 15,
            notes = "Test recipe"
        )

        // Insert the recipe and retrieve it by ID
        val insertedID = recipeDao.insertRecipe(burger)
        val recipe = recipeDao.getRecipeByID(insertedID.toInt()).first()
        // Verify the recipe was inserted
        assertEquals("Burger", recipe?.name)
        assertEquals(insertedID.toInt(), recipe?.recipeID)
    }

    @Test
    fun getRecipeByName() = runTest {
        // Create a recipe
        val burger = Recipe(
            name = "Burger",
            imageURI = "",
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 2,
            calories = 750,
            protein = 70,
            carbs = 40,
            fat = 15,
            notes = "Test recipe"
        )

        val insertedID = recipeDao.insertRecipe(burger)
        val recipe = recipeDao.getRecipeByName("Burger").first()
        // Verify the name matches
        assertEquals("Burger", recipe.first().name)
    }

    @Test
    fun getRecipeByPartialName() = runTest {
        // Create a recipe
        val chickenRecipe = Recipe(
            name = "Butter Chicken",
            imageURI = "",
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 2,
            calories = 650,
            protein = 35,
            carbs = 40,
            fat = 15,
            notes = "Test recipe"
        )

        // Insert the recipe and get the recipe by its name
        val insertedID = recipeDao.insertRecipe(chickenRecipe)
        val recipe = recipeDao.getRecipeByName("Chicken").first()
        // Verify the name matches
        assertEquals("Butter Chicken", recipe.first().name)
    }

    // Try to get a recipe that doesn't exist
    @Test
    fun getRecipeThatDoesNotExist() = runTest {
        val recipe = recipeDao.getRecipeByName("Pizza").first()
        assertEquals(0, recipe.size)
    }

    @After
    fun cleanup() {
        database.close()
    }
}