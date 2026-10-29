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
    suspend fun insertMealEntry(mealEntry: MealEntry) : Long

    @Update
    suspend fun updateMealEntry(mealEntry: MealEntry)

    @Delete
    suspend fun deleteMealEntry(mealEntry: MealEntry)

    @Query("SELECT * FROM meal_entries")
    fun getAllMealEntries(): Flow<List<MealEntry>> // TODO: This will need adjusted to get all meals per USER assuming we do separate user entities

    @Query("SELECT * FROM meal_entries WHERE date = :date")  // TODO: Zelda confirm how dates are handled w/ Room
    fun getMealEntryByDate(date: String): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE mealType = :mealType")
    fun getMealEntryByType(mealType: String): Flow<List<MealEntry>>

}