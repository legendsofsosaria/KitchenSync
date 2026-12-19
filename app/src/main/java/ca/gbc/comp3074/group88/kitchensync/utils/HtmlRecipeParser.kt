package ca.gbc.comp3074.group88.kitchensync.utils

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import ca.gbc.comp3074.group88.kitchensync.models.ImportedRecipe

object HtmlRecipeParser {

    fun parseRecipeNames(html: String): List<String> {
        val document = Jsoup.parse(html)

        val recipes = document.select("div.recipe-details")

        return recipes.mapNotNull { recipe ->
            recipe.selectFirst("h2[itemprop=name]")?.text()
        }
    }

    fun parseRecipes(html: String): List<ImportedRecipe> {
        val document = Jsoup.parse(html)

        val recipes = document.select("div.recipe-details")

        return recipes.mapNotNull { recipe ->

            // Skip recipes without a name
            val name = getValue(recipe, "name")
                ?: return@mapNotNull null

            // Extract ingredients
            val ingredients = getParagraphs(recipe, "recipeIngredients")

            // Extract instructions
            val instructions = getParagraphs(recipe, "recipeDirections")
                .joinToString("\n")
                .trim()
                .takeIf { it.isNotBlank() }

            // Extract notes
            val notes = getParagraphs(recipe, "recipeNotes")
                .joinToString("\n")
                .trim()
                .takeIf { it.isNotBlank() }

            // Extract image path
            val imagePath = recipe.selectFirst("img.recipe-photo")
                ?.attr("src")
                ?.takeIf { it.isNotBlank() }

            ImportedRecipe(
                sourceId = getValue(recipe, "recipeId"),
                name = name,
                ingredients = ingredients,
                instructions = instructions,
                notes = notes,
                recipeYield = getValue(recipe, "recipeYield"),
                prepTime = getValue(recipe, "prepTime"),
                cookTime = getValue(recipe, "cookTime"),
                courses = getValues(recipe, "recipeCourse"),
                categories = getValues(recipe, "recipeCategory"),
                rating = getValue(recipe, "recipeRating")?.toIntOrNull(),
                source = getValue(recipe, "recipeSource"),
                imagePath = imagePath
            )
        }
    }

    private fun getValue(recipe: Element, property: String): String? {
        val element = recipe.selectFirst("[itemprop=$property]")
            ?: return null

        val value = if (element.hasAttr("content")) {
            element.attr("content")
        } else {
            element.text()
        }

        return value.trim().takeIf { it.isNotBlank() }
    }

    private fun getValues(recipe: Element, property: String): List<String> {
        return recipe.select("[itemprop=$property]").mapNotNull { element ->
            val value = if (element.hasAttr("content")) {
                element.attr("content")
            } else {
                element.text()
            }

            value.trim().takeIf { it.isNotBlank() }
        }.distinct()
    }

    private fun getParagraphs(recipe: Element, property: String): List<String> {
        return recipe.select("[itemprop=$property] p").map { paragraph ->
            paragraph.text().trim()
        }
    }
}
