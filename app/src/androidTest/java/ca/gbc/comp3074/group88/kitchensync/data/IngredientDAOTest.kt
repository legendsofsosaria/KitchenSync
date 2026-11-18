package ca.gbc.comp3074.group88.kitchensync.data

import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.data.dao.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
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

    @Before
    fun setup() {
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        ingredientDao = database.ingredientDao()
    }

    @Test
    fun insertIngredient() = runTest {
        val salt = createTestIngredient("Salt")

        val insertedID = ingredientDao.insertIngredient(salt)

        val ingredients = ingredientDao.getAllIngredients().first()

        assertEquals(1, ingredients.size)
        assertEquals(insertedID.toInt(), ingredients.first().ingredientID)
        assertEquals("Salt", ingredients.first().name)
        assertEquals(null, ingredients.first().caloriesPerServing)
    }

    @Test
    fun deleteIngredient() = runTest {
        val chicken = createTestIngredient("Chicken")

        val insertedID = ingredientDao.insertIngredient(chicken)

        val ingredientToDelete = chicken.copy(
            ingredientID = insertedID.toInt()
        )

        ingredientDao.deleteIngredient(ingredientToDelete)

        val ingredients = ingredientDao.getAllIngredients().first()

        assertEquals(0, ingredients.size)
    }

    @Test
    fun getAllIngredients() = runTest {
        val chicken = createTestIngredient("Chicken")
        val salt = createTestIngredient("Salt")

        ingredientDao.insertIngredient(chicken)
        ingredientDao.insertIngredient(salt)

        val ingredients = ingredientDao.getAllIngredients().first()

        assertEquals(2, ingredients.size)
        assertEquals("Chicken", ingredients[0].name)
        assertEquals("Salt", ingredients[1].name)
    }

    @Test
    fun getIngredientsByName() = runTest {
        val beef = createTestIngredient("Beef")
        val bun = createTestIngredient("Bun")

        ingredientDao.insertIngredient(beef)
        ingredientDao.insertIngredient(bun)

        val ingredients = ingredientDao.getIngredientsByName("Beef").first()

        assertEquals(1, ingredients.size)
        assertEquals("Beef", ingredients.first().name)
    }

    @Test
    fun getIngredientsByPartialName() = runTest {
        val chicken = createTestIngredient("Chicken")
        val tomatoSauce = createTestIngredient("Tomato Sauce")
        val tomatoPaste = createTestIngredient("Tomato Paste")

        ingredientDao.insertIngredient(tomatoSauce)
        ingredientDao.insertIngredient(tomatoPaste)
        ingredientDao.insertIngredient(chicken)

        val ingredients = ingredientDao.getIngredientsByName("Tomato").first()

        assertEquals(2, ingredients.size)
        assertEquals(
            true,
            ingredients.all { it.name.startsWith("Tomato") }
        )
    }

    @Test
    fun getIngredientsThatDoNotExist() = runTest {
        val chicken = createTestIngredient("Chicken")
        val salt = createTestIngredient("Salt")

        ingredientDao.insertIngredient(chicken)
        ingredientDao.insertIngredient(salt)

        val ingredients = ingredientDao.getIngredientsByName("Pizza").first()

        assertEquals(0, ingredients.size)
    }

    @Test
    fun updateIngredient() = runTest {
        val cheese = createTestIngredient("Cheese")

        val insertedID = ingredientDao.insertIngredient(cheese)

        val updatedIngredient = cheese.copy(
            ingredientID = insertedID.toInt(),
            name = "Mozzarella Cheese"
        )

        ingredientDao.updateIngredient(updatedIngredient)

        val ingredients = ingredientDao.getAllIngredients().first()

        assertEquals(1, ingredients.size)
        assertEquals("Mozzarella Cheese", ingredients.first().name)
    }

    @Test
    fun getIngredientByName() = runTest {
        val chicken = createTestIngredient("Chicken")

        ingredientDao.insertIngredient(chicken)

        val result = ingredientDao.getIngredientByName("Chicken")

        assertEquals("Chicken", result?.name)
    }

    @Test
    fun getIngredientByNameReturnsNullWhenNotFound() = runTest {
        val result = ingredientDao.getIngredientByName("Pizza")

        assertEquals(null, result)
    }

    @Test
    fun getIngredientByNameReturnsCorrectIngredient() = runTest {
        ingredientDao.insertIngredient(createTestIngredient("Chicken"))
        ingredientDao.insertIngredient(createTestIngredient("Beef"))

        val result = ingredientDao.getIngredientByName("Beef")

        assertEquals("Beef", result?.name)
    }

    private fun createTestIngredient(name: String): Ingredient {
        return Ingredient(
            name = name,
            caloriesPerServing = null,
            proteinPerServing = null,
            carbsPerServing = null,
            fatPerServing = null
        )
    }

    @After
    fun cleanup() {
        database.close()
    }
}