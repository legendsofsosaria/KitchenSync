package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IngredientViewModel(
    private val ingredientDao: IngredientDAO
) : ViewModel() {
    val ingredients: Flow<List<Ingredient>> = ingredientDao.getAllIngredients()
    private val selectedRecipeID = MutableStateFlow<Int?>(null)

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

    val ingredientsByRecipeID: StateFlow<List<Ingredient>> =
        selectedRecipeID
            .filterNotNull()
            .flatMapLatest { id ->
                ingredientDao.getIngredientsByRecipeID(id)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun getIngredientsByRecipeID(recipeID: Int) {
        selectedRecipeID.value = recipeID
    }

    fun getIngredientsForRecipe(recipeID: Int): Flow<List<Ingredient>> {
        return ingredientDao.getIngredientsByRecipeID(recipeID)
    }
}