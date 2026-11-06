package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.data.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.data.RecipeDAO
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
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
    private val database: AppDatabase
) : ViewModel() {
    val recipes: Flow<List<Recipe>> = recipeDao.getAllRecipes()
    private val selectedRecipeID = MutableStateFlow<Int?>(null)
    private val selectedMealType = MutableStateFlow<String?>(null)

    private val searchText = MutableStateFlow("")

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
        ingredients: List<Ingredient>,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
        ) {
        viewModelScope.launch {
            try {
                database.withTransaction {
                    // Save recipe and get its generated ID
                    val recipeID = recipeDao.insertRecipe(recipe).toInt()

                    // Save each ingredient with the correct recipe ID
                    ingredients.forEach { ingredient ->
                        ingredientDao.insertIngredient(
                            ingredient.copy(recipeID = recipeID)
                        )
                }
            }
                onSuccess()
            } catch (e: Exception) {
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
        ingredients: List<Ingredient>,
        onSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                database.withTransaction {
                    // Update existing recipe
                    recipeDao.updateRecipe(recipe)

                    // Remove previous ingredients
                    ingredientDao.deleteIngredientsByRecipeID(recipe.recipeID)

                    // Save updated ingredients
                    ingredients.forEach { ingredient ->
                        ingredientDao.insertIngredient(
                            ingredient.copy(
                                ingredientID = 0,
                                recipeID = recipe.recipeID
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
                database.withTransaction {
                    // Delete ingredients first
                    ingredientDao.deleteIngredientsByRecipeID(recipe.recipeID)

                    // Then delete the recipe
                    recipeDao.deleteRecipe(recipe)
                }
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