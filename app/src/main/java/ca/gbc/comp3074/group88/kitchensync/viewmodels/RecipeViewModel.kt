package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.RecipeDAO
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
    private val recipeDao: RecipeDAO
) : ViewModel() {
    val recipes: Flow<List<Recipe>> = recipeDao.getAllRecipes()
    private val selectedRecipeID = MutableStateFlow<Int?>(null)

    private val searchText = MutableStateFlow("")

    fun addRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeDao.insertRecipe(recipe)
        }
    }

    fun updateRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeDao.updateRecipe(recipe)
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeDao.deleteRecipe(recipe)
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
}