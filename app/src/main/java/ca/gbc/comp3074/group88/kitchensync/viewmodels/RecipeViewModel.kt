package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.data.dao.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.network.RecipeApiRepository
import ca.gbc.comp3074.group88.kitchensync.data.network.dto.MealDto
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeViewModel(
    private val recipeDao: RecipeDAO,
    private val ingredientDao: IngredientDAO,
    private val database: AppDatabase,
    private val recipeApiRepository: RecipeApiRepository
) : ViewModel() {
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

                    // Save each ingredient and link it to the recipe
                    ingredients.forEach { ingredient ->
                        val ingredientID = getOrCreateIngredientID(ingredient.name)

                        database.recipeIngredientDao().addRecipeIngredient(
                            RecipeIngredient(
                                recipeID = recipeID,
                                ingredientID = ingredientID,
                                quantity = ingredient.quantity,
                                unit = ingredient.unit
                            )
                        )
                    }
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
                    ingredients.forEach { ingredient ->
                        val ingredientID = getOrCreateIngredientID(ingredient.name)

                        database.recipeIngredientDao().addRecipeIngredient(
                            RecipeIngredient(
                                recipeID = recipe.recipeID,
                                ingredientID = ingredientID,
                                quantity = ingredient.quantity,
                                unit = ingredient.unit
                            )
                        )
                    }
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

    fun updateRecipeRating(recipeID: Int, rating: Int?) {
        viewModelScope.launch {
            recipeDao.updateRecipeRating(recipeID, rating)
        }
    }

    fun updateRecipeImage(recipeID: Int, imageURI: String?) {
        viewModelScope.launch {
            recipeDao.updateRecipeImage(recipeID, imageURI)
        }
    }
}