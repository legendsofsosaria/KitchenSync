package ca.gbc.comp3074.group88.kitchensync.viewmodelfactories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ca.gbc.comp3074.group88.kitchensync.data.dao.NutritionalGoalDAO
import ca.gbc.comp3074.group88.kitchensync.viewmodels.NutritionalGoalViewModel

class NutritionalGoalViewModelFactory(private val nutritionalGoalDao: NutritionalGoalDAO) :
    ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NutritionalGoalViewModel::class.java)) {
            return NutritionalGoalViewModel(nutritionalGoalDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}