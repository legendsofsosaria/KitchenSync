package ca.gbc.comp3074.group88.kitchensync.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeCollectionDAO
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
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
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        recipeCollectionDao = database.recipeCollectionDao()
    }

    @Test
    fun insertRecipeCollection() = runTest {
        val recipeCollection = RecipeCollection(name = "Test Collection")

        val insertedID = recipeCollectionDao.insertCollection(recipeCollection)

        val result = recipeCollectionDao
            .getRecipeCollectionByID(insertedID.toInt())
            .first()

        assertEquals(insertedID.toInt(), result?.collectionID)
        assertEquals("Test Collection", result?.name)
        assertEquals("", result?.tag)
    }

    @Test
    fun getAllRecipeCollections() = runTest {
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Collection 1")
        )
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Collection 2")
        )

        val collections = recipeCollectionDao
            .getAllRecipeCollections()
            .first()

        assertEquals(2, collections.size)
        assertEquals(
            setOf("Collection 1", "Collection 2"),
            collections.map { it.name }.toSet()
        )
    }

    @Test
    fun getRecipeCollectionByID() = runTest {
        val insertedID1 = recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Collection 1")
        )
        val insertedID2 = recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Collection 2")
        )

        val collection1 = recipeCollectionDao
            .getRecipeCollectionByID(insertedID1.toInt())
            .first()

        val collection2 = recipeCollectionDao
            .getRecipeCollectionByID(insertedID2.toInt())
            .first()

        assertEquals(insertedID1.toInt(), collection1?.collectionID)
        assertEquals("Collection 1", collection1?.name)

        assertEquals(insertedID2.toInt(), collection2?.collectionID)
        assertEquals("Collection 2", collection2?.name)
    }

    @Test
    fun getRecipeCollectionByName() = runTest {
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Quick Meals")
        )
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Meals Under 30 Mins")
        )
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Soups")
        )

        val collections = recipeCollectionDao
            .getRecipeCollectionByName("Quick Meals")
            .first()

        assertEquals(1, collections.size)
        assertEquals("Quick Meals", collections.single().name)
    }

    @Test
    fun getRecipeCollectionByPartialName() = runTest {
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Quick Meals")
        )
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Meals Under 30 Mins")
        )
        recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Soups")
        )

        val collections = recipeCollectionDao
            .getRecipeCollectionByName("Meals")
            .first()

        assertEquals(2, collections.size)
        assertEquals(
            setOf("Quick Meals", "Meals Under 30 Mins"),
            collections.map { it.name }.toSet()
        )
    }

    @Test
    fun updateRecipeCollection() = runTest {
        val insertedID = recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Test Collection")
        )

        val updatedCollection = RecipeCollection(
            collectionID = insertedID.toInt(),
            name = "Updated Collection",
            tag = "Favorites"
        )

        recipeCollectionDao.updateRecipeCollection(
            collectionID = updatedCollection.collectionID,
            name = updatedCollection.name,
            tag = updatedCollection.tag,
            imageURI = updatedCollection.imageURI
        )

        val result = recipeCollectionDao
            .getRecipeCollectionByID(insertedID.toInt())
            .first()

        assertEquals("Updated Collection", result?.name)
        assertEquals("Favorites", result?.tag)
    }

    @Test
    fun deleteRecipeCollection() = runTest {
        val insertedID = recipeCollectionDao.insertCollection(
            RecipeCollection(name = "Test Collection")
        )

        val collectionToDelete = RecipeCollection(
            collectionID = insertedID.toInt(),
            name = "Test Collection"
        )

        recipeCollectionDao.deleteRecipeCollection(collectionToDelete)

        val collections = recipeCollectionDao
            .getAllRecipeCollections()
            .first()

        val deletedCollection = recipeCollectionDao
            .getRecipeCollectionByID(insertedID.toInt())
            .first()

        assertEquals(0, collections.size)
        assertNull(deletedCollection)
    }

    @Test
    fun findRecipeCollectionThatDoesNotExist() = runTest {
        val collections = recipeCollectionDao
            .getRecipeCollectionByName("Nonexistent Collection")
            .first()

        assertEquals(0, collections.size)
    }

    @Test
    fun getRecipeCollectionByNonexistentID() = runTest {
        val result = recipeCollectionDao
            .getRecipeCollectionByID(999)
            .first()

        assertNull(result)
    }

    @After
    fun cleanup() {
        database.close()
    }
}