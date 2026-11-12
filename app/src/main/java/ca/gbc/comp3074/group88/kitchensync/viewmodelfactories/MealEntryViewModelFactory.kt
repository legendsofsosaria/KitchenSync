package ca.gbc.comp3074.group88.kitchensync.viewmodelfactories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ca.gbc.comp3074.group88.kitchensync.data.dao.MealEntryDAO
import ca.gbc.comp3074.group88.kitchensync.viewmodels.MealEntryViewModel

class MealEntryViewModelFactory(private val mealEntryDao: MealEntryDAO)
    : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MealEntryViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MealEntryViewModel(mealEntryDao) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
}