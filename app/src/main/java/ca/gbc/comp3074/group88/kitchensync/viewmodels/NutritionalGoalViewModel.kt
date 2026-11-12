package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.dao.NutritionalGoalDAO
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class NutritionalGoalViewModel(private val nutritionalGoalDao: NutritionalGoalDAO
) : ViewModel() {
    private val selectedUserID = MutableStateFlow(1) // We do not have user registration/auth yet, so we'll just use a default value
    // Used on dashboard, Nutrition Screen
    val goals: Flow<NutritionalGoal?> = nutritionalGoalDao.getNutritionalGoalByUserID(userID = selectedUserID.value)

    // Used on settings screen
    fun addGoal(goal: NutritionalGoal) {
        viewModelScope.launch {
            nutritionalGoalDao.insertNutritionalGoal(goal)
        }
    }

    // Used on settings screen
    fun updateGoal(goal: NutritionalGoal) {
        viewModelScope.launch {
            nutritionalGoalDao.updateNutritionalGoal(goal)
        }
    }
}