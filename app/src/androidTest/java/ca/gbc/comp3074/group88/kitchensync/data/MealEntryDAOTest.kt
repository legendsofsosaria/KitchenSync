package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.data.dao.MealEntryDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.UserDAO
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import ca.gbc.comp3074.group88.kitchensync.models.User
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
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

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).allowMainThreadQueries().build()

        mealEntryDao = database.mealEntryDao()
        recipeDao = database.recipeDao()
        userDao = database.userDao()
    }

    @Test
    fun insertMealEntry() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe()

        // Insert test user
        val userID = insertTestUser()

        // Create a meal entry
        val mealEntry = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.LUNCH,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.LOGGED
        )

        // Insert the meal entry
        val insertedID = mealEntryDao.insertMealEntry(mealEntry)

        val entries = mealEntryDao.getAllMealEntries(userID).first()

        // Verify the meal entry was inserted
        assertEquals(1, entries.size)

        val insertedEntry = entries.first()

        assertEquals(insertedID.toInt(), insertedEntry.entryID)
        assertEquals(1, insertedEntry.userID)
        assertEquals(LocalDate.of(2026, 11, 3), insertedEntry.date)
        assertEquals(MealType.LUNCH, insertedEntry.mealType)
        assertEquals(recipeID, insertedEntry.recipeID)
        assertEquals(1.0f, insertedEntry.servings)
        assertEquals(StatusType.LOGGED, insertedEntry.status)
    }

    // Helper function to insert a test recipe
    private suspend fun insertTestRecipe(): Int {
        val pastaRecipe = Recipe(
            name = "Spaghetti",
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
        return recipeDao.insertRecipe(pastaRecipe).toInt()
    }

    @Test
    fun deleteMealEntry() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe()

        // Insert test user
        val userID = insertTestUser()

        // Create a meal entry
        val mealEntry = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.LUNCH,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.LOGGED
        )

        // Insert the meal entry
        val insertedID = mealEntryDao.insertMealEntry(mealEntry)

        // Create a meal entry with its generated database ID
        val mealEntryToDelete = mealEntry.copy(
            entryID = insertedID.toInt()
        )

        // Delete the meal entry
        mealEntryDao.deleteMealEntry(mealEntryToDelete)

        // Verify the meal entry is gone
        val entries = mealEntryDao.getAllMealEntries(userID).first()

        assertEquals(0, entries.size)
    }

    @Test
    fun getAllMealEntries() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe()

        // Insert test user
        val userID = insertTestUser()

        // Create meal entries
        val mealEntry1 = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.LUNCH,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.LOGGED
        )
        val mealEntry2 = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.DINNER,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.PLANNED
        )
        // Insert the meal entries
        mealEntryDao.insertMealEntry(mealEntry1)
        mealEntryDao.insertMealEntry(mealEntry2)

        // Retrieve all meal entries from the database
        val entries = mealEntryDao.getAllMealEntries(userID).first()

        // Verify the meal entries were inserted
        assertEquals(2, entries.size)
        assertEquals(LocalDate.of(2026, 11, 3), entries.first().date)
        assertEquals(LocalDate.of(2026, 11, 3), entries.last().date)
        assertEquals(MealType.LUNCH, entries.first().mealType)
        assertEquals(MealType.DINNER, entries.last().mealType)
        assertEquals(StatusType.LOGGED, entries.first().status)
        assertEquals(StatusType.PLANNED, entries.last().status)
    }

    @Test
    fun getMealEntriesByDate() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe()

        // Insert test user
        val userID = insertTestUser()

        // Create meal entries
        val mealEntry1 = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.LUNCH,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.LOGGED
        )
        val mealEntry2 = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.DINNER,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.PLANNED
        )

        // Insert the meal entries
        mealEntryDao.insertMealEntry(mealEntry1)
        mealEntryDao.insertMealEntry(mealEntry2)

        // Retrieve all meal entries from the database
        val entries = mealEntryDao.getMealEntryByDate(userID,LocalDate.of(2026, 11, 3).toString()).first()

        // Verify the meal entries were inserted
        assertEquals(2, entries.size)
        assertEquals(LocalDate.of(2026, 11, 3), entries.first().date)
        assertEquals(LocalDate.of(2026, 11, 3), entries.last().date)
    }

    @Test
    fun getMealEntriesByType() = runTest {
        // Insert a recipe first
        val recipeID = insertTestRecipe()

        // Insert test user
        val userID = insertTestUser()

        // Create meal entries
        val mealEntry1 = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.LUNCH,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.LOGGED
        )
        val mealEntry2 = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 3),
            mealType = MealType.DINNER,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.PLANNED
        )
        val mealEntry3 = MealEntry(
            userID = 1,
            date = LocalDate.of(2026, 11, 4),
            mealType = MealType.DINNER,
            recipeID = recipeID,
            servings = 1.0f,
            status = StatusType.PLANNED
        )

        // Insert the meal entries
        mealEntryDao.insertMealEntry(mealEntry1)
        mealEntryDao.insertMealEntry(mealEntry2)
        mealEntryDao.insertMealEntry(mealEntry3)

        // Retrieve all meal entries from the database
        val entries = mealEntryDao.getMealEntryByType(userID, MealType.DINNER.toString()).first()
        // Verify the meal entries were inserted
        assertEquals(2, entries.size)
    }

    // Helper function to insert a user
    private suspend fun insertTestUser(): Int {
        val user = User(
            name = "Test User",
        )
        return userDao.insertUser(user).toInt()
    }

    @After
    fun cleanup() {
        database.close()
    }
}