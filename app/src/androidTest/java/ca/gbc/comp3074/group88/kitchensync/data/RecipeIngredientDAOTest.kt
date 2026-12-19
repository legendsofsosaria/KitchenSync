package ca.gbc.comp3074.group88.kitchensync.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeIngredientDAO
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class RecipeIngredientDAOTest {

    private lateinit var database: AppDatabase
    private lateinit var recipeIngredientDao: RecipeIngredientDAO
    private lateinit var ingredientDao: IngredientDAO
    private lateinit var recipeDao: RecipeDAO

    @Before
    fun setup() {
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        recipeIngredientDao = database.recipeIngredientDao()
        ingredientDao = database.ingredientDao()
        recipeDao = database.recipeDao()
    }

    @Test
    fun addAndRetrieveRecipeIngredients() = runTest {
        // Create a recipe
        val recipeID = createTestRecipe("Chicken Stir Fry", MealType.DINNER,2)

        // Create ingredients
        val chickenID = createTestIngredient("Chicken")
        val sauceID = createTestIngredient("Soy Sauce")


        // Link ingredients to the recipe
        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(recipeID, chickenID, 500.0, "g")
        )

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(recipeID, sauceID, 2.0, "tbsp")
        )

        // Retrieve recipe ingredients
        val ingredients = recipeIngredientDao.getRecipeIngredients(recipeID).first()

        // Verify results
        assertEquals(2, ingredients.size)

        assertEquals("Chicken", ingredients[0].ingredient.name)
        assertEquals(500.0, ingredients[0].quantity)
        assertEquals("g", ingredients[0].unit)

        assertEquals("Soy Sauce", ingredients[1].ingredient.name)
        assertEquals(2.0, ingredients[1].quantity)
        assertEquals("tbsp", ingredients[1].unit)
    }

    @Test
    fun updateRecipeIngredient() = runTest {
        val recipeID = createTestRecipe(
            "Chicken and Waffles", MealType.BREAKFAST, 4
        )

        val chickenID = createTestIngredient("Chicken")

        val ingredient = RecipeIngredient(
            recipeID, chickenID, 500.0, "g"
        )

        val insertedID = recipeIngredientDao.addRecipeIngredient(ingredient)

        recipeIngredientDao.updateRecipeIngredient(
            ingredient.copy(
                recipeIngredientID = insertedID.toInt(),
                quantity = 750.0
            )
        )

        val ingredients = recipeIngredientDao
            .getRecipeIngredients(recipeID)
            .first()

        assertEquals(1, ingredients.size)
        assertEquals(750.0, ingredients.first().quantity, 0.001)
        assertEquals("g", ingredients.first().unit)
    }

    @Test
    fun removeRecipeIngredient() = runTest {
        val recipeID = createTestRecipe("Chicken Stir Fry", MealType.DINNER, 2)

        val chickenID = createTestIngredient("Chicken")
        val sauceID = createTestIngredient("Soy Sauce")

        val chickenEntryID = recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(recipeID, chickenID, 500.0, "g")
        )

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(recipeID, sauceID, 2.0, "tbsp")
        )

        // Remove chicken from the recipe
        recipeIngredientDao.removeRecipeIngredient(chickenEntryID.toInt())

        val ingredients = recipeIngredientDao.getRecipeIngredients(recipeID).first()

        assertEquals(1, ingredients.size)
        assertEquals("Soy Sauce", ingredients.first().ingredient.name)
    }

    @Test
    fun removeAllRecipeIngredients() = runTest {
        val recipeID = createTestRecipe("Chicken Stir Fry", MealType.DINNER, 2)

        val chickenID = createTestIngredient("Chicken")
        val sauceID = createTestIngredient("Soy Sauce")
        val riceID = createTestIngredient("Rice")

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(recipeID, chickenID, 500.0, "g")
        )

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(recipeID, sauceID, 2.0, "tbsp")
        )

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(recipeID, riceID, 1.0, "cup")
        )

        // Remove all ingredients from the recipe
        recipeIngredientDao.removeAllRecipeIngredients(recipeID)

        val ingredients = recipeIngredientDao.getRecipeIngredients(recipeID).first()

        assertEquals(0, ingredients.size)
    }

    @Test
    fun sharedIngredientCanBeUsedInMultipleRecipes() = runTest {
        val chickenStirFryID = createTestRecipe(
            "Chicken Stir Fry", MealType.DINNER, 2
        )
        val chickenSoupID = createTestRecipe(
            "Chicken Soup", MealType.LUNCH, 4
        )

        val chickenID = createTestIngredient("Chicken")

        // Add chicken to both recipes
        val stirFryEntryID = recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(chickenStirFryID, chickenID, 500.0, "g")
        )

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(chickenSoupID, chickenID, 300.0, "g")
        )

        // Remove chicken from the stir fry
        recipeIngredientDao.removeRecipeIngredient(stirFryEntryID.toInt())

        // Verify the stir fry no longer has chicken
        val stirFryIngredients =
            recipeIngredientDao.getRecipeIngredients(chickenStirFryID).first()

        assertEquals(0, stirFryIngredients.size)

        // Verify the soup still has chicken
        val soupIngredients =
            recipeIngredientDao.getRecipeIngredients(chickenSoupID).first()

        assertEquals(1, soupIngredients.size)
        assertEquals("Chicken", soupIngredients.first().ingredient.name)

        // Verify the reusable ingredient still exists
        val chicken = ingredientDao.getIngredientByName("Chicken")

        assertEquals(chickenID, chicken?.ingredientID)
    }

    @Test
    fun getRecipesForIngredient() = runTest {
        val stirFryID = createTestRecipe(
            "Chicken Stir Fry", MealType.DINNER, 2
        )
        val chickenSoupID = createTestRecipe(
            "Chicken Soup", MealType.LUNCH, 4
        )
        createTestRecipe("Vegetable Soup", MealType.LUNCH, 4)

        val chickenID = createTestIngredient("Chicken")
        val soySauceID = createTestIngredient("Soy Sauce")

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(stirFryID, chickenID, 500.0, "g")
        )
        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(stirFryID, soySauceID, 2.0, "tbsp")
        )
        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(chickenSoupID, chickenID, 300.0, "g")
        )

        val recipes = recipeIngredientDao
            .getRecipesForIngredient(chickenID)
            .first()

        assertEquals(2, recipes.size)
        assertEquals(
            listOf("Chicken Soup", "Chicken Stir Fry"),
            recipes.map { it.name }
        )
    }

    @Test
    fun sameIngredient_canAppearInMultipleSections() = runTest {
        val recipeID = createTestRecipe(
            "Hostess Cupcakes", MealType.DESSERT, 12
        )

        val vanillaID = createTestIngredient("Vanilla Extract")

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(
                recipeID = recipeID,
                ingredientID = vanillaID,
                quantity = 2.0,
                unit = "tsp",
                sectionName = "Cupcakes",
                sortOrder = 0
            )
        )

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(
                recipeID = recipeID,
                ingredientID = vanillaID,
                quantity = 1.0,
                unit = "tsp",
                sectionName = "Buttercream",
                sortOrder = 1
            )
        )

        val ingredients = recipeIngredientDao
            .getRecipeIngredients(recipeID)
            .first()

        assertEquals(2, ingredients.size)

        assertEquals("Cupcakes", ingredients[0].sectionName)
        assertEquals(2.0, ingredients[0].quantity, 0.001)

        assertEquals("Buttercream", ingredients[1].sectionName)
        assertEquals(1.0, ingredients[1].quantity, 0.001)

        assertEquals(
            ingredients[0].ingredient.ingredientID,
            ingredients[1].ingredient.ingredientID
        )

        assertNotEquals(
            ingredients[0].recipeIngredientID,
            ingredients[1].recipeIngredientID
        )
    }

    @Test
    fun removeAllRecipeIngredientsOnlyAffectsSelectedRecipe() = runTest {
        val stirFryID = createTestRecipe(
            "Chicken Stir Fry", MealType.DINNER, 2
        )
        val soupID = createTestRecipe(
            "Chicken Soup", MealType.LUNCH, 4
        )

        val chickenID = createTestIngredient("Chicken")
        val soySauceID = createTestIngredient("Soy Sauce")

        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(stirFryID, chickenID, 500.0, "g")
        )
        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(stirFryID, soySauceID, 2.0, "tbsp")
        )
        recipeIngredientDao.addRecipeIngredient(
            RecipeIngredient(soupID, chickenID, 300.0, "g")
        )

        recipeIngredientDao.removeAllRecipeIngredients(stirFryID)

        val stirFryIngredients =
            recipeIngredientDao.getRecipeIngredients(stirFryID).first()
        val soupIngredients =
            recipeIngredientDao.getRecipeIngredients(soupID).first()

        assertEquals(0, stirFryIngredients.size)
        assertEquals(1, soupIngredients.size)
        assertEquals("Chicken", soupIngredients.first().ingredient.name)
    }

   // Helper to create test ingredients
    private suspend fun createTestIngredient(name: String): Int {
        val ingredient = Ingredient(
            name = name,
            caloriesPerServing = null,
            proteinPerServing = null,
            carbsPerServing = null,
            fatPerServing = null
        )

        return ingredientDao.insertIngredient(ingredient).toInt()
    }

    // Helper to create test recipes
    private suspend fun createTestRecipe(name: String, mealType: MealType, servings: Int): Int {
        val recipe = Recipe(
            name = name,
            imageURI = null,
            cookTime = null,
            mealType = mealType,
            difficulty = null,
            servings = servings,
            calories = null,
            protein = null,
            carbs = null,
            fat = null,
            notes = null,
            instructions = null
        )

        return recipeDao.insertRecipe(recipe).toInt()
    }

    @After
    fun cleanup() {
        database.close()
    }
}