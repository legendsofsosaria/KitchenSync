package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.dao.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeIngredientDAO
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredientDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IngredientViewModel(
    private val ingredientDao: IngredientDAO,
    private val recipeIngredientDao: RecipeIngredientDAO
) : ViewModel() {
    val ingredients: Flow<List<Ingredient>> = ingredientDao.getAllIngredients()

    private val searchText = MutableStateFlow("")

    // Used on add recipe screen
    fun addIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            ingredientDao.insertIngredient(ingredient)
        }
    }

    fun updateIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            ingredientDao.updateIngredient(ingredient)
        }
    }

    fun deleteIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            ingredientDao.deleteIngredient(ingredient)
        }
    }

    val searchResults: Flow<List<Ingredient>> =
        searchText.flatMapLatest { query ->
            if (query.isBlank()) {
                ingredientDao.getAllIngredients()
            } else {
                ingredientDao.getIngredientsByName(query)
            }
        }

    fun searchIngredients(query: String) {
        searchText.value = query
    }

    // Retrieves ingredients along w/ their recipe-specific quantities and units
    fun getIngredientsForRecipe(
        recipeID: Int
    ): Flow<List<RecipeIngredientDetails>> {
        return recipeIngredientDao.getRecipeIngredients(recipeID)
    }
}