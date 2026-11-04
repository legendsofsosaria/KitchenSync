package ca.gbc.comp3074.group88.kitchensync.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.User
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
        val userID = insertTestUser()

        // Create a nutritional goal
        val nutritionalGoal = NutritionalGoal(
            userID = userID,
            goalName = "Test Goal",
            calories = 2000,
            protein = 100,
            carbs = 200,
            fat = 50)

        // Insert the nutritional goal
        nutritionalGoalDao.insertNutritionalGoal(nutritionalGoal)
        val goals = nutritionalGoalDao.getAllNutritionalGoals().first()

        // Verify the goal was inserted properly
        assertEquals(1, goals.size)
        assertEquals("Test Goal", goals.first().goalName)
        assertEquals(2000, goals.first().calories)
    }

    @Test
    fun updateNutritionalGoal() = runTest {
        // Insert test user
        val userID = insertTestUser()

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