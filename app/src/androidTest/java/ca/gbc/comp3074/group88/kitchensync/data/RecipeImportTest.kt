package ca.gbc.comp3074.group88.kitchensync.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ca.gbc.comp3074.group88.kitchensync.TestDatabase
import ca.gbc.comp3074.group88.kitchensync.data.network.RecipeApiRepository
import ca.gbc.comp3074.group88.kitchensync.models.ImportedRecipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeImportResult
import ca.gbc.comp3074.group88.kitchensync.utils.HtmlRecipeParser
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipeImportTest {

    private lateinit var database: AppDatabase
    private lateinit var viewModel: RecipeViewModel
    private lateinit var importedRecipes: List<ImportedRecipe>

    @Before
    fun setup() {
        database = TestDatabase.create(
            ApplicationProvider.getApplicationContext()
        )

        viewModel = RecipeViewModel(
            recipeDao = database.recipeDao(),
            ingredientDao = database.ingredientDao(),
            database = database,
            recipeApiRepository = RecipeApiRepository()
        )

        // Load the HTML file from test assets
        val context = InstrumentationRegistry
            .getInstrumentation()
            .context

        val html = context.assets
            .open("recipes.html")
            .bufferedReader()
            .use { it.readText() }

        importedRecipes = HtmlRecipeParser.parseRecipes(html)
    }

    @Test
    fun importRecipes_savesAllRecipesSuccessfully() = runBlocking {

        val result = performImport()

        println("\n========== IMPORT RESULTS ==========")
        println("Total: ${result.total}")
        println("Imported: ${result.imported}")
        println("Skipped: ${result.skipped}")
        println("Failed: ${result.failed}")

        if (result.errors.isNotEmpty()) {
            println("\n========== ERRORS ==========")
            result.errors.forEach { println(it) }
        }

        // Retrieve saved recipes and tags
        val recipes = database.recipeDao()
            .getAllRecipes()
            .first()

        val tags = database.tagDao()
            .getAllTags()
            .first()

        var totalIngredients = 0
        var totalTagAssignments = 0
        var totalSections = 0
        var recipesWithSections = 0
        var recipesWithoutTags = 0

        recipes.forEach { recipe ->

            val ingredients = database.recipeIngredientDao()
                .getRecipeIngredients(recipe.recipeID)
                .first()

            val recipeTags = database.recipeTagDao()
                .getTagsForRecipe(recipe.recipeID)
                .first()

            val sections = ingredients
                .mapNotNull { it.sectionName }
                .distinct()

            totalIngredients += ingredients.size
            totalTagAssignments += recipeTags.size
            totalSections += sections.size

            if (sections.isNotEmpty()) {
                recipesWithSections++
            }

            if (recipeTags.isEmpty()) {
                recipesWithoutTags++
            }
        }

        println("\n========== DATABASE SUMMARY ==========")
        println("Recipes: ${recipes.size}")
        println("Ingredient relationships: $totalIngredients")
        println("Unique tags: ${tags.size}")
        println("Tag assignments: $totalTagAssignments")
        println("Ingredient sections: $totalSections")
        println("Recipes with sections: $recipesWithSections")
        println("Recipes without tags: $recipesWithoutTags")

        // Verify import results
        assertEquals(108, result.total)
        assertEquals(108, result.imported)
        assertEquals(0, result.skipped)
        assertEquals(0, result.failed)
        assertTrue(result.errors.isEmpty())

        // Verify saved database records
        assertEquals(108, recipes.size)
        assertEquals(1052, totalIngredients)
        assertEquals(37, tags.size)
        assertEquals(257, totalTagAssignments)
        assertEquals(13, totalSections)
        assertEquals(8, recipesWithSections)
        assertEquals(4, recipesWithoutTags)
    }

    @Test
    fun importRecipes_duplicateImport_skipsExistingRecipes() = runBlocking {

        // First import
        val firstResult = performImport()

        assertEquals(108, firstResult.imported)

        // Import the same file again
        val secondResult = performImport()

        println("\n========== DUPLICATE IMPORT ==========")
        println("Imported: ${secondResult.imported}")
        println("Skipped: ${secondResult.skipped}")
        println("Failed: ${secondResult.failed}")

        assertEquals(108, secondResult.total)
        assertEquals(0, secondResult.imported)
        assertEquals(108, secondResult.skipped)
        assertEquals(0, secondResult.failed)

        // Verify database counts remain unchanged
        val recipes = database.recipeDao().getAllRecipes().first()
        val tags = database.tagDao().getAllTags().first()

        assertEquals(108, recipes.size)
        assertEquals(37, tags.size)
    }

    @Test
    fun importRecipes_preservesCupcakeDetails() = runBlocking {

        val cupcake = importedRecipes.first()

        val result = performImport(listOf(cupcake))

        assertEquals(1, result.imported)

        val recipe = database.recipeDao()
            .getAllRecipes()
            .first()
            .single()

        val ingredients = database.recipeIngredientDao()
            .getRecipeIngredients(recipe.recipeID)
            .first()

        val tags = database.recipeTagDao()
            .getTagsForRecipe(recipe.recipeID)
            .first()

        // Verify recipe information
        assertEquals(cupcake.name, recipe.name)
        assertEquals("30 Cupcakes", recipe.recipeYield)
        assertEquals(5, recipe.rating)
        assertEquals(cupcake.instructions, recipe.instructions)
        assertEquals("html:${cupcake.sourceId}", recipe.importSourceId)

        // Verify ingredient count
        assertEquals(18, ingredients.size)

        // Verify original ingredient ordering
        assertEquals(
            "All Purpose Flour",
            ingredients.first().ingredient.name
        )

        assertEquals(250.0, ingredients.first().quantity, 0.001)

        // Verify section ordering
        val sections = ingredients
            .mapNotNull { it.sectionName }
            .distinct()

        assertEquals(
            listOf(
                "Cupcakes",
                "Ganache",
                "Vanilla Whipped Buttercream"
            ),
            sections
        )

        // Verify repeated ingredients
        val vanilla = ingredients.filter {
            it.ingredient.name.equals(
                "Vanilla Extract",
                ignoreCase = true
            )
        }

        assertEquals(2, vanilla.size)
        assertEquals("Cupcakes", vanilla[0].sectionName)
        assertEquals(
            "Vanilla Whipped Buttercream",
            vanilla[1].sectionName
        )

        // Verify tags
        assertEquals(
            listOf("Cake", "Dessert"),
            tags.map { it.tagName }
        )
    }

    @Test
    fun importRecipes_preservesQuantityRanges() = runBlocking {

        val bread = importedRecipes.first {
            it.name == "Cinnamon Swirl Bread"
        }

        performImport(listOf(bread))

        val recipe = database.recipeDao()
            .getAllRecipes()
            .first()
            .single()

        val ingredients = database.recipeIngredientDao()
            .getRecipeIngredients(recipe.recipeID)
            .first()

        val flour = ingredients.first {
            it.ingredient.name.contains(
                "All Purpose Flour",
                ignoreCase = true
            )
        }

        assertEquals(5.0, flour.quantity, 0.001)
        assertEquals(6.0, requireNotNull(flour.maxQuantity), 0.001)
        assertEquals("c", flour.unit)
    }

    @Test
    fun importRecipes_invalidRecipe_continuesImport() = runBlocking {

        val validRecipe1 = importedRecipes[0]
        val validRecipe2 = importedRecipes[1]

        val invalidRecipe = importedRecipes[2].copy(
            name = "Invalid Test Recipe",
            ingredients = emptyList()
        )

        val result = performImport(
            listOf(
                validRecipe1,
                invalidRecipe,
                validRecipe2
            )
        )

        assertEquals(3, result.total)
        assertEquals(2, result.imported)
        assertEquals(1, result.failed)
        assertEquals(0, result.skipped)

        assertEquals(1, result.errors.size)

        assertTrue(
            result.errors.first().contains("No ingredients found")
        )

        val recipes = database.recipeDao()
            .getAllRecipes()
            .first()

        assertEquals(2, recipes.size)

        assertTrue(
            recipes.none { it.name == "Invalid Test Recipe" }
        )
    }

    @Test
    fun importRecipes_tagInsertionFails_rollsBackTransaction() = runBlocking {

        // Force a database failure when inserting a specific tag
        database.openHelper.writableDatabase.execSQL(
            """
        CREATE TRIGGER simulate_tag_failure
        BEFORE INSERT ON tags
        WHEN NEW.tagName = 'ForceFailure'
        BEGIN
            SELECT RAISE(ABORT, 'Simulated tag insertion failure');
        END;
        """.trimIndent()
        )

        val recipe = importedRecipes.first().copy(
            courses = listOf("Dessert"),
            categories = listOf("ForceFailure")
        )

        val result = performImport(listOf(recipe))

        assertEquals(0, result.imported)
        assertEquals(1, result.failed)

        assertTrue(
            result.errors.single()
                .contains("Simulated tag insertion failure")
        )

        // Verify the transaction was rolled back
        val recipes = database.recipeDao()
            .getAllRecipes()
            .first()

        val ingredients = database.ingredientDao()
            .getAllIngredients()
            .first()

        val tags = database.tagDao()
            .getAllTags()
            .first()

        assertTrue(recipes.isEmpty())
        assertTrue(ingredients.isEmpty())
        assertTrue(tags.isEmpty())
    }

    @Test
    fun importRecipes_preservesManuallyEditedRecipes() = runBlocking {

        val original = importedRecipes.first()

        performImport(listOf(original))

        val savedRecipe = database.recipeDao()
            .getAllRecipes()
            .first()
            .single()

        // Simulate manually editing the recipe
        val editedRecipe = savedRecipe.copy(
            name = "My Updated Cupcake Recipe",
            notes = "Updated after importing",
            servings = 30
        )

        database.recipeDao().updateRecipe(editedRecipe)

        // Import the original recipe again
        val result = performImport(listOf(original))

        assertEquals(0, result.imported)
        assertEquals(1, result.skipped)
        assertEquals(0, result.failed)

        val finalRecipe = database.recipeDao()
            .getAllRecipes()
            .first()
            .single()

        assertEquals("My Updated Cupcake Recipe", finalRecipe.name)
        assertEquals("Updated after importing", finalRecipe.notes)
        assertEquals(30, finalRecipe.servings)
        assertEquals(savedRecipe.importSourceId, finalRecipe.importSourceId)
    }

    private suspend fun performImport(
        recipes: List<ImportedRecipe> = importedRecipes
    ): RecipeImportResult {

        val result = CompletableDeferred<RecipeImportResult>()

        viewModel.importRecipes(recipes) { importResult ->
            result.complete(importResult)
        }

        return withTimeout(120_000L) {
            result.await()
        }
    }

    @After
    fun cleanup() {
        database.close()
    }
}