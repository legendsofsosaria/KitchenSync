package ca.gbc.comp3074.group88.kitchensync.viewmodels

import ca.gbc.comp3074.group88.kitchensync.data.MealEntryDAO
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class MealEntryViewModel(
    private val mealEntryDao: MealEntryDAO
) : ViewModel() {
    val mealEntries: Flow<List<MealEntry>> = mealEntryDao.getAllMealEntries()
    private val searchText = MutableStateFlow("")

    fun addMealEntry(mealEntry: MealEntry) {
        viewModelScope.launch {
            mealEntryDao.insertMealEntry(mealEntry)
        }
    }

    fun updateMealEntry(mealEntry: MealEntry) {
        viewModelScope.launch {
            mealEntryDao.updateMealEntry(mealEntry)
        }
    }

    fun deleteMealEntry(mealEntry: MealEntry) {
        viewModelScope.launch {
            mealEntryDao.deleteMealEntry(mealEntry)
        }
    }

    // TODO: Add date-based filtering once the date format and date selection approach are finalized.
    val searchResults: Flow<List<MealEntry>> =
        searchText.flatMapLatest { query ->
            if (query.isBlank()) {
                mealEntryDao.getAllMealEntries()
            } else {
                mealEntryDao.getMealEntryByType(query)
            }
        }

    fun searchMealEntries(query: String) {
        searchText.value = query
    }
}