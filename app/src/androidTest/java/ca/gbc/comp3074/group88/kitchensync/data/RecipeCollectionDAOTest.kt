package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeCollectionDAO
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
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
class RecipeCollectionDAOTest {
    private lateinit var database: AppDatabase
    private lateinit var recipeCollectionDao: RecipeCollectionDAO

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        recipeCollectionDao = database.recipeCollectionDao()
    }

    @Test
    fun insertRecipeCollection() = runTest {
        val recipeCollection = RecipeCollection(name = "Test Collection")

        recipeCollectionDao.insertCollection(recipeCollection)

        val collections = recipeCollectionDao.getAllRecipeCollections().first()

        assertEquals(1, collections.size)
        assertEquals("Test Collection", collections.first().name)
    }

    @Test
    fun getAllRecipeCollections() = runTest {
        val recipeCollection1 = RecipeCollection(name = "Collection 1")
        val recipeCollection2 = RecipeCollection(name = "Collection 2")

        recipeCollectionDao.insertCollection(recipeCollection1)
        recipeCollectionDao.insertCollection(recipeCollection2)

        val collections = recipeCollectionDao.getAllRecipeCollections().first()

        assertEquals(2, collections.size)
        assertEquals("Collection 1", collections.first().name)
        assertEquals("Collection 2", collections.last().name)
    }

    @Test
    fun getRecipeCollectionByID() = runTest {
        val recipeCollection1 = RecipeCollection(name = "Collection 1")
        val recipeCollection2 = RecipeCollection(name = "Collection 2")

        val insertedID = recipeCollectionDao.insertCollection(recipeCollection1)
        val insertedID2 = recipeCollectionDao.insertCollection(recipeCollection2)

        val collection = recipeCollectionDao.getRecipeCollectionByID(insertedID.toInt()).first()
        val collection2 = recipeCollectionDao.getRecipeCollectionByID(insertedID2.toInt()).first()

        assertEquals("Collection 1", collection?.name)
        assertEquals("Collection 2", collection2?.name)
    }

    @Test
    fun getRecipeCollectionByName() = runTest {
        val recipeCollection1 = RecipeCollection(name = "Quick Meals")
        val recipeCollection2 = RecipeCollection(name = "Meals Under 30 Mins")
        val recipeCollection3 = RecipeCollection(name = "Soups")

        recipeCollectionDao.insertCollection(recipeCollection1)
        recipeCollectionDao.insertCollection(recipeCollection2)
        recipeCollectionDao.insertCollection(recipeCollection3)

        val collections = recipeCollectionDao.getRecipeCollectionByName("Quick Meals").first()

        assertEquals(1, collections.size)
        assertEquals("Quick Meals", collections.first().name)
    }

    @Test
    fun getRecipeCollectionByPartialName() = runTest {
        val recipeCollection1 = RecipeCollection(name = "Quick Meals")
        val recipeCollection2 = RecipeCollection(name = "Meals Under 30 Mins")
        val recipeCollection3 = RecipeCollection(name = "Soups")

        recipeCollectionDao.insertCollection(recipeCollection1)
        recipeCollectionDao.insertCollection(recipeCollection2)
        recipeCollectionDao.insertCollection(recipeCollection3)

        val collections = recipeCollectionDao.getRecipeCollectionByName("Meals").first()

        assertEquals(2, collections.size)
        assertEquals("Quick Meals", collections.first().name)
        assertEquals("Meals Under 30 Mins", collections.last().name)
    }

    @Test
    fun updateRecipeCollection() = runTest {
        val recipeCollection = RecipeCollection(name = "Test Collection")

        val insertedID = recipeCollectionDao.insertCollection(recipeCollection)

        val updatedCollection = recipeCollection.copy(
            collectionID = insertedID.toInt(),
            name = "Updated Collection"
        )

        recipeCollectionDao.updateRecipeCollection(updatedCollection)
        val collection = recipeCollectionDao.getRecipeCollectionByID(insertedID.toInt()).first()

        assertEquals("Updated Collection", collection?.name)
    }

    @Test
    fun deleteRecipeCollection() = runTest {
        val recipeCollection = RecipeCollection(name = "Test Collection")
        val insertedID = recipeCollectionDao.insertCollection(recipeCollection)

        val collectionToDelete = recipeCollection.copy(
            collectionID = insertedID.toInt()
        )

        recipeCollectionDao.deleteRecipeCollection(collectionToDelete)

        val collections = recipeCollectionDao.getAllRecipeCollections().first()

        assertEquals(0, collections.size)
    }

    @Test
    fun findRecipeCollectionThatDoesNotExist() = runTest {
        val collections = recipeCollectionDao.getRecipeCollectionByName("Nonexistent Collection").first()
        assertEquals(0, collections.size)
    }

    @After
    fun cleanup() {
        database.close()
    }
}