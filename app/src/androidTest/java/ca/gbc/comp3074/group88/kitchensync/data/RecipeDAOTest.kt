package ca.gbc.comp3074.group88.kitchensync.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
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
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        recipeDao = database.recipeDao()
    }

    @Test
    fun insertRecipeAndGetAllRecipes() = runTest {
        val recipe = createTestRecipe(
            name = "Chicken",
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

        val insertedID = recipeDao.insertRecipe(recipe)

        val recipes = recipeDao.getAllRecipes().first()

        assertEquals(1, recipes.size)

        val result = recipes.single()

        assertEquals(insertedID.toInt(), result.recipeID)
        assertEquals("Chicken", result.name)
        assertEquals(30, result.cookTime)
        assertEquals(MealType.DINNER, result.mealType)
        assertEquals("Easy", result.difficulty)
        assertEquals(2, result.servings)
        assertEquals(450, result.calories)
        assertEquals(35, result.protein)
        assertEquals(40, result.carbs)
        assertEquals(15, result.fat)
        assertEquals("Test recipe", result.notes)
    }

    @Test
    fun insertRecipeWithNullableFields() = runTest {
        val recipe = createTestRecipe(
            name = "Simple Recipe",
            imageURI = null,
            cookTime = null,
            difficulty = null,
            calories = null,
            protein = null,
            carbs = null,
            fat = null,
            notes = null,
            instructions = null
        )

        val insertedID = recipeDao.insertRecipe(recipe)

        val result = recipeDao
            .getRecipeByID(insertedID.toInt())
            .first()

        assertEquals(insertedID.toInt(), result?.recipeID)
        assertNull(result?.imageURI)
        assertNull(result?.cookTime)
        assertNull(result?.difficulty)
        assertNull(result?.calories)
        assertNull(result?.protein)
        assertNull(result?.carbs)
        assertNull(result?.fat)
        assertNull(result?.notes)
        assertNull(result?.instructions)
    }

    @Test
    fun updateRecipe() = runTest {
        val recipe = createTestRecipe(
            name = "Butter Chicken",
            calories = 650
        )

        val insertedID = recipeDao.insertRecipe(recipe)

        val updatedRecipe = recipe.copy(
            recipeID = insertedID.toInt(),
            name = "Creamy Butter Chicken",
            calories = 550
        )

        recipeDao.updateRecipe(updatedRecipe)

        val result = recipeDao
            .getRecipeByID(insertedID.toInt())
            .first()

        assertEquals("Creamy Butter Chicken", result?.name)
        assertEquals(550, result?.calories)
    }

    @Test
    fun deleteRecipe() = runTest {
        val recipe = createTestRecipe(name = "Butter Chicken")
        val insertedID = recipeDao.insertRecipe(recipe)

        recipeDao.deleteRecipe(
            recipe.copy(recipeID = insertedID.toInt())
        )

        val recipes = recipeDao.getAllRecipes().first()
        val deletedRecipe = recipeDao
            .getRecipeByID(insertedID.toInt())
            .first()

        assertTrue(recipes.isEmpty())
        assertNull(deletedRecipe)
    }

    @Test
    fun getRecipeByID() = runTest {
        val recipe = createTestRecipe(name = "Burger")
        val insertedID = recipeDao.insertRecipe(recipe)

        val result = recipeDao
            .getRecipeByID(insertedID.toInt())
            .first()

        assertEquals("Burger", result?.name)
        assertEquals(insertedID.toInt(), result?.recipeID)
    }

    @Test
    fun getRecipeByNonexistentID() = runTest {
        val result = recipeDao.getRecipeByID(999).first()

        assertNull(result)
    }

    @Test
    fun getRecipeByName() = runTest {
        recipeDao.insertRecipe(
            createTestRecipe(name = "Burger")
        )

        val results = recipeDao.getRecipeByName("Burger").first()

        assertEquals(1, results.size)
        assertEquals("Burger", results.single().name)
    }

    @Test
    fun getRecipeByPartialName() = runTest {
        recipeDao.insertRecipe(
            createTestRecipe(name = "Butter Chicken")
        )
        recipeDao.insertRecipe(
            createTestRecipe(name = "Chicken Alfredo")
        )
        recipeDao.insertRecipe(
            createTestRecipe(name = "Vegetable Soup")
        )

        val results = recipeDao.getRecipeByName("Chicken").first()

        assertEquals(2, results.size)
        assertEquals(
            setOf("Butter Chicken", "Chicken Alfredo"),
            results.map { it.name }.toSet()
        )
    }

    @Test
    fun getRecipeThatDoesNotExist() = runTest {
        val results = recipeDao.getRecipeByName("Pizza").first()

        assertTrue(results.isEmpty())
    }

    @Test
    fun getRecipesByMealType() = runTest {
        recipeDao.insertRecipe(
            createTestRecipe(
                name = "Pancakes",
                mealType = MealType.BREAKFAST
            )
        )
        recipeDao.insertRecipe(
            createTestRecipe(
                name = "Chicken Salad",
                mealType = MealType.LUNCH
            )
        )
        recipeDao.insertRecipe(
            createTestRecipe(
                name = "Pasta",
                mealType = MealType.DINNER
            )
        )

        val results = recipeDao
            .getRecipesByMealType(MealType.DINNER.name)
            .first()

        assertEquals(1, results.size)
        assertEquals("Pasta", results.single().name)
        assertEquals(MealType.DINNER, results.single().mealType)
    }

    @Test
    fun getRecipesByMealTypeReturnsEmptyWhenNoMatches() = runTest {
        recipeDao.insertRecipe(
            createTestRecipe(
                name = "Pancakes",
                mealType = MealType.BREAKFAST
            )
        )

        val results = recipeDao
            .getRecipesByMealType(MealType.DINNER.name)
            .first()

        assertTrue(results.isEmpty())
    }

    @Test
    fun getRecipeByMealDbID() = runTest {
        val recipe = createTestRecipe(
            name = "Imported Recipe",
            mealDbID = "52772"
        )

        val insertedID = recipeDao.insertRecipe(recipe)

        val result = recipeDao.getRecipeByMealDbID("52772")

        assertEquals(insertedID.toInt(), result?.recipeID)
        assertEquals("Imported Recipe", result?.name)
        assertEquals("52772", result?.mealDbID)
    }

    @Test
    fun getRecipeByNonexistentMealDbID() = runTest {
        val result = recipeDao.getRecipeByMealDbID("nonexistent")

        assertNull(result)
    }

    private fun createTestRecipe(
        name: String = "Test Recipe",
        mealDbID: String? = null,
        imageURI: String? = "",
        cookTime: Int? = 30,
        mealType: MealType = MealType.DINNER,
        difficulty: String? = "Easy",
        servings: Int = 2,
        calories: Int? = 450,
        protein: Int? = 35,
        carbs: Int? = 40,
        fat: Int? = 15,
        notes: String? = "Test recipe",
        instructions: String? = null
    ): Recipe {
        return Recipe(
            mealDbID = mealDbID,
            name = name,
            imageURI = imageURI,
            cookTime = cookTime,
            mealType = mealType,
            difficulty = difficulty,
            servings = servings,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            notes = notes,
            instructions = instructions
        )
    }

    @After
    fun cleanup() {
        database.close()
    }
}