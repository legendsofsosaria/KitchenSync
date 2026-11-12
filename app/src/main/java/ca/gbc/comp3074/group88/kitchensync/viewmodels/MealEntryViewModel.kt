package ca.gbc.comp3074.group88.kitchensync.viewmodels

import ca.gbc.comp3074.group88.kitchensync.data.dao.MealEntryDAO
import ca.gbc.comp3074.group88.kitchensync.nutrition.NutritionTotals
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

class MealEntryViewModel(
    private val mealEntryDao: MealEntryDAO
) : ViewModel() {
    private val selectedUserID = MutableStateFlow(1)
    val mealEntries: Flow<List<MealEntry>> =
        mealEntryDao.getAllMealEntries(userID = selectedUserID.value)
    private val selectedDate = MutableStateFlow<LocalDate?>(null)
    private val selectedStatus = MutableStateFlow<StatusType?>(null)
    private val selectedDateAndStatus = MutableStateFlow<Pair<LocalDate, StatusType>?>(null)
    private val selectedDayOfWeek = MutableStateFlow<DayOfWeek?>(null)

    private val searchText = MutableStateFlow("") // Not using search atm, but we may want to add it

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

    val searchResults: Flow<List<MealEntry>> = searchText.flatMapLatest { query ->
        if (query.isBlank()) {
            mealEntryDao.getAllMealEntries(userID = selectedUserID.value)
        } else {
            mealEntryDao.getMealEntryByType(selectedUserID.value, query)
        }
    }

    fun searchMealEntries(query: String) {
        searchText.value = query
    }

    // Used on: Dashboard (retrieve today's meals)
    // Used on: Meal Planner (retrieve meals for selected weekday)
    fun getMealEntriesByDate(date: LocalDate) {
        selectedDate.value = date
    }

    // Used on: Dashboard (display today's meals)
    // Used on: Meal Planner (display meals for selected weekday)
    val mealEntriesByDate: StateFlow<List<MealEntry>> =
        selectedDate.filterNotNull().flatMapLatest { date ->
                mealEntryDao.getMealEntryByDate(
                    userID = selectedUserID.value, date = date.toString()
                )
            }.stateIn(
                viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
            )

    val mealEntriesByStatus: StateFlow<List<MealEntry>> =
        selectedStatus.filterNotNull().flatMapLatest { status ->
                mealEntryDao.getMealEntryByStatus(
                    userID = selectedUserID.value, status = status.name
                )
            }.stateIn(
                viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
            )

    fun getMealEntriesByStatus(status: StatusType) {
        selectedStatus.value = status
    }

    val mealEntriesByDateAndStatus: StateFlow<List<MealEntry>> =
        selectedDateAndStatus.filterNotNull().flatMapLatest { (date, status) ->
                mealEntryDao.getMealEntriesByDateAndStatus(
                    userID = selectedUserID.value, date = date.toString(), status = status.name
                )
            }.stateIn(
                viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
            )

    fun getMealEntriesByDateAndStatus(
        date: LocalDate, status: StatusType
    ) {
        selectedDateAndStatus.value = date to status
    }
    // Used on: Nutrition screen and Dashboard (totals of logged meals for a date)
    fun getLoggedTotalsForDate(date: LocalDate): Flow<NutritionTotals> {
        return mealEntryDao.getLoggedTotalsForDate(
            userID = selectedUserID.value,
            date = date.toString()
        )
    }
}