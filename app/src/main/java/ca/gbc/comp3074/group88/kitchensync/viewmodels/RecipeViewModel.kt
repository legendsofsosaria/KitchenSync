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
    private val selectedRecipeID = MutableStateFlow<Int?>(null)
    private val selectedMealType = MutableStateFlow<String?>(null)

    private val searchText = MutableStateFlow("")
    private val _onlineSearchResults = MutableStateFlow<List<MealDto>>(emptyList())
    val onlineSearchResults: StateFlow<List<MealDto>> = _onlineSearchResults

    private val _onlineSearchLoading = MutableStateFlow(false)
    val onlineSearchLoading: StateFlow<Boolean> = _onlineSearchLoading

    private val _onlineSearchError = MutableStateFlow<String?>(null)
    val onlineSearchError: StateFlow<String?> = _onlineSearchError

    fun addRecipe(
        recipe: Recipe,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                recipeDao.insertRecipe(recipe)
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    fun addRecipeWithIngredients(
        recipe: Recipe,
        ingredients: List<RecipeIngredientInput>,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                database.withTransaction {
                    // Save recipe and get its generated ID
                    val recipeID = recipeDao.insertRecipe(recipe).toInt()

                    // Save each ingredient and link it to the recipe
                    ingredients.forEach { ingredient ->
                        val newIngredientID = ingredientDao.insertIngredient(
                            Ingredient(
                                name = ingredient.name,
                                caloriesPerServing = null,
                                proteinPerServing = null,
                                carbsPerServing = null,
                                fatPerServing = null
                            )
                        ).toInt()

                        database.recipeIngredientDao().addRecipeIngredient(
                            RecipeIngredient(
                                recipeID = recipeID,
                                ingredientID = newIngredientID,
                                quantity = ingredient.quantity,
                                unit = ingredient.unit
                            )
                        )
                    }
                }

                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e)
            }
        }
    }

    fun updateRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeDao.updateRecipe(recipe)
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
                        val ingredientID = ingredientDao.insertIngredient(
                            Ingredient(
                                name = ingredient.name,
                                caloriesPerServing = null,
                                proteinPerServing = null,
                                carbsPerServing = null,
                                fatPerServing = null
                            )
                        ).toInt()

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

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeDao.deleteRecipe(recipe)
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

    val searchResults: Flow<List<Recipe>> =
        searchText.flatMapLatest { query ->
            if (query.isBlank()) {
                recipeDao.getAllRecipes()
            }
            else {
                recipeDao.getRecipeByName(query)
            }
        }

    // Used on recipe screen search box
    fun searchRecipes(query: String) {
        searchText.value = query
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
                    e.message ?: "Unable to search online recipes."
            } finally {
                _onlineSearchLoading.value = false
            }
        }
    }

    val recipeByID: StateFlow<Recipe?> =
        selectedRecipeID
            .filterNotNull()
            .flatMapLatest { id ->
                recipeDao.getRecipeByID(id)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )

    fun getRecipeByID(recipeID: Int) {
        selectedRecipeID.value = recipeID
    }

    val recipesByMealType: Flow<List<Recipe>> =
        selectedMealType.flatMapLatest { mealType ->
            if (mealType == null) {
                recipeDao.getAllRecipes()
            } else {
                recipeDao.getRecipesByMealType(mealType)
            }
        }

    // Used on the recipes screen to filter recipes by meal type
    fun filterRecipesByMealType(mealType: String?) {
        selectedMealType.value = mealType
    }
}