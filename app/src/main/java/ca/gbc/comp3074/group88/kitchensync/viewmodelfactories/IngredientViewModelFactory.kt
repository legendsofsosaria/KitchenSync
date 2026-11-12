package ca.gbc.comp3074.group88.kitchensync.viewmodelfactories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ca.gbc.comp3074.group88.kitchensync.data.dao.IngredientDAO
import ca.gbc.comp3074.group88.kitchensync.data.dao.RecipeIngredientDAO
import ca.gbc.comp3074.group88.kitchensync.viewmodels.IngredientViewModel

class IngredientViewModelFactory(private val ingredientDao: IngredientDAO, private val recipeIngredientDao: RecipeIngredientDAO) :
    ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IngredientViewModel::class.java)) {
            return IngredientViewModel(ingredientDao, recipeIngredientDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}