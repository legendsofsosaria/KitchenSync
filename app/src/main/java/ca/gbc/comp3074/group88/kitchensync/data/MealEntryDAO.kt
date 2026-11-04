package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MealEntryDAO {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMealEntry(mealEntry: MealEntry): Long

    @Update
    suspend fun updateMealEntry(mealEntry: MealEntry)

    @Delete
    suspend fun deleteMealEntry(mealEntry: MealEntry)

    @Query("SELECT * FROM meal_entries WHERE userID = :userID")
    fun getAllMealEntries(userID: Int): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE userID = :userID AND date = :date")
    fun getMealEntryByDate(userID: Int, date: String): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE userID = :userID AND mealType = :mealType")
    fun getMealEntryByType(userID: Int, mealType: String): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE userID = :userID AND status = :status")
    fun getMealEntryByStatus(userID: Int, status: String): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE userID = :userID AND date = :date AND status = :status")
    fun getMealEntriesByDateAndStatus(userID: Int, date: String, status: String): Flow<List<MealEntry>>
}