package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.RecipeCollectionDAO
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class RecipeCollectionViewModel(
    private val recipeCollectionDao: RecipeCollectionDAO
) : ViewModel() {
    val recipeCollections: Flow<List<RecipeCollection>> =
        recipeCollectionDao.getAllRecipeCollections()
    private val searchText = MutableStateFlow("")

    fun addRecipeCollection(recipeCollection: RecipeCollection) {
        viewModelScope.launch {
            recipeCollectionDao.insertCollection(recipeCollection)
        }
    }

    fun updateRecipeCollection(recipeCollection: RecipeCollection) {
        viewModelScope.launch {
            recipeCollectionDao.updateRecipeCollection(recipeCollection)
        }
    }

    fun deleteRecipeCollection(recipeCollection: RecipeCollection) {
        viewModelScope.launch {
            recipeCollectionDao.deleteRecipeCollection(recipeCollection)
        }
    }

    val searchResults: Flow<List<RecipeCollection>> =
        searchText.flatMapLatest { query ->

            if (query.isBlank()) {
                recipeCollectionDao.getAllRecipeCollections()
            } else {
                recipeCollectionDao.getRecipeCollectionByName(query)
            }
        }

    fun searchRecipeCollections(query: String) {
        searchText.value = query
    }
}