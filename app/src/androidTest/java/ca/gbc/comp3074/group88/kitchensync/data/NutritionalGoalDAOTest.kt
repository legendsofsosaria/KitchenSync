package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.data.dao.NutritionalGoalDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.UserDAO
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.User
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.fail
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class NutritionalGoalDAOTest {
    private lateinit var database: AppDatabase
    private lateinit var nutritionalGoalDao: NutritionalGoalDAO
    private lateinit var userDao: UserDAO

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        nutritionalGoalDao = database.nutritionalGoalDao()
        userDao = database.userDao()
    }

    @Test
    fun insertNutritionalGoal() = runTest {
        // Insert test user
        userDao.insertUser(User(userID = 1, name = "Test User"))

        // Create a nutritional goal
        val nutritionalGoal = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = 100,
            carbs = 200,
            fat = 50)

        // Insert the nutritional goal
        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal)

        val result = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()

        assertNotNull(result)
        assertEquals(2000, result?.calories)
        assertEquals(100, result?.protein)
        assertEquals(200, result?.carbs)
        assertEquals(50, result?.fat)
    }

    @Test
    fun updateNutritionalGoal() = runTest {
        // Insert test user
        userDao.insertUser(User(userID = 1, name = "Test User"))

        // Create a nutritional goal
        val nutritionalGoal = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = 100,
            carbs = 200,
            fat = 50)

        // Insert the nutritional goal
        val insertedID = nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal)

        // Create an updated version using the same ID
        val updatedGoal = nutritionalGoal.copy(
            goalID = insertedID.toInt(), calories = 1800, protein = 90, carbs = 180, fat = 40
        )

        // Update the existing recipe
        nutritionalGoalDao.updateNutritionalGoal(updatedGoal)

        val result = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()

        assertNotNull(result)
        assertEquals(1800, result?.calories)
        assertEquals(90, result?.protein)
        assertEquals(180, result?.carbs)
        assertEquals(40, result?.fat)
    }

    @Test
    fun getNutritionalGoalForNonexistentUser() = runTest {
        // Insert test user
        userDao.insertUser(User(userID = 1, name = "Test User"))

        // Create nutritional goals
        val nutritionalGoal1 = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = 100,
            carbs = 20,
            fat = 50)

        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal1)

        val result = nutritionalGoalDao
            .getNutritionalGoalByUserID(2)
            .first()

        assertEquals(null, result)
    }

    @Test
    fun addMultipleNutritionalGoalsForUser() = runTest {
        // Insert test user
        userDao.insertUser(User(userID = 1, name = "Test User"))

        // Create nutritional goals
        val nutritionalGoal1 = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = 100,
            carbs = 20,
            fat = 50)
        val nutritionalGoal2 = NutritionalGoal(
            userID = 1,
            calories = 1900,
            protein = 240,
            carbs = 40,
            fat = 100)

        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal1)

        try {
            nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal2)
            fail("Expected SQLiteConstraintException but no exception was thrown")
        } catch (e: SQLiteConstraintException) {
            // Expected: duplicate userID violates the unique constraint.
        }
    }

    @Test
    fun addMultipleNutritionalGoalsForDifferentUsers() = runTest {
        // Insert test users
        userDao.insertUser(User(userID = 1, name = "Test User"))
        userDao.insertUser(User(userID = 2, name = "Test User 2"))

        // Create nutritional goals
        val nutritionalGoal1 = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = 100,
            carbs = 20,
            fat = 50)
        val nutritionalGoal2 = NutritionalGoal(
            userID = 2,
            calories = 1900,
            protein = 240,
            carbs = 40,
            fat = 100)

        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal1)
        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal2)

        val result1 = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()
        val result2 = nutritionalGoalDao
            .getNutritionalGoalByUserID(2)
            .first()

        assertNotNull(result1)
        assertNotNull(result2)
        assertEquals(2000, result1?.calories)
        assertEquals(1900, result2?.calories)

        assertEquals(100, result1?.protein)
        assertEquals(240, result2?.protein)

        assertEquals(20, result1?.carbs)
        assertEquals(40, result2?.carbs)

        assertEquals(50, result1?.fat)
        assertEquals(100, result2?.fat)
    }

    @Test
    fun getNutritionalGoalsByUserID() = runTest {
        // Insert test user
        userDao.insertUser(User(userID = 1, name = "Test User"))
        userDao.insertUser(User(userID = 2, name = "Test User 2"))

        // Create nutritional goals
        val nutritionalGoal1 = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = 100,
            carbs = 20,
            fat = 50)
        val nutritionalGoal2 = NutritionalGoal(
            userID = 2,
            calories = 1900,
            protein = 240,
            carbs = 40,
            fat = 100)

        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal1)
        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal2)

        val result1 = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()

        val result2 = nutritionalGoalDao
            .getNutritionalGoalByUserID(2)
            .first()

        assertNotNull(result1)
        assertNotNull(result2)
        assertEquals(2000, result1?.calories)
        assertEquals(1900, result2?.calories)

        assertEquals(100, result1?.protein)
        assertEquals(240, result2?.protein)

        assertEquals(20, result1?.carbs)
        assertEquals(40, result2?.carbs)

        assertEquals(50, result1?.fat)
        assertEquals(100, result2?.fat)
    }

    @After
    fun cleanup() {
        database.close()
    }
}