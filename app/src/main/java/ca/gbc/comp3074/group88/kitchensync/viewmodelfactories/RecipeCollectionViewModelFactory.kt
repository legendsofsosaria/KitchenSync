package ca.gbc.comp3074.group88.kitchensync.viewmodelfactories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ca.gbc.comp3074.group88.kitchensync.data.dao.CollectionRecipeDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeCollectionDAO
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeCollectionViewModel

class RecipeCollectionViewModelFactory(
    private val recipeCollectionDao: RecipeCollectionDAO,
    private val collectionRecipeDao: CollectionRecipeDAO
) :
    ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecipeCollectionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecipeCollectionViewModel(recipeCollectionDao, collectionRecipeDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}