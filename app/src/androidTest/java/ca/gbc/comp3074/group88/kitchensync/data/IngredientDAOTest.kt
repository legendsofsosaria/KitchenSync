package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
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
class IngredientDAOTest {

    private lateinit var database: AppDatabase
    private lateinit var ingredientDao: IngredientDAO
    private lateinit var recipeDao: RecipeDAO

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        ingredientDao = database.ingredientDao()
        recipeDao = database.recipeDao()
    }

    @Test
    fun insertIngredient() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Chicken")

        // Create an ingredient
        val chicken = Ingredient(
            recipeID = 1,
            name = "Chicken",
            quantity = 1.0f,
            unit = "kg"
        )

        // Insert the ingredient
        val insertedID = ingredientDao.insertIngredient(chicken)

        // Retrieve all ingredients from the database
        val ingredients = ingredientDao.getAllIngredients().first()

        // Verify the ingredient was inserted
        assertEquals(1, ingredients.size)
        assertEquals(insertedID.toInt(), ingredients.first().ingredientID)
        assertEquals("Chicken", ingredients.first().name)
        assertEquals(1.0f, ingredients.first().quantity)
        assertEquals("kg", ingredients.first().unit)
    }

    @Test
    fun deleteIngredient() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Chicken")

        // Create an ingredient
        val chicken = Ingredient(
            recipeID = recipeID,
            name = "Chicken",
            quantity = 1.0f,
            unit = "kg"
        )

        // Insert the ingredient
        val insertedID = ingredientDao.insertIngredient(chicken)

        // Create an ingredient with its generated database ID
        val ingredientToDelete = chicken.copy(
            ingredientID = insertedID.toInt()
        )

        // Delete the ingredient
        ingredientDao.deleteIngredient(ingredientToDelete)

        // Verify the ingredient is gone
        val ingredients = ingredientDao.getAllIngredients().first()

        assertEquals(0, ingredients.size)
    }

    @Test
    fun getAllIngredients() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Chicken")

        // Create ingredients
        val chicken = Ingredient(
            recipeID = recipeID,
            name = "Chicken",
            quantity = 1.0f,
            unit = "kg"
        )
        val salt = Ingredient(
            recipeID = recipeID,
            name = "Salt",
            quantity = 5.0f,
            unit = "g"
        )

        // Insert the ingredients
        ingredientDao.insertIngredient(chicken)
        ingredientDao.insertIngredient(salt)

        // Retrieve all ingredients from the database
        val ingredients = ingredientDao.getAllIngredients().first()

        // Verify the ingredients were inserted
        assertEquals(2, ingredients.size)
        assertEquals("Chicken", ingredients.first().name)
        assertEquals("Salt", ingredients.last().name)
    }

    @Test
    fun getIngredientsByRecipeID() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Hot Dog")

        // Create ingredients
        val hotDog = Ingredient(
            recipeID = recipeID,
            name = "Hot Dog",
            quantity = 1.0f,
            unit = "ea"
        )
        val bun = Ingredient(
            recipeID = recipeID,
            name = "Hot Dog Bun",
            quantity = 1.0f,
            unit = "ea"
        )

        // Insert the ingredients
        ingredientDao.insertIngredient(hotDog)
        ingredientDao.insertIngredient(bun)

        // Retrieve all ingredients from the database
        val ingredients = ingredientDao.getIngredientsByRecipeID(recipeID).first()

        // Verify the ingredients were inserted
        assertEquals(2, ingredients.size)
        assertEquals("Hot Dog", ingredients.first().name)
        assertEquals("Hot Dog Bun", ingredients.last().name)
    }

    @Test
    fun getIngredientsByName() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Burger")
        // Create ingredients
        val burger = Ingredient(
            recipeID = recipeID,
            name = "Beef",
            quantity = 0.25f,
            unit = "lb"
        )

        val bun = Ingredient(
            recipeID = recipeID,
            name = "Hamburger Bun",
            quantity = 1.0f,
            unit = "ea"
        )

        // Insert the ingredients
        ingredientDao.insertIngredient(burger)
        ingredientDao.insertIngredient(bun)

        // Retrieve all ingredients from the database
        val ingredients = ingredientDao.getIngredientsByName("Beef").first()

        // Verify the ingredients were inserted
        assertEquals(1, ingredients.size)
        assertEquals("Beef", ingredients.first().name)
    }

    @Test
    fun getIngredientsByPartialName() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Chicken Parmesan")

        // Create ingredients
        val chicken = Ingredient(
            recipeID = recipeID,
            name = "Chicken",
            quantity = 1.0f,
            unit = "kg"
        )
        val tomato = Ingredient(
            recipeID = recipeID,
            name = "Tomato Sauce",
            quantity = 1.0f,
            unit = "ea"
        )
        val tomatoPaste = Ingredient(
            recipeID = recipeID,
            name = "Tomato Paste",
            quantity = 15.0f,
            unit = "g"
        )
        val cheese = Ingredient(
            recipeID = recipeID,
            name = "Mozzarella Cheese",
            quantity = 1.0f,
            unit = "kg"
        )


        // Insert the ingredients
        ingredientDao.insertIngredient(chicken)
        ingredientDao.insertIngredient(tomato)
        ingredientDao.insertIngredient(tomatoPaste)
        ingredientDao.insertIngredient(cheese)

        // Retrieve all ingredients from the database
        val ingredients = ingredientDao.getIngredientsByName("Tomato").first()

        // Verify the ingredients were inserted
        assertEquals(2, ingredients.size)
        assertEquals("Tomato Sauce", ingredients.first().name)
        assertEquals("Tomato Paste", ingredients.last().name)
    }

    @Test
    fun getIngredientsThatDoesNotExist() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Chicken")
        // Create ingredients
        val chicken = Ingredient(
            recipeID = recipeID,
            name = "Chicken",
            quantity = 1.0f,
            unit = "kg"
        )
        val salt = Ingredient(
            recipeID = recipeID,
            name = "Salt",
            quantity = 5.0f,
            unit = "g"
        )

        // Insert the ingredients
        ingredientDao.insertIngredient(chicken)
        ingredientDao.insertIngredient(salt)

        // Retrieve all ingredients from the database
        val ingredients = ingredientDao.getIngredientsByName("Pizza").first()

        // Verify the ingredients were inserted
        assertEquals(0, ingredients.size)
    }

    @Test
    fun updateIngredient() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe("Pizza")
        // Create ingredients
        val cheese = Ingredient(
            recipeID = recipeID,
            name = "Cheese",
            quantity = 1.0f,
            unit = "kg"
        )

        val insertedID = ingredientDao.insertIngredient(cheese)
        // Create an updated version using the same ID
        val updatedIngredient = cheese.copy(
            ingredientID = insertedID.toInt(),
            name = "Mozzarella Cheese"
        )
        // Update the existing ingredient
        ingredientDao.updateIngredient(updatedIngredient)

        // Retrieve the updated ingredient
        val ingredients = ingredientDao.getAllIngredients().first()

        // Verify the changes
        assertEquals(1, ingredients.size)
        assertEquals("Mozzarella Cheese", ingredients.first().name)
    }


    // Helper function to insert a test recipe
    private suspend fun insertTestRecipe(name: String): Int {
        val chickenRecipe = Recipe(
            name = name,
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
        return recipeDao.insertRecipe(chickenRecipe).toInt()
    }

    @Test
    fun getIngredientsByRecipeIDOnlyReturnsMatchingRecipeIngredients() = runTest {
        // Insert two recipes
        val chickenRecipeID = insertTestRecipe("Chicken")
        val pastaRecipeID = insertTestRecipe("Pasta")

        // Create ingredients for the first recipe
        val chicken = Ingredient(
            recipeID = chickenRecipeID,
            name = "Chicken",
            quantity = 1.0f,
            unit = "kg"
        )

        val soySauce = Ingredient(
            recipeID = chickenRecipeID,
            name = "Soy Sauce",
            quantity = 2.0f,
            unit = "tbsp"
        )

        // Create an ingredient for the second recipe
        val pasta = Ingredient(
            recipeID = pastaRecipeID,
            name = "Pasta",
            quantity = 500.0f,
            unit = "g"
        )

        // Insert the ingredients
        ingredientDao.insertIngredient(chicken)
        ingredientDao.insertIngredient(soySauce)
        ingredientDao.insertIngredient(pasta)

        // Retrieve ingredients for the first recipe
        val ingredients = ingredientDao
            .getIngredientsByRecipeID(chickenRecipeID)
            .first()

        // Verify only matching ingredients are returned
        assertEquals(2, ingredients.size)
        assertEquals("Chicken", ingredients[0].name)
        assertEquals("Soy Sauce", ingredients[1].name)
        assertEquals(true, ingredients.none { it.recipeID == pastaRecipeID })
    }

    @After
    fun cleanup() {
        database.close()
    }
}