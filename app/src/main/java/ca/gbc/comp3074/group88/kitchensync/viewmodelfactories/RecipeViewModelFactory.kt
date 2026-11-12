package ca.gbc.comp3074.group88.kitchensync.viewmodelfactories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ca.gbc.comp3074.group88.kitchensync.data.AppDatabase
import ca.gbc.comp3074.group88.kitchensync.data.network.RecipeApiRepository
import ca.gbc.comp3074.group88.kitchensync.viewmodels.RecipeViewModel

class RecipeViewModelFactory(private val database: AppDatabase) :
    ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecipeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecipeViewModel(
                database.recipeDao(),
                database.ingredientDao(),
                database,
                RecipeApiRepository()
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}