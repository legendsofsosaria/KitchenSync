package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class IngredientViewModel(
    private val ingredientDao: IngredientDAO
) : ViewModel() {
    val ingredients: Flow<List<Ingredient>> = ingredientDao.getAllIngredients()

    private val searchText = MutableStateFlow("")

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
}