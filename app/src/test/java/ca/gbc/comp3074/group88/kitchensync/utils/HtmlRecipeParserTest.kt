package ca.gbc.comp3074.group88.kitchensync.utils

import ca.gbc.comp3074.group88.kitchensync.models.MealType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlRecipeParserTest {

    @Test
    fun parseRecipeNames_returnsAllRecipeNames() {
        // Load the HTML file from test resources
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        // Parse the recipe names
        val recipes = HtmlRecipeParser.parseRecipeNames(html)

        // Print the results
        recipes.forEach { println(it) }
        println("Total recipes: ${recipes.size}")

        // Verify the results
        assertEquals(108, recipes.size)
        assertTrue(recipes.none { it.isBlank() })
    }

    @Test
    fun parseRecipes_returnsAllRecipes() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipes = HtmlRecipeParser.parseRecipes(html)

        // Verify recipe count
        assertEquals(108, recipes.size)

        // Verify every recipe has ingredients
        assertTrue(recipes.all { recipe ->
            recipe.ingredients.any { it.isNotBlank() }
        })

        // Verify recipes without instructions are preserved
        assertEquals(46, recipes.count { it.instructions == null })

        // Inspect the first recipe
        val recipe = recipes.first()

        println("ID: ${recipe.sourceId}")
        println("Name: ${recipe.name}")
        println("Yield: ${recipe.recipeYield}")
        println("Prep Time: ${recipe.prepTime}")
        println("Cook Time: ${recipe.cookTime}")
        println("Courses: ${recipe.courses}")
        println("Categories: ${recipe.categories}")
        println("Rating: ${recipe.rating}")
        println("Image: ${recipe.imagePath}")

        println("\nIngredients:")
        recipe.ingredients.forEach { println(it) }

        println("\nInstructions:")
        println(recipe.instructions)

        println("\nNotes:")
        println(recipe.notes)
    }

    @Test
    fun importedRecipe_convertsToRecipe() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val importedRecipes = HtmlRecipeParser.parseRecipes(html)

        val recipes = importedRecipes.map { it.toRecipe() }

        assertEquals(108, recipes.size)
        assertTrue(recipes.all { it.servings > 0 })

        val recipe = recipes.first()

        println("Name: ${recipe.name}")
        println("Meal Type: ${recipe.mealType}")
        println("Servings: ${recipe.servings}")
        println("Yield: ${recipe.recipeYield}")
        println("Cooking Time: ${recipe.cookTime}")
        println("Rating: ${recipe.rating}")

        assertEquals("30 Cupcakes", recipe.recipeYield)
        assertEquals(1, recipe.servings)
        assertEquals(MealType.DESSERT, recipe.mealType)
        assertEquals(5, recipe.rating)
    }

    @Test
    fun analyzeImportedIngredients() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipes = HtmlRecipeParser.parseRecipes(html)

        var totalIngredients = 0
        var parsedIngredients = 0
        var failedIngredients = 0
        var noQuantity = 0
        var quantityRanges = 0

        val failed = mutableListOf<String>()
        val missingQuantities = mutableListOf<String>()
        val suspiciousNames = mutableListOf<String>()
        val ranges = mutableListOf<String>()
        val duplicates = mutableListOf<String>()

        recipes.forEach { recipe ->

            val ingredientNames = mutableListOf<String>()

            recipe.ingredients.forEach ingredientLoop@{ line ->

                // Ignore empty lines between sections
                if (line.isBlank()) return@ingredientLoop

                totalIngredients++

                val result = parseIngredientLine(line)

                if (result == null) {
                    failedIngredients++
                    failed.add("${recipe.name} | $line")
                    return@ingredientLoop
                }

                parsedIngredients++

                ingredientNames.add(result.name.lowercase().trim())

                // Check for missing quantities
                if (result.quantity == 0.0) {
                    noQuantity++
                    missingQuantities.add("${recipe.name} | $line")
                }

                // Check for numbers remaining at the start of names
                if (result.name.firstOrNull()?.isDigit() == true) {
                    suspiciousNames.add(
                        "${recipe.name} | $line -> ${result.name}"
                    )
                }

                // Check quantity ranges
                if (result.maxQuantity != null) {
                    quantityRanges++
                    ranges.add(
                        "${recipe.name} | $line -> " +
                                "${result.quantity}-${result.maxQuantity} " +
                                "${result.unit} ${result.name}"
                    )
                }
            }

            // Identify repeated ingredients within each recipe
            ingredientNames.groupingBy { it }
                .eachCount()
                .filterValues { it > 1 }
                .forEach { (name, count) ->
                    duplicates.add("${recipe.name} | $name ($count)")
                }
        }

        println("\n========== IMPORT SUMMARY ==========")
        println("Total recipes: ${recipes.size}")
        println("Total ingredient lines: $totalIngredients")
        println("Successfully parsed: $parsedIngredients")
        println("Failed to parse: $failedIngredients")
        println("Missing quantities: $noQuantity")
        println("Quantity ranges: $quantityRanges")
        println("Suspicious names: ${suspiciousNames.size}")
        println("Repeated ingredients: ${duplicates.size}")

        println("\n========== FAILED ==========")
        failed.forEach { println(it) }

        println("\n========== MISSING QUANTITIES ==========")
        missingQuantities.forEach { println(it) }

        println("\n========== SUSPICIOUS NAMES ==========")
        suspiciousNames.forEach { println(it) }

        println("\n========== QUANTITY RANGES ==========")
        ranges.forEach { println(it) }

        println("\n========== REPEATED INGREDIENTS ==========")
        duplicates.forEach { println(it) }

        assertEquals(108, recipes.size)
        assertEquals(1065, totalIngredients)
        assertEquals(0, failedIngredients)
        assertEquals(totalIngredients, parsedIngredients + failedIngredients)
    }

    @Test
    fun analyzeIngredientSections() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipes = HtmlRecipeParser.parseRecipes(html)

        var potentialHeadings = 0
        var recipesWithSections = 0

        recipes.forEach { recipe ->

            val ingredients = recipe.ingredients
            var hasSections = false

            ingredients.forEachIndexed { index, line ->

                if (line.isBlank()) return@forEachIndexed

                val isFirst = index == 0

                val previousBlank =
                    index > 0 && ingredients[index - 1].isBlank()

                val endsWithColon = line.trim().endsWith(":")

                val nextLine = ingredients
                    .getOrNull(index + 1)

                val parsed = parseIngredientLine(line)
                    ?: return@forEachIndexed

                // Identify potential ingredient section headings
                if (
                    (isFirst || previousBlank || endsWithColon) &&
                    parsed.quantity == 0.0 &&
                    parsed.unit.isBlank() &&
                    !nextLine.isNullOrBlank()
                ) {
                    potentialHeadings++

                    if (!hasSections) {
                        println("\n========== ${recipe.name} ==========")
                        recipesWithSections++
                        hasSections = true
                    }

                    println("Potential heading: $line")
                    println("Next ingredient: $nextLine")
                    println("First line: $isFirst")
                    println("Previous blank: $previousBlank")
                    println("Ends with colon: $endsWithColon")
                    println()
                }
            }
        }

        println("\n========== SECTION SUMMARY ==========")
        println("Recipes with potential sections: $recipesWithSections")
        println("Potential headings: $potentialHeadings")

        assertEquals(108, recipes.size)
    }

    @Test
    fun importedRecipe_mapsIngredientSections() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipes = HtmlRecipeParser.parseRecipes(html)

        var totalIngredients = 0
        var totalSections = 0
        var recipesWithSections = 0

        recipes.forEach { recipe ->

            val ingredients = recipe.toRecipeIngredients()

            totalIngredients += ingredients.size

            val sections = ingredients
                .mapNotNull { it.sectionName }
                .distinct()

            if (sections.isNotEmpty()) {
                recipesWithSections++
                totalSections += sections.size

                println("\n========== ${recipe.name} ==========")

                ingredients.forEach { ingredient ->
                    println(
                        "[${ingredient.sectionName ?: "No Section"}] " +
                                "${ingredient.quantity} " +
                                "${ingredient.unit} " +
                                ingredient.name
                    )
                }
            }
        }

        println("\n========== MAPPING SUMMARY ==========")
        println("Total recipes: ${recipes.size}")
        println("Total ingredients: $totalIngredients")
        println("Total sections: $totalSections")
        println("Recipes with sections: $recipesWithSections")

        assertEquals(108, recipes.size)
        assertEquals(1052, totalIngredients)
        assertEquals(13, totalSections)
        assertEquals(8, recipesWithSections)
    }

    @Test
    fun importedRecipe_preservesIngredientsWithoutQuantities() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipes = HtmlRecipeParser.parseRecipes(html)

        val expectedIngredients = mapOf(
            "Chicken Fajita Pasta" to "boneless skinless chicken breast",
            "Gochujang Noodles" to "boneless skinless chicken thighs",
            "Stuffed Peppers" to "ground beef"
        )

        expectedIngredients.forEach { (recipeName, ingredientName) ->

            val recipe = recipes.first { it.name == recipeName }

            val ingredients = recipe.toRecipeIngredients()

            assertTrue(
                ingredients.any {
                    it.name.equals(ingredientName, ignoreCase = true) &&
                            it.sectionName == null
                }
            )
        }
    }

    @Test
    fun importedRecipes_haveUniqueImportIds() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipes = HtmlRecipeParser.parseRecipes(html)
            .map { it.toRecipe() }

        val importIds = recipes.mapNotNull { it.importSourceId }

        assertEquals(108, importIds.size)
        assertEquals(108, importIds.distinct().size)

        assertTrue(
            importIds.all { it.startsWith("html:") }
        )
    }

    @Test
    fun importedRecipe_mapsAdditionalMetadata() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val importedRecipe = HtmlRecipeParser
            .parseRecipes(html)
            .first()
            .copy(
                prepTime = "PT15M",
                cookTime = "PT45M",
                source = "Meme"
            )

        val recipe = importedRecipe.toRecipe()

        assertEquals(15, recipe.prepTime)
        assertEquals(45, recipe.cookTime)
        assertEquals("Meme", recipe.source)
    }

    @Test
    fun importedRecipe_generatesTags() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipe = HtmlRecipeParser.parseRecipes(html).first()

        val tags = recipe.toTagNames()

        assertEquals(
            listOf("Dessert", "Cake"),
            tags
        )
    }

    @Test
    fun importedRecipe_removesDuplicateTags() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipe = HtmlRecipeParser
            .parseRecipes(html)
            .first()
            .copy(
                courses = listOf("Dessert", "Breakfast"),
                categories = listOf(
                    "Cake",
                    "dessert",
                    " Chocolate ",
                    "",
                    "CAKE"
                )
            )

        val tags = recipe.toTagNames()

        assertEquals(
            listOf("Dessert", "Breakfast", "Cake", "Chocolate"),
            tags
        )
    }

    @Test
    fun analyzeImportedTags() {
        val html = requireNotNull(
            javaClass.getResource("/recipes.html")
        ).readText()

        val recipes = HtmlRecipeParser.parseRecipes(html)

        val allTags = recipes.flatMap { it.toTagNames() }

        val uniqueTags = allTags
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

        val recipesWithoutTags = recipes.filter {
            it.toTagNames().isEmpty()
        }

        val tagCounts = allTags
            .groupingBy { it.lowercase() }
            .eachCount()
            .entries
            .sortedByDescending { it.value }

        println("\n========== TAG SUMMARY ==========")
        println("Total recipes: ${recipes.size}")
        println("Total tag assignments: ${allTags.size}")
        println("Unique tags: ${uniqueTags.size}")
        println("Recipes without tags: ${recipesWithoutTags.size}")

        println("\n========== UNIQUE TAGS ==========")
        uniqueTags.forEach { println(it) }

        println("\n========== TAG FREQUENCY ==========")
        tagCounts.forEach { (tag, count) ->
            println("$tag: $count")
        }

        println("\n========== RECIPES WITHOUT TAGS ==========")
        recipesWithoutTags.forEach {
            println(it.name)
        }

        assertEquals(108, recipes.size)
        assertTrue(uniqueTags.isNotEmpty())
        assertTrue(uniqueTags.none { it.isBlank() })
    }
}