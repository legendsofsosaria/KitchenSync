package ca.gbc.comp3074.group88.kitchensync.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.nutrition.NutritionTotals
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

    @Query("""
        SELECT
            CAST(ROUND(COALESCE(SUM(r.calories * m.servings), 0)) AS INTEGER) AS calories,
            CAST(ROUND(COALESCE(SUM(r.protein * m.servings), 0)) AS INTEGER) AS protein,
            CAST(ROUND(COALESCE(SUM(r.carbs * m.servings), 0)) AS INTEGER) AS carbs,
            CAST(ROUND(COALESCE(SUM(r.fat * m.servings), 0)) AS INTEGER) AS fat
        FROM meal_entries m
        JOIN recipes r ON m.recipeID = r.recipeID
        WHERE m.userID = :userID AND m.date = :date AND m.status = 'LOGGED'
    """)
    fun getLoggedTotalsForDate(userID: Int, date: String): Flow<NutritionTotals>
}