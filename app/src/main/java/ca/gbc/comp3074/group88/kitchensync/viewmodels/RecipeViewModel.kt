package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.network.RecipeApiRepository
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealDto
import ca.gbc.comp3074.group88.kitchensync.models.ImportedRecipe
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeImportResult
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ca.gbc.comp3074.group88.kitchensync.models.RecipeImportState
import kotlinx.coroutines.flow.asStateFlow
import ca.gbc.comp3074.group88.kitchensync.models.Tag
import ca.gbc.comp3074.group88.kitchensync.models.RecipeTag
import ca.gbc.comp3074.group88.kitchensync.utils.toRecipe
import ca.gbc.comp3074.group88.kitchensync.utils.toRecipeIngredients
import ca.gbc.comp3074.group88.kitchensync.utils.toTagNames
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class RecipeViewModel(
    private val recipeDao: RecipeDAO,
    private val ingredientDao: IngredientDAO,
    private val database: AppDatabase,
    private val recipeApiRepository: RecipeApiRepository
) : ViewModel() {
    private val tagDao = database.tagDao()
    private val recipeTagDao = database.recipeTagDao()
    val recipes: Flow<List<Recipe>> = recipeDao.getAllRecipes()
    private val _onlineSearchResults = MutableStateFlow<List<MealDto>>(emptyList())
    val onlineSearchResults: StateFlow<List<MealDto>> = _onlineSearchResults

    private val _onlineSearchLoading = MutableStateFlow(false)
    val onlineSearchLoading: StateFlow<Boolean> = _onlineSearchLoading

    private val _onlineSearchError = MutableStateFlow<String?>(null)
    val onlineSearchError: StateFlow<String?> = _onlineSearchError

    private val _onlineRecipeDetails = MutableStateFlow<MealDto?>(null)
    val onlineRecipeDetails: StateFlow<MealDto?> = _onlineRecipeDetails

    private val _onlineRecipeLoading = MutableStateFlow(false)
    val onlineRecipeLoading: StateFlow<Boolean> = _onlineRecipeLoading

    private val _onlineRecipeError = MutableStateFlow<String?>(null)
    val onlineRecipeError: StateFlow<String?> = _onlineRecipeError

    private val _importState =
        MutableStateFlow<RecipeImportState>(RecipeImportState.Idle)

    val importState = _importState.asStateFlow()

    fun addRecipeWithIngredients(
        recipe: Recipe,
        ingredients: List<RecipeIngredientInput>,
        onSuccess: (Recipe) -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                var savedRecipe = recipe
                database.withTransaction {
                    if (recipe.mealDbID != null &&
                        recipeDao.getRecipeByMealDbID(recipe.mealDbID) != null) {
                        throw IllegalStateException("This recipe has already been imported!")
                    }

                    // Save recipe and get its generated ID
                    val recipeID = recipeDao.insertRecipe(recipe).toInt()
                    savedRecipe = recipe.copy(recipeID = recipeID)

                    // Save ingredients and link them to the recipe
                    saveRecipeIngredients(recipeID, ingredients)
                }

                onSuccess(savedRecipe)
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e)
            }
        }
    }

    fun updateRecipeWithIngredients(
        recipe: Recipe,
        ingredients: List<RecipeIngredientInput>,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                database.withTransaction {
                    // Update existing recipe
                    recipeDao.updateRecipe(recipe)

                    // Remove previous ingredient links
                    database.recipeIngredientDao()
                        .removeAllRecipeIngredients(recipe.recipeID)

                    // Save updated ingredients
                    saveRecipeIngredients(recipe.recipeID, ingredients)
                }
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    fun deleteRecipeWithIngredients(
        recipe: Recipe,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                recipeDao.deleteRecipe(recipe)
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }
    fun clearOnlineSearch() {
        _onlineSearchResults.value = emptyList()
        _onlineSearchError.value = null
    }

    // Search recipe from API
    fun searchRecipesOnline(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _onlineSearchResults.value = emptyList()
                return@launch
            }

            _onlineSearchLoading.value = true
            _onlineSearchError.value = null

            try {
                _onlineSearchResults.value =
                    recipeApiRepository.searchRecipes(query)
            } catch (e: Exception) {
                _onlineSearchError.value =
                    "Couldn't connect to online recipes. Check your internet connection and try again."
            } finally {
                _onlineSearchLoading.value = false
            }
        }
    }

    // Get full recipe details from API
    fun loadOnlineRecipeDetails(id: String) {
        viewModelScope.launch {
            _onlineRecipeLoading.value = true
            _onlineRecipeError.value = null
            _onlineRecipeDetails.value = null

            try {
                _onlineRecipeDetails.value =
                    recipeApiRepository.getRecipeById(id)

                if (_onlineRecipeDetails.value == null) {
                    _onlineRecipeError.value = "Recipe details could not be found."
                }
            } catch (e: Exception) {
                _onlineRecipeError.value =
                    "Couldn't load this recipe. Check your internet connection and try again."
            } finally {
                _onlineRecipeLoading.value = false
            }
        }
    }

    // Save all ingredient relationships for a recipe
    private suspend fun saveRecipeIngredients(
        recipeID: Int,
        ingredients: List<RecipeIngredientInput>
    ) {
        ingredients.forEachIndexed { index, ingredient ->

            // Reuse an existing ingredient or create a new one
            val ingredientID = getOrCreateIngredientID(ingredient.name)

            // Create the relationship between recipe and ingredient
            database.recipeIngredientDao().addRecipeIngredient(
                RecipeIngredient(
                    recipeID = recipeID,
                    ingredientID = ingredientID,
                    quantity = ingredient.quantity,
                    unit = ingredient.unit,
                    maxQuantity = ingredient.maxQuantity,
                    sectionName = ingredient.sectionName,
                    sortOrder = index
                )
            )
        }
    }

    // Check if an ingredient exists by name and create it if not
    private suspend fun getOrCreateIngredientID(name: String): Int {
        val ingredientName = name.trim()

        // Reuse an existing ingredient if one exists
        val existingIngredient = ingredientDao.getIngredientByName(ingredientName)

        if (existingIngredient != null) {
            return existingIngredient.ingredientID
        }

        // Otherwise, create a new ingredient
        return ingredientDao.insertIngredient(
            Ingredient(
                name = ingredientName,
                caloriesPerServing = null,
                proteinPerServing = null,
                carbsPerServing = null,
                fatPerServing = null
            )
        ).toInt()
    }

    // Reuse an existing tag or create a new one
    private suspend fun getOrCreateTagID(name: String): Int {
        val tagName = name.trim()

        require(tagName.isNotBlank())

        // Check whether the tag already exists
        val existingTag = tagDao.getTagByName(tagName)

        if (existingTag != null) {
            return existingTag.tagID
        }

        // Create a new tag
        val insertedID = tagDao.insertTag(
            Tag(tagName = tagName)
        )

        if (insertedID != -1L) {
            return insertedID.toInt()
        }

        // Handle a duplicate insertion conflict
        return tagDao.getTagByName(tagName)?.tagID
            ?: throw IllegalStateException(
                "Unable to create tag: $tagName"
            )
    }

    // Create tag relationships for a recipe
    private suspend fun saveRecipeTags(
        recipeID: Int,
        tagNames: List<String>
    ) {
        val recipeTags = tagNames
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .map { tagName ->

                val tagID = getOrCreateTagID(tagName)

                RecipeTag(
                    recipeID = recipeID,
                    tagID = tagID
                )
            }

        if (recipeTags.isNotEmpty()) {
            recipeTagDao.addRecipeTags(recipeTags)
        }
    }

    fun updateRecipeRating(recipeID: Int, rating: Int?) {
        viewModelScope.launch {
            recipeDao.updateRecipeRating(recipeID, rating)
        }
    }

    fun importRecipes(
        importedRecipes: List<ImportedRecipe>,
        onComplete: (RecipeImportResult) -> Unit
    ) {
        viewModelScope.launch {

            val result = withContext(Dispatchers.IO) {

                var imported = 0
                var skipped = 0
                var failed = 0

                val errors = mutableListOf<String>()

                for (importedRecipe in importedRecipes) {
                    try {
                        val recipe = importedRecipe.toRecipe()

                        val sourceID = requireNotNull(recipe.importSourceId) {
                            "Missing import source ID"
                        }

                        val ingredients = importedRecipe.toRecipeIngredients()
                        val tags = importedRecipe.toTagNames()

                        require(recipe.name.isNotBlank()) {
                            "Missing recipe name"
                        }

                        require(ingredients.isNotEmpty()) {
                            "No ingredients found"
                        }

                        val wasImported = database.withTransaction {

                            // Skip previously imported recipes
                            if (recipeDao.recipeExistsByImportSourceId(sourceID)) {
                                return@withTransaction false
                            }

                            // Save the recipe
                            val recipeID = recipeDao
                                .insertRecipe(recipe)
                                .toInt()

                            // Save ingredients and their relationships
                            saveRecipeIngredients(recipeID, ingredients)

                            // Save tags and their relationships
                            saveRecipeTags(recipeID, tags)

                            true
                        }

                        if (wasImported) {
                            imported++
                        } else {
                            skipped++
                        }

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: Exception) {
                        failed++

                        errors.add(
                            "${importedRecipe.name}: " +
                                    (e.message ?: "Unknown error")
                        )
                    }
                }

                RecipeImportResult(
                    total = importedRecipes.size,
                    imported = imported,
                    skipped = skipped,
                    failed = failed,
                    errors = errors
                )
            }

            onComplete(result)
        }
    }
    // Display the imported recipes for selection
    fun previewImport(recipes: List<ImportedRecipe>) {
        if (recipes.isNotEmpty()) {
            _importState.compareAndSet(
                RecipeImportState.Idle,
                RecipeImportState.Preview(recipes)
            )
        }
    }

    // Close the preview or results dialog
    fun dismissImport() {
        val currentState = _importState.value

        if (currentState !is RecipeImportState.Importing) {
            _importState.value = RecipeImportState.Idle
        }
    }

    // Start importing the selected recipes
    fun confirmImport(recipes: List<ImportedRecipe>) {
        if (recipes.isEmpty()) return

        val currentState = _importState.value

        if (currentState !is RecipeImportState.Preview) return

        val started = _importState.compareAndSet(
            currentState,
            RecipeImportState.Importing(recipes.size)
        )

        if (!started) return

        importRecipes(recipes) { result ->
            _importState.value = RecipeImportState.Completed(result)
        }
    }

    // Retrieve all tags associated with a recipe
    fun getTagsForRecipe(recipeID: Int): Flow<List<Tag>> {
        return recipeTagDao.getTagsForRecipe(recipeID)
    }
}