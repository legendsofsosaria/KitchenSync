package ca.gbc.comp3074.group88.kitchensync.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.MealEntryDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.UserDAO
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import ca.gbc.comp3074.group88.kitchensync.models.User
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class MealEntryDAOTest {
    private lateinit var database: AppDatabase
    private lateinit var mealEntryDao: MealEntryDAO
    private lateinit var recipeDao: RecipeDAO
    private lateinit var userDao: UserDAO

    private val testUserID = 1
    private val testDate = LocalDate.of(2026, 11, 18)

    @Before
    fun setup() {
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )
        mealEntryDao = database.mealEntryDao()
        recipeDao = database.recipeDao()
        userDao = database.userDao()
    }

    @Test
    fun insertMealEntry() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        val entry = createMealEntry(recipeID)
        val insertedID = mealEntryDao.insertMealEntry(entry)

        assertNotNull(insertedID)
        assertEquals(1, mealEntryDao.getAllMealEntries(testUserID).first().size)
    }

    @Test
    fun deleteMealEntry() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        val entry = createMealEntry(recipeID)
        val insertedID = mealEntryDao.insertMealEntry(entry)

        val savedEntry = entry.copy(entryID = insertedID.toInt())
        mealEntryDao.deleteMealEntry(savedEntry)

        assertEquals(
            0,
            mealEntryDao.getAllMealEntries(testUserID).first().size
        )
    }

    @Test
    fun updateMealEntry() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        val entry = createMealEntry(recipeID)
        val insertedID = mealEntryDao.insertMealEntry(entry)

        val updatedEntry = entry.copy(
            entryID = insertedID.toInt(),
            date = testDate.plusDays(1),
            mealType = MealType.LUNCH,
            servings = 2.0f,
            status = StatusType.LOGGED
        )

        mealEntryDao.updateMealEntry(updatedEntry)

        val result = mealEntryDao.getAllMealEntries(testUserID).first().single()

        assertEquals(testDate.plusDays(1), result.date)
        assertEquals(MealType.LUNCH, result.mealType)
        assertEquals(2.0f, result.servings)
        assertEquals(StatusType.LOGGED, result.status)
    }

    @Test
    fun getAllMealEntries() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        val entry1 = createMealEntry(recipeID)
        val entry2 = createMealEntry(
            recipeID = recipeID,
            date = testDate.plusDays(1),
            mealType = MealType.LUNCH
        )

        mealEntryDao.insertMealEntry(entry1)
        mealEntryDao.insertMealEntry(entry2)

        val results = mealEntryDao.getAllMealEntries(testUserID).first()

        assertEquals(2, results.size)
        assertEquals(
            setOf(testDate, testDate.plusDays(1)),
            results.map { it.date }.toSet()
        )
    }

    @Test
    fun getMealEntriesByDate() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        mealEntryDao.insertMealEntry(createMealEntry(recipeID))
        mealEntryDao.insertMealEntry(
            createMealEntry(recipeID, date = testDate.plusDays(1))
        )

        val results = mealEntryDao
            .getMealEntryByDate(testUserID, testDate.toString())
            .first()

        assertEquals(1, results.size)
        assertEquals(testDate, results.single().date)
    }

    @Test
    fun getMealEntriesByType() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        mealEntryDao.insertMealEntry(
            createMealEntry(recipeID, mealType = MealType.DINNER)
        )
        mealEntryDao.insertMealEntry(
            createMealEntry(recipeID, mealType = MealType.LUNCH)
        )

        val results = mealEntryDao
            .getMealEntryByType(testUserID, MealType.DINNER.name)
            .first()

        assertEquals(1, results.size)
        assertEquals(MealType.DINNER, results.single().mealType)
    }

    @Test
    fun getMealEntriesByStatus() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        mealEntryDao.insertMealEntry(
            createMealEntry(recipeID, status = StatusType.LOGGED)
        )
        mealEntryDao.insertMealEntry(
            createMealEntry(
                recipeID,
                date = testDate.plusDays(1),
                status = StatusType.PLANNED
            )
        )

        val results = mealEntryDao
            .getMealEntryByStatus(testUserID, StatusType.PLANNED.name)
            .first()

        assertEquals(1, results.size)
        assertEquals(StatusType.PLANNED, results.single().status)
    }

    @Test
    fun getMealEntriesByDateAndStatus() = runBlocking {
        insertTestUser()
        val recipeID = insertTestRecipe()

        mealEntryDao.insertMealEntry(
            createMealEntry(recipeID, status = StatusType.LOGGED)
        )
        mealEntryDao.insertMealEntry(
            createMealEntry(recipeID, status = StatusType.PLANNED)
        )
        mealEntryDao.insertMealEntry(
            createMealEntry(
                recipeID,
                date = testDate.plusDays(1),
                status = StatusType.PLANNED
            )
        )

        val results = mealEntryDao
            .getMealEntriesByDateAndStatus(
                testUserID,
                testDate.toString(),
                StatusType.PLANNED.name
            )
            .first()

        assertEquals(1, results.size)
        assertEquals(testDate, results.single().date)
        assertEquals(StatusType.PLANNED, results.single().status)
    }

    @Test
    fun getLoggedTotalsForDate() = runBlocking {
        insertTestUser()

        val recipe1ID = insertTestRecipe(
            name = "Recipe One",
            calories = 400,
            protein = 20,
            carbs = 50,
            fat = 10
        )

        val recipe2ID = insertTestRecipe(
            name = "Recipe Two",
            calories = 200,
            protein = 10,
            carbs = 30,
            fat = 5
        )

        val plannedRecipeID = insertTestRecipe(
            name = "Planned Recipe",
            calories = 900,
            protein = 90,
            carbs = 100,
            fat = 40
        )

        mealEntryDao.insertMealEntry(
            createMealEntry(
                recipeID = recipe1ID,
                servings = 1.5f,
                status = StatusType.LOGGED
            )
        )

        mealEntryDao.insertMealEntry(
            createMealEntry(
                recipeID = recipe2ID,
                servings = 2.0f,
                status = StatusType.LOGGED
            )
        )

        // Planned meals should not contribute to logged nutrition totals.
        mealEntryDao.insertMealEntry(
            createMealEntry(
                recipeID = plannedRecipeID,
                servings = 2.0f,
                status = StatusType.PLANNED
            )
        )

        // Logged meals on another date should also be excluded.
        mealEntryDao.insertMealEntry(
            createMealEntry(
                recipeID = recipe1ID,
                date = testDate.plusDays(1),
                status = StatusType.LOGGED
            )
        )

        val totals = mealEntryDao
            .getLoggedTotalsForDate(testUserID, testDate.toString())
            .first()

        assertEquals(1000, totals.calories)
        assertEquals(50, totals.protein)
        assertEquals(135, totals.carbs)
        assertEquals(25, totals.fat)
    }

    @Test
    fun getLoggedTotalsForDateReturnsZeroWhenNoMealsAreLogged() = runBlocking {
        insertTestUser()

        val totals = mealEntryDao
            .getLoggedTotalsForDate(testUserID, testDate.toString())
            .first()

        assertEquals(0, totals.calories)
        assertEquals(0, totals.protein)
        assertEquals(0, totals.carbs)
        assertEquals(0, totals.fat)
    }

    private suspend fun insertTestUser(): Int {
        return userDao.insertUser(
            User(name = "Test User")
        ).toInt()
    }

    private suspend fun insertTestRecipe(
        name: String = "Spaghetti",
        calories: Int? = 450,
        protein: Int? = 35,
        carbs: Int? = 40,
        fat: Int? = 15
    ): Int {
        val recipe = Recipe(
            name = name,
            cookTime = 30,
            mealType = MealType.DINNER,
            difficulty = "Easy",
            servings = 2,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            notes = "Test recipe"
        )

        return recipeDao.insertRecipe(recipe).toInt()
    }

    private fun createMealEntry(
        recipeID: Int,
        date: LocalDate = testDate,
        mealType: MealType = MealType.DINNER,
        servings: Float = 1.0f,
        status: StatusType = StatusType.PLANNED
    ): MealEntry {
        return MealEntry(
            userID = testUserID,
            date = date,
            mealType = mealType,
            recipeID = recipeID,
            servings = servings,
            status = status
        )
    }

    @After
    fun cleanup() {
        database.close()
    }
}