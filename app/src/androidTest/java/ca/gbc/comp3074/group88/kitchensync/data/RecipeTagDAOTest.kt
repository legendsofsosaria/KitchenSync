package ca.gbc.comp3074.group88.kitchensync.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeTagDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.TagDAO
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeTag
import ca.gbc.comp3074.group88.kitchensync.models.Tag
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeTagDAOTest {

    private lateinit var database: AppDatabase
    private lateinit var recipeDao: RecipeDAO
    private lateinit var tagDao: TagDAO
    private lateinit var recipeTagDao: RecipeTagDAO

    @Before
    fun setup() {
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        recipeDao = database.recipeDao()
        tagDao = database.tagDao()
        recipeTagDao = database.recipeTagDao()
    }

    @Test
    fun addRecipeTag_assignsTagToRecipe() = runTest {
        val recipeID = createTestRecipe("Chocolate Cake")
        val tagID = createTestTag("Chocolate")

        recipeTagDao.addRecipeTag(
            RecipeTag(recipeID, tagID)
        )

        val tags = recipeTagDao.getTagsForRecipe(recipeID).first()

        assertEquals(1, tags.size)
        assertEquals("Chocolate", tags.first().tagName)
        assertEquals(tagID, tags.first().tagID)
    }

    @Test
    fun addRecipeTags_assignsMultipleTags() = runTest {
        val recipeID = createTestRecipe("Hostess Cupcakes")

        val dessertID = createTestTag("Dessert")
        val chocolateID = createTestTag("Chocolate")
        val cakeID = createTestTag("Cake")

        recipeTagDao.addRecipeTags(
            listOf(
                RecipeTag(recipeID, dessertID),
                RecipeTag(recipeID, chocolateID),
                RecipeTag(recipeID, cakeID)
            )
        )

        val tags = recipeTagDao.getTagsForRecipe(recipeID).first()

        assertEquals(3, tags.size)

        assertEquals(
            listOf("Cake", "Chocolate", "Dessert"),
            tags.map { it.tagName }
        )
    }

    @Test
    fun duplicateRecipeTag_isIgnored() = runTest {
        val recipeID = createTestRecipe("Brownies")
        val tagID = createTestTag("Chocolate")

        recipeTagDao.addRecipeTag(RecipeTag(recipeID, tagID))
        recipeTagDao.addRecipeTag(RecipeTag(recipeID, tagID))

        val tags = recipeTagDao.getTagsForRecipe(recipeID).first()

        assertEquals(1, tags.size)
    }

    @Test
    fun removeRecipeTag_removesOnlySelectedTag() = runTest {
        val recipeID = createTestRecipe("Chocolate Cake")

        val chocolateID = createTestTag("Chocolate")
        val dessertID = createTestTag("Dessert")

        recipeTagDao.addRecipeTags(
            listOf(
                RecipeTag(recipeID, chocolateID),
                RecipeTag(recipeID, dessertID)
            )
        )

        recipeTagDao.removeRecipeTag(recipeID, chocolateID)

        val tags = recipeTagDao.getTagsForRecipe(recipeID).first()

        assertEquals(1, tags.size)
        assertEquals("Dessert", tags.first().tagName)

        // Both tags should still exist in the tag library
        assertEquals(2, tagDao.getAllTags().first().size)
    }

    @Test
    fun removeAllRecipeTags_preservesTagLibrary() = runTest {
        val recipeID = createTestRecipe("Chocolate Cake")

        val chocolateID = createTestTag("Chocolate")
        val dessertID = createTestTag("Dessert")

        recipeTagDao.addRecipeTags(
            listOf(
                RecipeTag(recipeID, chocolateID),
                RecipeTag(recipeID, dessertID)
            )
        )

        recipeTagDao.removeAllRecipeTags(recipeID)

        assertTrue(
            recipeTagDao.getTagsForRecipe(recipeID).first().isEmpty()
        )

        assertEquals(2, tagDao.getAllTags().first().size)
    }

    private suspend fun setupFilterData(): List<Int> {
        val chocolateID = createTestTag("Chocolate")
        val dessertID = createTestTag("Dessert")
        val cakeID = createTestTag("Cake")

        val chocolateCake = createTestRecipe("Chocolate Cake")
        val brownies = createTestRecipe("Brownies")
        val chocolateMilk = createTestRecipe("Chocolate Milk")
        val vanillaCake = createTestRecipe("Vanilla Cake")

        // Recipe without any tags
        createTestRecipe("Garlic Bread")

        recipeTagDao.addRecipeTags(
            listOf(
                RecipeTag(chocolateCake, chocolateID),
                RecipeTag(chocolateCake, dessertID),
                RecipeTag(chocolateCake, cakeID),

                RecipeTag(brownies, chocolateID),
                RecipeTag(brownies, dessertID),

                RecipeTag(chocolateMilk, chocolateID),

                RecipeTag(vanillaCake, dessertID),
                RecipeTag(vanillaCake, cakeID)
            )
        )

        return listOf(chocolateID, dessertID, cakeID)
    }

    @Test
    fun getRecipesForTag_returnsMatchingRecipes() = runTest {
        val chocolateID = setupFilterData().first()

        val recipes = recipeTagDao
            .getRecipesForTag(chocolateID)
            .first()

        assertEquals(
            listOf(
                "Brownies",
                "Chocolate Cake",
                "Chocolate Milk"
            ),
            recipes.map { it.name }
        )
    }

    @Test
    fun matchAnyTag_returnsRecipesWithEitherTag() = runTest {
        val (chocolateID, dessertID) = setupFilterData()

        val recipes = recipeTagDao
            .getRecipesMatchingAnyTag(
                listOf(chocolateID, dessertID)
            )
            .first()

        assertEquals(
            listOf(
                "Brownies",
                "Chocolate Cake",
                "Chocolate Milk",
                "Vanilla Cake"
            ),
            recipes.map { it.name }
        )
    }

    @Test
    fun matchAllTags_returnsRecipesWithBothTags() = runTest {
        val (chocolateID, dessertID) = setupFilterData()

        val selectedTags = listOf(chocolateID, dessertID)

        val recipes = recipeTagDao
            .getRecipesMatchingAllTags(
                selectedTags,
                selectedTags.size
            )
            .first()

        assertEquals(
            listOf("Brownies", "Chocolate Cake"),
            recipes.map { it.name }
        )
    }

    @Test
    fun matchAllTags_returnsOnlyCompleteMatches() = runTest {
        val selectedTags = setupFilterData()

        val recipes = recipeTagDao
            .getRecipesMatchingAllTags(
                selectedTags,
                selectedTags.size
            )
            .first()

        assertEquals(1, recipes.size)
        assertEquals("Chocolate Cake", recipes.first().name)
    }

    @Test
    fun deleteTag_removesAssociationsButPreservesRecipes() = runTest {
        val recipeID = createTestRecipe("Brownies")
        val tagID = createTestTag("Chocolate")

        recipeTagDao.addRecipeTag(RecipeTag(recipeID, tagID))

        val tag = requireNotNull(
            tagDao.getTagByName("Chocolate")
        )

        tagDao.deleteTag(tag)

        assertTrue(
            recipeTagDao.getTagsForRecipe(recipeID).first().isEmpty()
        )

        assertTrue(
            recipeTagDao.getRecipesForTag(tagID).first().isEmpty()
        )

        assertEquals(1, recipeDao.getAllRecipes().first().size)
    }

    @Test
    fun deleteRecipe_removesAssociationsButPreservesTags() = runTest {
        val recipeID = createTestRecipe("Brownies")
        val tagID = createTestTag("Chocolate")

        recipeTagDao.addRecipeTag(RecipeTag(recipeID, tagID))

        val recipe = requireNotNull(
            recipeDao.getRecipeByID(recipeID).first()
        )

        recipeDao.deleteRecipe(recipe)

        assertTrue(
            recipeTagDao.getRecipesForTag(tagID).first().isEmpty()
        )

        assertTrue(
            recipeTagDao.getTagsForRecipe(recipeID).first().isEmpty()
        )

        assertEquals(1, tagDao.getAllTags().first().size)
    }


    private suspend fun createTestRecipe(name: String): Int {
        val recipe = Recipe(
            name = name,
            mealType = MealType.DESSERT,
            servings = 4,
            calories = null,
            protein = null,
            carbs = null,
            fat = null
        )

        return recipeDao.insertRecipe(recipe).toInt()
    }

    private suspend fun createTestTag(name: String): Int {
        return tagDao.insertTag(
            Tag(tagName = name)
        ).toInt()
    }

    @After
    fun cleanup() {
        database.close()
    }
}