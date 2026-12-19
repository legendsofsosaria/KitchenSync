package ca.gbc.comp3074.group88.kitchensync.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.TagDAO
import ca.gbc.comp3074.group88.kitchensync.models.Tag
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TagDAOTest {

    private lateinit var database: AppDatabase
    private lateinit var tagDao: TagDAO

    @Before
    fun setup() {
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        tagDao = database.tagDao()
    }

    @Test
    fun insertTag_savesTag() = runTest {
        val tag = Tag(tagName = "Dessert")

        val id = tagDao.insertTag(tag)

        val tags = tagDao.getAllTags().first()

        assertTrue(id > 0)
        assertEquals(1, tags.size)
        assertEquals("Dessert", tags.first().tagName)
        assertEquals(id.toInt(), tags.first().tagID)
    }

    @Test
    fun getAllTags_returnsAlphabeticalOrder() = runTest {
        tagDao.insertTag(Tag(tagName = "Dessert"))
        tagDao.insertTag(Tag(tagName = "Chocolate"))
        tagDao.insertTag(Tag(tagName = "Bread"))
        tagDao.insertTag(Tag(tagName = "Appetizer"))

        val tags = tagDao.getAllTags().first()

        assertEquals(
            listOf("Appetizer", "Bread", "Chocolate", "Dessert"),
            tags.map { it.tagName }
        )
    }

    @Test
    fun insertDuplicateTag_ignoresDuplicate() = runTest {
        val firstID = tagDao.insertTag(Tag(tagName = "Dessert"))
        val secondID = tagDao.insertTag(Tag(tagName = "Dessert"))

        val tags = tagDao.getAllTags().first()

        assertTrue(firstID > 0)
        assertEquals(-1L, secondID)
        assertEquals(1, tags.size)
    }

    @Test
    fun insertTag_differentCapitalization_ignoresDuplicate() = runTest {
        tagDao.insertTag(Tag(tagName = "Chocolate"))

        val secondID = tagDao.insertTag(Tag(tagName = "chocolate"))
        val thirdID = tagDao.insertTag(Tag(tagName = "CHOCOLATE"))

        val tags = tagDao.getAllTags().first()

        assertEquals(-1L, secondID)
        assertEquals(-1L, thirdID)
        assertEquals(1, tags.size)
        assertEquals("Chocolate", tags.first().tagName)
    }

    @Test
    fun getTagByName_isCaseInsensitive() = runTest {
        tagDao.insertTag(Tag(tagName = "Breakfast"))

        val tag = tagDao.getTagByName("breakfast")

        assertNotNull(tag)
        assertEquals("Breakfast", tag?.tagName)
    }

    @Test
    fun getTagByName_nonexistentTag_returnsNull() = runTest {
        val tag = tagDao.getTagByName("Nonexistent")

        assertNull(tag)
    }

    @Test
    fun updateTag_changesTagName() = runTest {
        val id = tagDao.insertTag(Tag(tagName = "Sweets"))

        val updatedTag = Tag(
            tagID = id.toInt(),
            tagName = "Dessert"
        )

        tagDao.updateTag(updatedTag)

        val tags = tagDao.getAllTags().first()

        assertEquals(1, tags.size)
        assertEquals("Dessert", tags.first().tagName)
        assertEquals(id.toInt(), tags.first().tagID)
    }

    @Test
    fun deleteTag_removesTag() = runTest {
        tagDao.insertTag(Tag(tagName = "Dessert"))
        tagDao.insertTag(Tag(tagName = "Breakfast"))

        val tag = requireNotNull(
            tagDao.getTagByName("Dessert")
        )

        tagDao.deleteTag(tag)

        val tags = tagDao.getAllTags().first()

        assertEquals(1, tags.size)
        assertEquals("Breakfast", tags.first().tagName)
    }

    @Test
    fun searchTags_returnsPartialMatches() = runTest {
        tagDao.insertTag(Tag(tagName = "Chocolate"))
        tagDao.insertTag(Tag(tagName = "Chocolate Cake"))
        tagDao.insertTag(Tag(tagName = "White Chocolate"))
        tagDao.insertTag(Tag(tagName = "Vanilla"))

        val results = tagDao.searchTags("choc").first()

        assertEquals(3, results.size)

        assertTrue(
            results.all {
                it.tagName.contains("choc", ignoreCase = true)
            }
        )
    }

    @After
    fun cleanup() {
        database.close()
    }
}