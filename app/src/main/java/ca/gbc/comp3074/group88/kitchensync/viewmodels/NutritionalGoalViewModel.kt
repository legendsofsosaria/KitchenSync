package ca.gbc.comp3074.group88.kitchensync.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.data.NutritionalGoalDAO
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class NutritionalGoalViewModel(private val nutritionalGoalDao: NutritionalGoalDAO
) : ViewModel() {
    val goals: Flow<List<NutritionalGoal>> = nutritionalGoalDao.getAllNutritionalGoals()

    fun addGoal(goal: NutritionalGoal) {
        viewModelScope.launch {
            nutritionalGoalDao.insertNutritionalGoal(goal)
        }
    }

    fun updateGoal(goal: NutritionalGoal) {
        viewModelScope.launch {
            nutritionalGoalDao.updateNutritionalGoal(goal)
        }
    }

    // TODO: Add delete if we decide deleting goals is something we need

    fun getNutritionalGoalByID(goalID: Int): Flow<NutritionalGoal?> {
        return nutritionalGoalDao.getNutritionalGoalByID(goalID)
    }

    fun getNutritionalGoalsByUserID(userID: Int): Flow<List<NutritionalGoal>> {
        return nutritionalGoalDao.getNutritionalGoalsByUserID(userID)
    }
}