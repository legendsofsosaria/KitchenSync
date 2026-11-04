package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.User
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
    fun getAllNutritionalGoals() = runTest {
        // Insert test user
        userDao.insertUser(User(userID = 1, name = "Test User"))

        // Create nutritional goals
        val nutritionalGoal1 = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = 100,
            carbs = 20,
            fat = 50)

    }

    @After
    fun cleanup() {
        database.close()
    }
}