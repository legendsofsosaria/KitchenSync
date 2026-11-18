package ca.gbc.comp3074.group88.kitchensync.data

import android.database.sqlite.SQLiteConstraintException
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.NutritionalGoalDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.UserDAO
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.User
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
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
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        nutritionalGoalDao = database.nutritionalGoalDao()
        userDao = database.userDao()
    }

    @Test
    fun insertNutritionalGoal() = runTest {
        insertTestUser(1)

        val goal = createNutritionalGoal(userID = 1)
        val insertedID = nutritionalGoalDao.insertNutritionalGoal(goal)

        val result = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()

        assertNotNull(result)
        assertEquals(insertedID.toInt(), result?.goalID)
        assertEquals(1, result?.userID)
        assertEquals(2000, result?.calories)
        assertEquals(100, result?.protein)
        assertEquals(200, result?.carbs)
        assertEquals(50, result?.fat)
    }

    @Test
    fun updateNutritionalGoal() = runTest {
        insertTestUser(1)

        val goal = createNutritionalGoal(userID = 1)
        val insertedID = nutritionalGoalDao.insertNutritionalGoal(goal)

        val updatedGoal = goal.copy(
            goalID = insertedID.toInt(),
            calories = 1800,
            protein = 90,
            carbs = 180,
            fat = 40
        )

        nutritionalGoalDao.updateNutritionalGoal(updatedGoal)

        val result = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()

        assertNotNull(result)
        assertEquals(insertedID.toInt(), result?.goalID)
        assertEquals(1800, result?.calories)
        assertEquals(90, result?.protein)
        assertEquals(180, result?.carbs)
        assertEquals(40, result?.fat)
    }

    @Test
    fun getNutritionalGoalForNonexistentUser() = runTest {
        insertTestUser(1)

        nutritionalGoalDao.insertNutritionalGoal(
            createNutritionalGoal(userID = 1)
        )

        val result = nutritionalGoalDao
            .getNutritionalGoalByUserID(2)
            .first()

        assertNull(result)
    }

    @Test
    fun onlyOneNutritionalGoalCanBeInsertedPerUser() = runTest {
        insertTestUser(1)

        nutritionalGoalDao.insertNutritionalGoal(
            createNutritionalGoal(userID = 1)
        )

        try {
            nutritionalGoalDao.insertNutritionalGoal(
                createNutritionalGoal(
                    userID = 1,
                    calories = 1900,
                    protein = 120,
                    carbs = 150,
                    fat = 60
                )
            )

            fail("Expected SQLiteConstraintException but no exception was thrown")
        } catch (e: SQLiteConstraintException) {
            // Expected: the unique userID index prevents a second goal.
        }
    }

    @Test
    fun differentUsersCanHaveSeparateNutritionalGoals() = runTest {
        insertTestUser(1, "Test User 1")
        insertTestUser(2, "Test User 2")

        nutritionalGoalDao.insertNutritionalGoal(
            createNutritionalGoal(
                userID = 1,
                calories = 2000,
                protein = 100,
                carbs = 200,
                fat = 50
            )
        )

        nutritionalGoalDao.insertNutritionalGoal(
            createNutritionalGoal(
                userID = 2,
                calories = 1900,
                protein = 240,
                carbs = 40,
                fat = 100
            )
        )

        val result1 = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()

        val result2 = nutritionalGoalDao
            .getNutritionalGoalByUserID(2)
            .first()

        assertNotNull(result1)
        assertNotNull(result2)

        assertEquals(1, result1?.userID)
        assertEquals(2000, result1?.calories)
        assertEquals(100, result1?.protein)
        assertEquals(200, result1?.carbs)
        assertEquals(50, result1?.fat)

        assertEquals(2, result2?.userID)
        assertEquals(1900, result2?.calories)
        assertEquals(240, result2?.protein)
        assertEquals(40, result2?.carbs)
        assertEquals(100, result2?.fat)
    }

    @Test
    fun nutritionalGoalAllowsNullNutrientValues() = runTest {
        insertTestUser(1)

        val goal = NutritionalGoal(
            userID = 1,
            calories = 2000,
            protein = null,
            carbs = null,
            fat = 50
        )

        nutritionalGoalDao.insertNutritionalGoal(goal)

        val result = nutritionalGoalDao
            .getNutritionalGoalByUserID(1)
            .first()

        assertNotNull(result)
        assertEquals(2000, result?.calories)
        assertNull(result?.protein)
        assertNull(result?.carbs)
        assertEquals(50, result?.fat)
    }

    private suspend fun insertTestUser(
        userID: Int,
        name: String = "Test User"
    ) {
        userDao.insertUser(
            User(userID = userID, name = name)
        )
    }

    private fun createNutritionalGoal(
        userID: Int,
        calories: Int? = 2000,
        protein: Int? = 100,
        carbs: Int? = 200,
        fat: Int? = 50
    ): NutritionalGoal {
        return NutritionalGoal(
            userID = userID,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat
        )
    }

    @After
    fun cleanup() {
        database.close()
    }
}